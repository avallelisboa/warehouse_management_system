package com.wms.business.operations;

import java.math.BigDecimal;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import com.wms.business.errors.ConcurrencyException;
import com.wms.business.errors.ConflictException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.IPurchaseRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class PurchaseBusiness {
    private final IPurchaseRepository repository;
    private final InventoryBusiness inventory;

    public PurchaseBusiness(IPurchaseRepository repository, InventoryBusiness inventory) {
        this.repository = Objects.requireNonNull(repository);
        this.inventory = Objects.requireNonNull(inventory);
    }

    public PurchaseOrder create(IUnitOfWork unit, long companyId, long supplierId,
                                String orderNumber, List<PurchaseOrderLine> lines) {
        orderNumber=OperationValues.required(orderNumber,"Order number",64);
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Purchase order requires lines");
        }
        for (PurchaseOrderLine line : lines) {
            if (line == null || line.orderedQuantity() == null || line.orderedQuantity().signum() <= 0) {
                throw new IllegalArgumentException("Ordered quantity must be positive");
            }
        }
        return repository.save(unit, new PurchaseOrder(null, companyId, supplierId,
            orderNumber, "DRAFT", 0, null, null, List.of()), lines);
    }

    public PurchaseOrder find(IUnitOfWork unit, long id) {
        return repository.findPurchaseById(unit, id)
            .orElseThrow(() -> new NotFoundException("Purchase order not found"));
    }

    public List<PurchaseOrder> findByCompany(IUnitOfWork unit, long companyId) {
        return repository.findPurchasesByCompany(unit, companyId);
    }

    public PurchaseOrder receive(IUnitOfWork unit, long id, long version, long locationId,
                                 List<PurchaseReceiveLine> receiveLines, Long actorId) {
        PurchaseOrder order = find(unit, id);
        requireOpenOrder(order, version);
        validateReceipt(order, receiveLines);
        Map<Long, PurchaseOrderLine> updatedLines = new HashMap<>();
        for (PurchaseReceiveLine receipt : receiveLines) {
            PurchaseOrderLine updated = repository.receiveLine(unit, receipt.lineId(), receipt.quantity());
            updatedLines.put(updated.id(), updated);
            inventory.receive(unit, locationId, updated.productId(), receipt.quantity(),
                "PURCHASE", id, "Purchase receipt", actorId);
        }
        List<PurchaseOrderLine> lines = order.lines().stream()
            .map(line -> updatedLines.getOrDefault(line.id(), line)).toList();
        boolean complete = lines.stream()
            .allMatch(line -> line.receivedQuantity().compareTo(line.orderedQuantity()) == 0);
        return saveStatus(unit, order, complete ? "RECEIVED" : order.status(), lines);
    }

    private void validateReceipt(PurchaseOrder order, List<PurchaseReceiveLine> receipts) {
        if (receipts == null || receipts.isEmpty()) {
            throw new IllegalArgumentException("Receive requires at least one line");
        }
        Map<Long, PurchaseOrderLine> lines = new HashMap<>();
        order.lines().forEach(line -> lines.put(line.id(), line));
        var seen = new HashSet<Long>();
        for (PurchaseReceiveLine receipt : receipts) {
            if (receipt == null || !seen.add(receipt.lineId())) {
                throw new IllegalArgumentException("Receipt lines must be non-null and unique");
            }
            PurchaseOrderLine line = lines.get(receipt.lineId());
            if (line == null) {
                throw new IllegalArgumentException("Receipt line does not belong to this purchase order");
            }
            BigDecimal quantity = receipt.quantity();
            if (quantity == null || quantity.signum() <= 0
                || quantity.compareTo(line.orderedQuantity().subtract(line.receivedQuantity())) > 0) {
                throw new IllegalArgumentException("Received quantity must be positive and not exceed outstanding quantity");
            }
        }
    }

    public PurchaseOrder updateStatus(IUnitOfWork unit, long id, long version, String status) {
        PurchaseOrder order = find(unit, id);
        requireOpenOrder(order, version);
        if ("RECEIVED".equals(status)) {
            throw new ConflictException("Use the receipt operation to complete a purchase order");
        }
        if (status == null || !List.of("DRAFT", "CONFIRMED", "CANCELLED").contains(status)) {
            throw new IllegalArgumentException("Invalid purchase status");
        }
        if (order.lines().stream().anyMatch(line -> line.receivedQuantity().signum() > 0)) {
            throw new ConflictException("A partially received order cannot change status manually");
        }
        return saveStatus(unit, order, status, order.lines());
    }

    private static void requireOpenOrder(PurchaseOrder order, long version) {
        if (order.version() != version) {
            throw new ConcurrencyException("Purchase order changed concurrently");
        }
        if ("RECEIVED".equals(order.status()) || "CANCELLED".equals(order.status())) {
            throw new ConflictException("Purchase order is closed");
        }
    }

    private PurchaseOrder saveStatus(IUnitOfWork unit, PurchaseOrder order, String status,
                                     List<PurchaseOrderLine> lines) {
        return repository.save(unit, new PurchaseOrder(order.id(), order.companyId(), order.supplierId(),
            order.orderNumber(), status, order.version(), order.createdAt(), order.updatedAt(), lines), lines);
    }
}

package com.wms.business.operations;

import java.util.List;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import com.wms.business.errors.ConcurrencyException;
import com.wms.business.errors.ConflictException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.ISalesRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class SalesBusiness {
    private final ISalesRepository repository;
    private final InventoryBusiness inventory;

    public SalesBusiness(ISalesRepository repository, InventoryBusiness inventory) {
        this.repository = Objects.requireNonNull(repository);
        this.inventory = Objects.requireNonNull(inventory);
    }

    public SalesOrder create(IUnitOfWork unit, long companyId, long customerId,
                             String orderNumber, List<SalesOrderLine> lines) {
        orderNumber=OperationValues.required(orderNumber,"Order number",64);
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Sales order requires lines");
        }
        for (SalesOrderLine line : lines) {
            if (line == null || line.quantity() == null || line.quantity().signum() <= 0) {
                throw new IllegalArgumentException("Sales quantity must be positive");
            }
        }
        return repository.save(unit, new SalesOrder(null, companyId, customerId,
            orderNumber, "DRAFT", 0, null, null, List.of()), lines);
    }

    public SalesOrder find(IUnitOfWork unit, long id) {
        return repository.findSalesById(unit, id)
            .orElseThrow(() -> new NotFoundException("Sales order not found"));
    }

    public List<SalesOrder> findByCompany(IUnitOfWork unit, long companyId) {
        return repository.findSalesByCompany(unit, companyId);
    }

    public SalesOrder dispatch(IUnitOfWork unit, long id, long version, long locationId,
                               List<SalesDispatchLine> dispatchLines, Long actorId) {
        SalesOrder order = find(unit, id);
        requireOpenOrder(order, version);
        validateDispatch(order, dispatchLines);
        Map<Long, SalesOrderLine> updatedLines = new HashMap<>();
        for (SalesDispatchLine dispatch : dispatchLines) {
            SalesOrderLine updated = repository.dispatchLine(unit, dispatch.lineId(), dispatch.quantity());
            updatedLines.put(updated.id(), updated);
            inventory.dispatch(unit, locationId, updated.productId(), dispatch.quantity(),
                "SALES", id, "Sales dispatch", actorId);
        }
        List<SalesOrderLine> lines = order.lines().stream()
            .map(line -> updatedLines.getOrDefault(line.id(), line)).toList();
        boolean complete = lines.stream()
            .allMatch(line -> line.dispatchedQuantity().compareTo(line.quantity()) == 0);
        return saveStatus(unit, order, complete ? "DISPATCHED" : order.status(), lines);
    }

    private void validateDispatch(SalesOrder order, List<SalesDispatchLine> dispatches) {
        if (dispatches == null || dispatches.isEmpty()) {
            throw new IllegalArgumentException("Dispatch requires at least one line");
        }
        Map<Long, SalesOrderLine> lines = new HashMap<>();
        order.lines().forEach(line -> lines.put(line.id(), line));
        var seen = new HashSet<Long>();
        for (SalesDispatchLine dispatch : dispatches) {
            if (dispatch == null || !seen.add(dispatch.lineId())) {
                throw new IllegalArgumentException("Dispatch lines must be non-null and unique");
            }
            SalesOrderLine line = lines.get(dispatch.lineId());
            if (line == null) {
                throw new IllegalArgumentException("Dispatch line does not belong to this sales order");
            }
            BigDecimal quantity = dispatch.quantity();
            if (quantity == null || quantity.signum() <= 0
                || quantity.compareTo(line.quantity().subtract(line.dispatchedQuantity())) > 0) {
                throw new IllegalArgumentException("Dispatched quantity must be positive and not exceed outstanding quantity");
            }
        }
    }

    public SalesOrder updateStatus(IUnitOfWork unit, long id, long version, String status) {
        SalesOrder order = find(unit, id);
        requireOpenOrder(order, version);
        if ("DISPATCHED".equals(status)) {
            throw new ConflictException("Use the dispatch operation to complete a sales order");
        }
        if (status == null || !List.of("DRAFT", "CONFIRMED", "CANCELLED").contains(status)) {
            throw new IllegalArgumentException("Invalid sales status");
        }
        if (order.lines().stream().anyMatch(line -> line.dispatchedQuantity().signum() > 0)) {
            throw new ConflictException("A partially dispatched order cannot change status manually");
        }
        return saveStatus(unit, order, status, order.lines());
    }

    private static void requireOpenOrder(SalesOrder order, long version) {
        if (order.version() != version) {
            throw new ConcurrencyException("Sales order changed concurrently");
        }
        if ("DISPATCHED".equals(order.status()) || "CANCELLED".equals(order.status())) {
            throw new ConflictException("Sales order is closed");
        }
    }

    private SalesOrder saveStatus(IUnitOfWork unit, SalesOrder order, String status,
                                  List<SalesOrderLine> lines) {
        return repository.save(unit, new SalesOrder(order.id(), order.companyId(), order.customerId(),
            order.orderNumber(), status, order.version(), order.createdAt(), order.updatedAt(), lines), lines);
    }
}

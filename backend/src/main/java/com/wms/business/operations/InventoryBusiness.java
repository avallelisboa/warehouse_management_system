package com.wms.business.operations;

import java.math.BigDecimal;
import java.util.List;
import com.wms.business.repositories.IInventoryRepository;
import com.wms.business.transactions.IUnitOfWork;
import com.wms.business.reporting.DashboardSummary;

public final class InventoryBusiness {
    private final IInventoryRepository repository;

    public InventoryBusiness(IInventoryRepository repository) {
        this.repository = repository;
    }

    public StockBalance receive(IUnitOfWork unit, long locationId, long productId,
                                BigDecimal quantity, String referenceType, Long referenceId,
                                String note, Long actorId) {
        requirePositiveQuantity(quantity);
        return adjust(unit, locationId, productId, quantity, "RECEPTION",
            referenceType, referenceId, note, actorId);
    }

    public StockBalance dispatch(IUnitOfWork unit, long locationId, long productId,
                                 BigDecimal quantity, String referenceType, Long referenceId,
                                 String note, Long actorId) {
        requirePositiveQuantity(quantity);
        return adjust(unit, locationId, productId, quantity.negate(), "DISPATCH",
            referenceType, referenceId, note, actorId);
    }

    public StockBalance adjust(IUnitOfWork unit, long locationId, long productId,
                               BigDecimal delta, String type, String referenceType,
                               Long referenceId, String note, Long actorId) {
        if (delta == null || delta.signum() == 0) {
            throw new IllegalArgumentException("Quantity must not be zero");
        }
        return repository.adjust(unit, locationId, productId, delta, type,
            referenceType, referenceId, note, actorId);
    }

    public List<StockBalance> balances(IUnitOfWork unit, long locationId) {
        return repository.balancesByLocation(unit, locationId);
    }

    public List<StockMovement> movements(IUnitOfWork unit, int limit) {
        return repository.movements(unit, limit);
    }

    public DashboardSummary dashboard(IUnitOfWork unit) {
        return repository.dashboard(unit);
    }

    public void transfer(IUnitOfWork unit, long fromLocation, long toLocation,
                         long productId, BigDecimal quantity, Long actorId) {
        requirePositiveQuantity(quantity);
        repository.adjust(unit, fromLocation, productId, quantity.negate(),
            "TRANSFER_OUT", "TRANSFER", null, "Warehouse transfer", actorId);
        repository.adjust(unit, toLocation, productId, quantity,
            "TRANSFER_IN", "TRANSFER", null, "Warehouse transfer", actorId);
    }

    private static void requirePositiveQuantity(BigDecimal quantity) {
        if (quantity == null || quantity.signum() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }
}

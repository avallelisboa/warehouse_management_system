package com.wms.business.repositories;

import java.util.Optional;
import java.util.List;
import com.wms.business.operations.PurchaseOrder;
import com.wms.business.operations.PurchaseOrderLine;
import com.wms.business.transactions.IUnitOfWork;

public interface IPurchaseRepository {
    /**
     * Saves an order aggregate, rejecting a stale version. Every update advances the
     * version, including receipts that leave the status unchanged. Line updates,
     * stock changes and this save must share one executor-owned unit of work so a
     * conflict rolls back the complete operation.
     */
    PurchaseOrder save(IUnitOfWork unitOfWork,PurchaseOrder order,List<PurchaseOrderLine> lines);
    Optional<PurchaseOrder> findPurchaseById(IUnitOfWork unitOfWork,long id);
    List<PurchaseOrder> findPurchasesByCompany(IUnitOfWork unitOfWork,long companyId);
    PurchaseOrderLine receiveLine(IUnitOfWork unitOfWork,long lineId,java.math.BigDecimal quantity);
}

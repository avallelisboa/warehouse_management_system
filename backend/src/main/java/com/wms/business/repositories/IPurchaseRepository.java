package com.wms.business.repositories;

import java.util.Optional;
import java.util.List;
import com.wms.business.operations.PurchaseOrder;
import com.wms.business.operations.PurchaseOrderLine;
import com.wms.business.transactions.IUnitOfWork;

public interface IPurchaseRepository {
    PurchaseOrder save(IUnitOfWork unitOfWork,PurchaseOrder order,List<PurchaseOrderLine> lines);
    Optional<PurchaseOrder> findPurchaseById(IUnitOfWork unitOfWork,long id);
    List<PurchaseOrder> findPurchasesByCompany(IUnitOfWork unitOfWork,long companyId);
    PurchaseOrderLine receiveLine(IUnitOfWork unitOfWork,long lineId,java.math.BigDecimal quantity);
}

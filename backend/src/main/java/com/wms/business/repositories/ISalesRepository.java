package com.wms.business.repositories;

import java.util.Optional;
import java.util.List;
import com.wms.business.operations.SalesOrder;
import com.wms.business.operations.SalesOrderLine;
import com.wms.business.transactions.IUnitOfWork;

public interface ISalesRepository {
    /**
     * Saves an order aggregate, rejecting a stale version. Every update advances the
     * version, including dispatches that leave the status unchanged. Line updates,
     * stock changes and this save must share one executor-owned unit of work so a
     * conflict rolls back the complete operation.
     */
    SalesOrder save(IUnitOfWork unitOfWork,SalesOrder order,List<SalesOrderLine> lines);
    Optional<SalesOrder> findSalesById(IUnitOfWork unitOfWork,long id);
    List<SalesOrder> findSalesByCompany(IUnitOfWork unitOfWork,long companyId);
    SalesOrderLine dispatchLine(IUnitOfWork unitOfWork,long lineId,java.math.BigDecimal quantity);
}

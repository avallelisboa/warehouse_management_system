package com.wms.business.repositories;

import java.math.BigDecimal;
import java.util.List;
import com.wms.business.operations.StockBalance;
import com.wms.business.operations.StockMovement;
import com.wms.business.transactions.IUnitOfWork;
import com.wms.business.reporting.DashboardSummary;

public interface IInventoryRepository {
    /** Locks the location until transaction end, including absent balances, for atomic stock validation. */
    StockBalance findOrCreateBalance(IUnitOfWork unitOfWork,long locationId,long productId);
    StockBalance adjust(IUnitOfWork unitOfWork,long locationId,long productId,BigDecimal quantityDelta,String movementType,String referenceType,Long referenceId,String note,Long actorId);
    List<StockBalance> balancesByLocation(IUnitOfWork unitOfWork,long locationId);
    List<StockMovement> movements(IUnitOfWork unitOfWork,int limit);
    DashboardSummary dashboard(IUnitOfWork unitOfWork);
    List<StockMovement> movements(IUnitOfWork unitOfWork,Long companyId,int limit);
    DashboardSummary dashboard(IUnitOfWork unitOfWork,Long companyId);
}

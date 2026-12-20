package com.wms.business.reporting;

import java.util.List;

public record DashboardSummary(long companyCount,long warehouseCount,long productCount,
                               long supplierCount,long customerCount,long purchaseCount,long salesCount,
                               java.math.BigDecimal stockQuantity,List<LowStockItem> lowStock,
                               List<RecentMovement> recentMovements) {
}

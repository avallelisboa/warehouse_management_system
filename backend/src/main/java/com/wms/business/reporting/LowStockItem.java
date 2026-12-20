package com.wms.business.reporting;

import java.math.BigDecimal;

public record LowStockItem(long productId,String sku,String productName,BigDecimal quantity,BigDecimal threshold) {}

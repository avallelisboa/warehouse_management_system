package com.wms.business.operations;

import java.math.BigDecimal;

public record PurchaseOrderLine(Long id,long productId,BigDecimal orderedQuantity,BigDecimal receivedQuantity) {}

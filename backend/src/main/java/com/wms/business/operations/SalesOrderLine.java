package com.wms.business.operations;

import java.math.BigDecimal;

public record SalesOrderLine(Long id,long productId,BigDecimal quantity,BigDecimal dispatchedQuantity) {}

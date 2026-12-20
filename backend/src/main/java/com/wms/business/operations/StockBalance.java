package com.wms.business.operations;

import java.math.BigDecimal;

public record StockBalance(Long id,long locationId,long productId,BigDecimal quantity,long version) {}

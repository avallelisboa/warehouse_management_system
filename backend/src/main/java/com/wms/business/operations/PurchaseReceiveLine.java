package com.wms.business.operations;

import java.math.BigDecimal;

public record PurchaseReceiveLine(long lineId,BigDecimal quantity) {}

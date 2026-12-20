package com.wms.business.operations;

import java.math.BigDecimal;
import java.time.Instant;

public record StockMovement(Long id,long locationId,long productId,String type,BigDecimal quantity,String referenceType,Long referenceId,String note,Instant createdAt,Long createdBy) {}

package com.wms.business.reporting;

import java.math.BigDecimal;
import java.time.Instant;

public record RecentMovement(long id,long productId,String type,BigDecimal quantity,Instant createdAt) {}

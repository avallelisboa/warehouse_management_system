package com.wms.business.catalog;

import java.math.BigDecimal;
import java.time.Instant;

public record Product(Long id, Long categoryId, Long unitId, String sku, String name,
                      String description, boolean active, BigDecimal lowStockThreshold,
                      long version, Instant createdAt, Instant updatedAt,
                      Long createdBy, Long updatedBy) {
}

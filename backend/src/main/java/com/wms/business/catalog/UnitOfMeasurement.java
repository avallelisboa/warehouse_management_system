package com.wms.business.catalog;

import java.time.Instant;

public record UnitOfMeasurement(Long id, String code, String name, int decimalPlaces,
                                 boolean active, long version, Instant createdAt, Instant updatedAt,
                                 Long createdBy, Long updatedBy) {
}

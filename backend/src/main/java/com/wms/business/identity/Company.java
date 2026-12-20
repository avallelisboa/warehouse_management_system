package com.wms.business.identity;

import java.time.Instant;

public record Company(
    Long id,
    String code,
    String name,
    boolean active,
    long version,
    Instant createdAt,
    Instant updatedAt,
    Long createdBy,
    Long updatedBy
) {
}

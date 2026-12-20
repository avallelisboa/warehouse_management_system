package com.wms.business.catalog;

import java.time.Instant;

public record Category(Long id, Long parentId, String code, String name, boolean active,
                       long version, Instant createdAt, Instant updatedAt,
                       Long createdBy, Long updatedBy) {
}

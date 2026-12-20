package com.wms.business.identity;

import java.time.Instant;

public record ApplicationUser(
    Long id,
    String username,
    String email,
    String displayName,
    String passwordHash,
    SystemRole systemRole,
    boolean active,
    boolean mustChangePassword,
    long version,
    Instant createdAt,
    Instant updatedAt,
    Long createdBy,
    Long updatedBy
) {
}

package com.wms.business.identity;

import java.time.Instant;

public record CompanyMembership(
    Long id,
    Long userId,
    Long companyId,
    MembershipRole role,
    boolean active,
    long version,
    Instant createdAt,
    Instant updatedAt,
    Long createdBy,
    Long updatedBy
) {
}

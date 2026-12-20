package com.wms.servicelayer.identity;

import java.time.Instant;
import java.util.List;

public final class IdentityResponses {
    private IdentityResponses() {}

    public record PageRequest(int page, int size, String sortBy, String sortDirection, String search) {}
    public record PageResponse<T>(List<T> content, long totalElements, int page, int size) {}

    public record CompanyResponse(long id, String code, String name, boolean active, long version,
                                  Instant createdAt, Instant updatedAt) {}

    public record UserResponse(long id, String username, String email, String displayName,
                               String systemRole, boolean active, boolean mustChangePassword,
                               long version, Instant createdAt, Instant updatedAt) {}

    public record MembershipResponse(long id, long userId, long companyId, String role,
                                     boolean active, long version,
                                     Instant createdAt, Instant updatedAt) {}

    public record AuthenticationResponse(long id, String username, String email, String displayName,
                                         String systemRole, boolean mustChangePassword, long version,
                                         List<MembershipSummary> memberships) {}

    public record MembershipSummary(long companyId, String role, boolean active) {}
}

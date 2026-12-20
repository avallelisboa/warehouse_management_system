package com.wms.api.identity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class IdentityDtos {
    private IdentityDtos() {}

    public record CompanyCreateRequest(
        @NotBlank @Size(max=32) String code,
        @NotBlank @Size(max=255) String name
    ) {}

    public record CompanyUpdateRequest(
        long version,
        @NotBlank @Size(max=32) String code,
        @NotBlank @Size(max=255) String name,
        boolean active
    ) {}

    public record CompanyDeactivateRequest(long version) {}

    public record UserCreateRequest(
        @NotBlank @Size(min=3,max=100) String username,
        @NotBlank @Email @Size(max=255) String email,
        @NotBlank @Size(max=255) String displayName,
        @NotBlank @Size(min=12,max=128) String password,
        String systemRole,
        boolean mustChangePassword
    ) {}

    public record UserUpdateRequest(
        long version,
        @NotBlank @Size(min=3,max=100) String username,
        @NotBlank @Email @Size(max=255) String email,
        @NotBlank @Size(max=255) String displayName,
        String systemRole,
        boolean active,
        boolean mustChangePassword
    ) {}

    public record UserDeactivateRequest(long version) {}

    public record ChangePasswordRequest(
        long version,
        @NotBlank @Size(min=12,max=128) String currentPassword,
        @NotBlank @Size(min=12,max=128) String newPassword
    ) {}

    public record ResetPasswordRequest(
        long version,
        @NotBlank @Size(min=12,max=128) String newPassword,
        boolean mustChangePassword
    ) {}

    public record MembershipAssignRequest(long userId, long companyId, String role) {}
    public record MembershipUpdateRequest(long version, String role, boolean active) {}

    public record CompanyResponse(long id, String code, String name, boolean active, long version,
                                  java.time.Instant createdAt, java.time.Instant updatedAt) {}

    public record UserResponse(long id, String username, String email, String displayName,
                               String systemRole, boolean active, boolean mustChangePassword,
                               long version, java.time.Instant createdAt, java.time.Instant updatedAt) {}

    public record MembershipResponse(long id, long userId, long companyId, String role,
                                     boolean active, long version,
                                     java.time.Instant createdAt, java.time.Instant updatedAt) {}
}

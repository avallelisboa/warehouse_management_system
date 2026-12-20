package com.wms.api.identity;

import com.wms.servicelayer.identity.IdentityResponses;

public final class IdentityMappers {
    private IdentityMappers() {}

    public static IdentityDtos.CompanyResponse company(IdentityResponses.CompanyResponse company) {
        return new IdentityDtos.CompanyResponse(company.id(), company.code(), company.name(), company.active(),
            company.version(), company.createdAt(), company.updatedAt());
    }

    public static IdentityDtos.UserResponse user(IdentityResponses.UserResponse user) {
        return new IdentityDtos.UserResponse(user.id(), user.username(), user.email(), user.displayName(),
            user.systemRole(), user.active(), user.mustChangePassword(), user.version(),
            user.createdAt(), user.updatedAt());
    }

    public static IdentityDtos.MembershipResponse membership(IdentityResponses.MembershipResponse membership) {
        return new IdentityDtos.MembershipResponse(membership.id(), membership.userId(), membership.companyId(),
            membership.role(), membership.active(), membership.version(), membership.createdAt(), membership.updatedAt());
    }
}

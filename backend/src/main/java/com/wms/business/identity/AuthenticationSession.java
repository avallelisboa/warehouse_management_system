package com.wms.business.identity;

import java.util.List;

public record AuthenticationSession(
    ApplicationUser user,
    List<CompanyMembership> memberships
) {
}

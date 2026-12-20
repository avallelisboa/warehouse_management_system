package com.wms.servicelayer.identity;

import com.wms.business.identity.AuthenticationBusiness;
import com.wms.business.transactions.IUnitOfWorkExecutor;

public final class DefaultAuthenticationService implements IAuthenticationService {
    private final AuthenticationBusiness authenticationBusiness;
    private final IUnitOfWorkExecutor unitOfWorkExecutor;

    public DefaultAuthenticationService(AuthenticationBusiness authenticationBusiness,
                                        IUnitOfWorkExecutor unitOfWorkExecutor) {
        this.authenticationBusiness = authenticationBusiness;
        this.unitOfWorkExecutor = unitOfWorkExecutor;
    }

    @Override
    public IdentityResponses.AuthenticationResponse current(long userId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> {
            var session = authenticationBusiness.current(unitOfWork, userId);
            var memberships = session.memberships().stream()
                .map(membership -> new IdentityResponses.MembershipSummary(
                    membership.companyId(), membership.role().name(), membership.active()))
                .toList();
            var user = session.user();
            return new IdentityResponses.AuthenticationResponse(
                user.id(), user.username(), user.email(), user.displayName(),
                user.systemRole().name(), user.mustChangePassword(), user.version(), memberships);
        });
    }
}

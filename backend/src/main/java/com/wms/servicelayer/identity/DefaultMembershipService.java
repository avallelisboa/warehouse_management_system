package com.wms.servicelayer.identity;

import java.util.List;
import com.wms.business.identity.MembershipBusiness;
import com.wms.business.identity.MembershipRole;
import com.wms.business.transactions.IUnitOfWorkExecutor;

public final class DefaultMembershipService implements IMembershipService {
    private final MembershipBusiness membershipBusiness;
    private final IUnitOfWorkExecutor unitOfWorkExecutor;

    public DefaultMembershipService(MembershipBusiness membershipBusiness, IUnitOfWorkExecutor unitOfWorkExecutor) {
        this.membershipBusiness = membershipBusiness;
        this.unitOfWorkExecutor = unitOfWorkExecutor;
    }

    @Override
    public IdentityResponses.MembershipResponse assign(MembershipCommands.Assign command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(membershipBusiness.assign(
            unitOfWork, command.userId(), command.companyId(), MembershipRole.valueOf(command.role().toUpperCase()), actorId)));
    }

    @Override
    public IdentityResponses.MembershipResponse update(long id, MembershipCommands.Update command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(membershipBusiness.update(
            unitOfWork, id, command.version(), MembershipRole.valueOf(command.role().toUpperCase()), command.active(), actorId)));
    }

    @Override
    public IdentityResponses.MembershipResponse find(long id) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(membershipBusiness.find(unitOfWork, id)));
    }

    @Override
    public List<IdentityResponses.MembershipResponse> findByUser(long userId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork ->
            membershipBusiness.findByUser(unitOfWork, userId).stream().map(this::map).toList());
    }

    @Override
    public List<IdentityResponses.MembershipResponse> findByCompany(long companyId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork ->
            membershipBusiness.findByCompany(unitOfWork, companyId).stream().map(this::map).toList());
    }

    private IdentityResponses.MembershipResponse map(com.wms.business.identity.CompanyMembership membership) {
        return new IdentityResponses.MembershipResponse(membership.id(), membership.userId(), membership.companyId(),
            membership.role().name(), membership.active(), membership.version(),
            membership.createdAt(), membership.updatedAt());
    }
}

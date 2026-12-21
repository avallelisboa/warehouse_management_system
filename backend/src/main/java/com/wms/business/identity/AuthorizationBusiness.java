package com.wms.business.identity;

import java.util.List;
import com.wms.business.errors.ForbiddenException;
import com.wms.business.repositories.ICompanyRepository;
import com.wms.business.repositories.IMembershipRepository;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWork;

/** Authorization is evaluated against current records, never cached company context. */
public final class AuthorizationBusiness {
    public enum Permission { READ, OPERATE, MANAGE }
    private final IUserRepository users;
    private final IMembershipRepository memberships;
    private final ICompanyRepository companies;

    public AuthorizationBusiness(IUserRepository users, IMembershipRepository memberships,
                                 ICompanyRepository companies) {
        this.users = users;
        this.memberships = memberships;
        this.companies = companies;
    }

    public ApplicationUser actor(IUnitOfWork unit, long actorId) {
        return users.findById(unit, actorId).filter(ApplicationUser::active)
            .orElseThrow(() -> new ForbiddenException("Active account required"));
    }

    public void company(IUnitOfWork unit, long actorId, long companyId, Permission permission) {
        ApplicationUser actor = actor(unit, actorId);
        Company company = companies.findById(unit, companyId)
            .orElseThrow(() -> new ForbiddenException("Company access denied"));
        if (!company.active() && permission != Permission.READ) {
            throw new ForbiddenException("Company is inactive");
        }
        if (actor.systemRole() == SystemRole.SYSTEM_ADMIN) return;
        if (!company.active()) throw new ForbiddenException("Company is inactive");
        CompanyMembership membership = memberships.find(unit, actorId, companyId)
            .filter(CompanyMembership::active)
            .orElseThrow(() -> new ForbiddenException("Company access denied"));
        boolean permitted = switch (permission) {
            case READ -> true;
            case OPERATE -> membership.role() != MembershipRole.VIEWER;
            case MANAGE -> membership.role() == MembershipRole.OWNER || membership.role() == MembershipRole.ADMIN;
        };
        if (!permitted) throw new ForbiddenException("Insufficient company permission");
    }

    public void report(IUnitOfWork unit, long actorId, Long companyId) {
        if (companyId != null) {
            company(unit, actorId, companyId, Permission.READ);
        } else if (actor(unit, actorId).systemRole() != SystemRole.SYSTEM_ADMIN) {
            throw new ForbiddenException("All-company reporting requires a system administrator");
        }
    }

    public List<Company> companies(IUnitOfWork unit, long actorId) {
        if (actor(unit, actorId).systemRole() == SystemRole.SYSTEM_ADMIN) {
            return companies.search(unit, new PageRequest(0, 100, "name", "asc", null)).content();
        }
        return memberships.findByUser(unit, actorId).stream().filter(CompanyMembership::active)
            .map(membership -> companies.findById(unit, membership.companyId()).orElse(null))
            .filter(company -> company != null && company.active()).toList();
    }
}

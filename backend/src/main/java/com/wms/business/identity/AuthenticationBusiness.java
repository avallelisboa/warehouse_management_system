package com.wms.business.identity;

import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.IMembershipRepository;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class AuthenticationBusiness {
    private final IUserRepository userRepository;
    private final IMembershipRepository membershipRepository;
    private final com.wms.business.repositories.ICompanyRepository companies;

    public AuthenticationBusiness(IUserRepository userRepository,
                                  IMembershipRepository membershipRepository,
                                  com.wms.business.repositories.ICompanyRepository companies) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.companies=companies;
    }

    public AuthenticationSession current(IUnitOfWork unitOfWork, long userId) {
        ApplicationUser user = userRepository.findById(unitOfWork, userId)
            .orElseThrow(() -> new NotFoundException("Authenticated user not found"));
        if (!user.active()) {
            throw new NotFoundException("Authenticated user is inactive");
        }
        return new AuthenticationSession(user, membershipRepository.findByUser(unitOfWork, userId).stream()
            .filter(CompanyMembership::active)
            .filter(m->companies.findById(unitOfWork,m.companyId()).map(Company::active).orElse(false)).toList());
    }

    public AuthenticationSession lookup(IUnitOfWork unit,String username) {
        var user=userRepository.findByUsername(unit,username)
            .orElseThrow(()->new NotFoundException("User not found"));
        return current(unit,user.id());
    }
}

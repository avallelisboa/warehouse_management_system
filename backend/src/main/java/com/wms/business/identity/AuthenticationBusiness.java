package com.wms.business.identity;

import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.IMembershipRepository;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class AuthenticationBusiness {
    private final IUserRepository userRepository;
    private final IMembershipRepository membershipRepository;

    public AuthenticationBusiness(IUserRepository userRepository,
                                  IMembershipRepository membershipRepository) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
    }

    public AuthenticationSession current(IUnitOfWork unitOfWork, long userId) {
        ApplicationUser user = userRepository.findById(unitOfWork, userId)
            .orElseThrow(() -> new NotFoundException("Authenticated user not found"));
        if (!user.active()) {
            throw new NotFoundException("Authenticated user is inactive");
        }
        return new AuthenticationSession(user, membershipRepository.findByUser(unitOfWork, userId));
    }
}

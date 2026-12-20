package com.wms.business.identity;

import java.util.List;
import com.wms.business.errors.ConflictException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.ICompanyRepository;
import com.wms.business.repositories.IMembershipRepository;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class MembershipBusiness {
    private final IMembershipRepository membershipRepository;
    private final IUserRepository userRepository;
    private final ICompanyRepository companyRepository;

    public MembershipBusiness(IMembershipRepository membershipRepository,
                              IUserRepository userRepository,
                              ICompanyRepository companyRepository) {
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
    }

    public CompanyMembership assign(IUnitOfWork unitOfWork, long userId, long companyId,
                                    MembershipRole role, Long actorId) {
        if (userRepository.findById(unitOfWork, userId).isEmpty()) throw new NotFoundException("User not found");
        if (companyRepository.findById(unitOfWork, companyId).isEmpty()) throw new NotFoundException("Company not found");

        if (membershipRepository.find(unitOfWork, userId, companyId).isPresent()) {
            throw new ConflictException("Membership already exists");
        }

        return membershipRepository.save(unitOfWork,
            new CompanyMembership(null, userId, companyId, role, true, 0, null, null, actorId, actorId));
    }

    public CompanyMembership update(IUnitOfWork unitOfWork, long membershipId, long version,
                                    MembershipRole role, boolean active, Long actorId) {
        CompanyMembership membership = membershipRepository.findById(unitOfWork, membershipId)
            .orElseThrow(() -> new NotFoundException("Membership not found"));

        return membershipRepository.save(unitOfWork, new CompanyMembership(
            membership.id(), membership.userId(), membership.companyId(), role, active, version,
            membership.createdAt(), membership.updatedAt(), membership.createdBy(), actorId));
    }

    public CompanyMembership find(IUnitOfWork unitOfWork, long id) {
        return membershipRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Membership not found"));
    }

    public List<CompanyMembership> findByUser(IUnitOfWork unitOfWork, long userId) {
        return membershipRepository.findByUser(unitOfWork, userId);
    }

    public List<CompanyMembership> findByCompany(IUnitOfWork unitOfWork, long companyId) {
        return membershipRepository.findByCompany(unitOfWork, companyId);
    }
}

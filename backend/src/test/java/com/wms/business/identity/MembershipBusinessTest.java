package com.wms.business.identity;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import com.wms.business.errors.ConflictException;
import com.wms.business.repositories.ICompanyRepository;
import com.wms.business.repositories.IMembershipRepository;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWork;

class MembershipBusinessTest {
    @Test
    void rejectsDuplicateMembership() {
        IMembershipRepository membershipRepository = mock(IMembershipRepository.class);
        IUserRepository userRepository = mock(IUserRepository.class);
        ICompanyRepository companyRepository = mock(ICompanyRepository.class);
        IUnitOfWork unitOfWork = mock(IUnitOfWork.class);

        when(userRepository.findById(unitOfWork, 1L)).thenReturn(Optional.of(
            new ApplicationUser(1L, "user", "user@example.com", "User", "hash",
                SystemRole.USER, true, false, 0, null, null, null, null)));
        when(companyRepository.findById(unitOfWork, 2L)).thenReturn(Optional.of(
            new Company(2L, "ACME", "Acme", true, 0, null, null, null, null)));
        when(membershipRepository.find(unitOfWork, 1L, 2L)).thenReturn(Optional.of(
            new CompanyMembership(3L, 1L, 2L, MembershipRole.MEMBER, true, 0,
                null, null, null, null)));

        MembershipBusiness business = new MembershipBusiness(membershipRepository, userRepository, companyRepository);

        assertThrows(ConflictException.class,
            () -> business.assign(unitOfWork, 1L, 2L, MembershipRole.MEMBER, 1L));
    }
}

package com.wms.business.identity;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import com.wms.business.errors.ConflictException;
import com.wms.business.repositories.ICompanyRepository;
import com.wms.business.transactions.IUnitOfWork;

class CompanyBusinessTest {
    @Test
    void rejectsDuplicateCompanyCode() {
        ICompanyRepository repository = mock(ICompanyRepository.class);
        IUnitOfWork unitOfWork = mock(IUnitOfWork.class);
        when(repository.findByCode(unitOfWork, "ACME"))
            .thenReturn(Optional.of(new Company(1L, "ACME", "Existing", true, 0, null, null, null, null)));

        CompanyBusiness business = new CompanyBusiness(repository);

        assertThrows(ConflictException.class,
            () -> business.create(unitOfWork, "acme", "Acme", 1L));
    }

    @Test
    void createsNormalizedCompany() {
        ICompanyRepository repository = mock(ICompanyRepository.class);
        IUnitOfWork unitOfWork = mock(IUnitOfWork.class);
        when(repository.findByCode(eq(unitOfWork), eq("ACME"))).thenReturn(Optional.empty());
        when(repository.save(eq(unitOfWork), any(Company.class)))
            .thenAnswer(invocation -> invocation.getArgument(1));

        CompanyBusiness business = new CompanyBusiness(repository);
        Company company = business.create(unitOfWork, " acme ", "Acme Group", 1L);

        org.junit.jupiter.api.Assertions.assertEquals("ACME", company.code());
        org.junit.jupiter.api.Assertions.assertEquals("Acme Group", company.name());
        verify(repository).save(eq(unitOfWork), any(Company.class));
    }
}

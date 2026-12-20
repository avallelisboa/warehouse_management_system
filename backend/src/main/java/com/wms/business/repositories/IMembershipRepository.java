package com.wms.business.repositories;

import java.util.List;
import java.util.Optional;
import com.wms.business.identity.CompanyMembership;
import com.wms.business.transactions.IUnitOfWork;

public interface IMembershipRepository {
    Optional<CompanyMembership> findById(IUnitOfWork unitOfWork, long id);
    Optional<CompanyMembership> find(IUnitOfWork unitOfWork, long userId, long companyId);
    List<CompanyMembership> findByUser(IUnitOfWork unitOfWork, long userId);
    List<CompanyMembership> findByCompany(IUnitOfWork unitOfWork, long companyId);
    CompanyMembership save(IUnitOfWork unitOfWork, CompanyMembership membership);
}

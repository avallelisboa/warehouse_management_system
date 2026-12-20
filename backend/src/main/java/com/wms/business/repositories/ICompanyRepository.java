package com.wms.business.repositories;

import java.util.Optional;
import com.wms.business.identity.Company;
import com.wms.business.identity.PageRequest;
import com.wms.business.identity.PageResult;
import com.wms.business.transactions.IUnitOfWork;

public interface ICompanyRepository {
    Optional<Company> findById(IUnitOfWork unitOfWork, long id);
    Optional<Company> findByCode(IUnitOfWork unitOfWork, String code);
    PageResult<Company> search(IUnitOfWork unitOfWork, PageRequest request);
    Company save(IUnitOfWork unitOfWork, Company company);
}

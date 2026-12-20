package com.wms.business.repositories;

import java.util.Optional;
import com.wms.business.identity.ApplicationUser;
import com.wms.business.identity.PageRequest;
import com.wms.business.identity.PageResult;
import com.wms.business.transactions.IUnitOfWork;

public interface IUserRepository {
    Optional<ApplicationUser> findById(IUnitOfWork unitOfWork, long id);
    Optional<ApplicationUser> findByUsername(IUnitOfWork unitOfWork, String username);
    Optional<ApplicationUser> findByEmail(IUnitOfWork unitOfWork, String email);
    long count(IUnitOfWork unitOfWork);
    PageResult<ApplicationUser> search(IUnitOfWork unitOfWork, PageRequest request);
    ApplicationUser save(IUnitOfWork unitOfWork, ApplicationUser user);
}

package com.wms.business.repositories;

import java.util.List;
import java.util.Optional;
import com.wms.business.catalog.Category;
import com.wms.business.transactions.IUnitOfWork;

public interface ICategoryRepository {
    Optional<Category> findById(IUnitOfWork unitOfWork, long id);
    Optional<Category> findByCode(IUnitOfWork unitOfWork, String code);
    List<Category> findAll(IUnitOfWork unitOfWork, Boolean active);
    Category save(IUnitOfWork unitOfWork, Category category);
}

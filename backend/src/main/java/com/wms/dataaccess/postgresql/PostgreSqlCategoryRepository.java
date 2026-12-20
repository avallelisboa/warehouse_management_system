package com.wms.dataaccess.postgresql;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import com.wms.business.catalog.Category;
import com.wms.business.errors.ConcurrencyException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.ICategoryRepository;
import com.wms.business.transactions.IUnitOfWork;
import com.wms.dataaccess.postgresql.entity.CategoryEntity;

public final class PostgreSqlCategoryRepository implements ICategoryRepository {
    @Override public Optional<Category> findById(IUnitOfWork unitOfWork,long id){CategoryEntity entity=entityManager(unitOfWork).find(CategoryEntity.class,id);return Optional.ofNullable(entity).map(this::map);}
    @Override public Optional<Category> findByCode(IUnitOfWork unitOfWork,String code){List<CategoryEntity> entities=entityManager(unitOfWork).createQuery("select c from CategoryEntity c where c.code=:code",CategoryEntity.class).setParameter("code",code).setMaxResults(1).getResultList();return entities.stream().findFirst().map(this::map);}
    @Override public List<Category> findAll(IUnitOfWork unitOfWork,Boolean active){EntityManager em=entityManager(unitOfWork);String jpql=active==null?"select c from CategoryEntity c order by c.name":"select c from CategoryEntity c where c.active=:active order by c.name";var query=em.createQuery(jpql,CategoryEntity.class);if(active!=null)query.setParameter("active",active);return query.getResultList().stream().map(this::map).toList();}
    @Override public Category save(IUnitOfWork unitOfWork,Category category){EntityManager em=entityManager(unitOfWork);CategoryEntity entity;if(category.id()==null){entity=new CategoryEntity(category.parentId(),category.code(),category.name(),category.createdBy());em.persist(entity);}else{entity=em.find(CategoryEntity.class,category.id());if(entity==null)throw new NotFoundException("Category not found");if(entity.getVersion()!=category.version())throw new ConcurrencyException("Category changed concurrently");entity.setParentId(category.parentId());entity.setCode(category.code());entity.setName(category.name());entity.setActive(category.active());entity.setUpdatedBy(category.updatedBy());}try{em.flush();}catch(OptimisticLockException exception){throw new ConcurrencyException("Category changed concurrently");}return map(entity);}
    private EntityManager entityManager(IUnitOfWork unitOfWork){if(!(unitOfWork instanceof PostgreSqlUnitOfWork uow))throw new IllegalArgumentException("Category repository requires PostgreSQL Unit of Work");return uow.entityManager();}
    private Category map(CategoryEntity entity){return new Category(entity.getId(),entity.getParentId(),entity.getCode(),entity.getName(),entity.isActive(),entity.getVersion(),entity.getCreatedAt(),entity.getUpdatedAt(),entity.getCreatedBy(),entity.getUpdatedBy());}
}

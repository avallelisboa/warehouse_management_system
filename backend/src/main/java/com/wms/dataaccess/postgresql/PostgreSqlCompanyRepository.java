package com.wms.dataaccess.postgresql;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;

import com.wms.business.errors.ConcurrencyException;
import com.wms.business.identity.Company;
import com.wms.business.identity.PageRequest;
import com.wms.business.identity.PageResult;
import com.wms.business.repositories.ICompanyRepository;
import com.wms.business.transactions.IUnitOfWork;
import com.wms.dataaccess.postgresql.entity.CompanyEntity;

public final class PostgreSqlCompanyRepository implements ICompanyRepository {
    private static final Set<String> SORT_FIELDS = Set.of("code", "name", "active", "createdAt", "updatedAt");

    @Override
    public Optional<Company> findById(IUnitOfWork unitOfWork, long id) {
        CompanyEntity entity = entityManager(unitOfWork).find(CompanyEntity.class, id);
        return Optional.ofNullable(entity).map(this::map);
    }

    @Override
    public Optional<Company> findByCode(IUnitOfWork unitOfWork, String code) {
        List<CompanyEntity> entities = entityManager(unitOfWork).createQuery(
            "select c from CompanyEntity c where c.code = :code", CompanyEntity.class)
            .setParameter("code", code)
            .setMaxResults(1)
            .getResultList();
        return entities.stream().findFirst().map(this::map);
    }

    @Override
    public PageResult<Company> search(IUnitOfWork unitOfWork, PageRequest request) {
        EntityManager entityManager = entityManager(unitOfWork);
        String sortField = sortField(request.sortBy());
        String direction = "desc".equalsIgnoreCase(request.sortDirection()) ? "desc" : "asc";
        String search = request.search() == null ? "" : request.search().trim().toLowerCase();

        String where = search.isBlank()
            ? ""
            : " where lower(c.code) like :search or lower(c.name) like :search";

        var query = entityManager.createQuery(
            "select c from CompanyEntity c" + where + " order by c." + sortField + " " + direction,
            CompanyEntity.class);
        if (!search.isBlank()) query.setParameter("search", "%" + search + "%");

        List<CompanyEntity> entities = query
            .setFirstResult(request.page() * request.size())
            .setMaxResults(request.size())
            .getResultList();

        var countQuery = entityManager.createQuery(
            "select count(c) from CompanyEntity c" + where,
            Long.class);
        if (!search.isBlank()) countQuery.setParameter("search", "%" + search + "%");
        Long total = countQuery.getSingleResult();

        return new PageResult<>(entities.stream().map(this::map).toList(), total, request.page(), request.size());
    }

    @Override
    public Company save(IUnitOfWork unitOfWork, Company company) {
        EntityManager entityManager = entityManager(unitOfWork);

        CompanyEntity entity;
        if (company.id() == null) {
            entity = new CompanyEntity(company.code(), company.name(), company.createdBy());
            entityManager.persist(entity);
        } else {
            entity = entityManager.find(CompanyEntity.class, company.id());
            if (entity == null) {
                throw new com.wms.business.errors.NotFoundException("Company not found");
            }
            if (entity.getVersion() != company.version()) {
                throw new ConcurrencyException("Company changed concurrently");
            }
            entity.setCode(company.code());
            entity.setName(company.name());
            entity.setActive(company.active());
            entity.setUpdatedBy(company.updatedBy());
        }

        try {
            entityManager.flush();
        } catch (OptimisticLockException exception) {
            throw new ConcurrencyException("Company changed concurrently");
        }
        return map(entity);
    }

    private EntityManager entityManager(IUnitOfWork unitOfWork) {
        if (!(unitOfWork instanceof PostgreSqlUnitOfWork postgresqlUnitOfWork)) {
            throw new IllegalArgumentException("Company repository requires a PostgreSQL Unit of Work");
        }
        return postgresqlUnitOfWork.entityManager();
    }

    private String sortField(String sortBy) {
        if (sortBy == null || !SORT_FIELDS.contains(sortBy)) return "name";
        if ("createdAt".equals(sortBy)) return "createdAt";
        if ("updatedAt".equals(sortBy)) return "updatedAt";
        return sortBy;
    }

    private Company map(CompanyEntity entity) {
        return new Company(entity.getId(), entity.getCode(), entity.getName(), entity.isActive(),
            entity.getVersion(), entity.getCreatedAt(), entity.getUpdatedAt(), entity.getCreatedBy(), entity.getUpdatedBy());
    }
}

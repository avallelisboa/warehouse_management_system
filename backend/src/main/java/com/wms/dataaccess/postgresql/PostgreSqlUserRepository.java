package com.wms.dataaccess.postgresql;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;

import com.wms.business.errors.ConcurrencyException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.identity.ApplicationUser;
import com.wms.business.identity.PageRequest;
import com.wms.business.identity.PageResult;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWork;
import com.wms.dataaccess.postgresql.entity.ApplicationUserEntity;

public final class PostgreSqlUserRepository implements IUserRepository {
    private static final Set<String> SORT_FIELDS = Set.of("username", "email", "displayName", "active", "createdAt", "updatedAt");

    @Override
    public Optional<ApplicationUser> findById(IUnitOfWork unitOfWork, long id) {
        ApplicationUserEntity entity = entityManager(unitOfWork).find(ApplicationUserEntity.class, id);
        return Optional.ofNullable(entity).map(this::map);
    }

    @Override
    public Optional<ApplicationUser> findByUsername(IUnitOfWork unitOfWork, String username) {
        List<ApplicationUserEntity> entities = entityManager(unitOfWork).createQuery(
            "select u from ApplicationUserEntity u where lower(u.username) = :username", ApplicationUserEntity.class)
            .setParameter("username", username.toLowerCase())
            .setMaxResults(1)
            .getResultList();
        return entities.stream().findFirst().map(this::map);
    }

    @Override
    public Optional<ApplicationUser> findByEmail(IUnitOfWork unitOfWork, String email) {
        List<ApplicationUserEntity> entities = entityManager(unitOfWork).createQuery(
            "select u from ApplicationUserEntity u where lower(u.email) = :email", ApplicationUserEntity.class)
            .setParameter("email", email.toLowerCase())
            .setMaxResults(1)
            .getResultList();
        return entities.stream().findFirst().map(this::map);
    }

    @Override
    public long count(IUnitOfWork unitOfWork) {
        return entityManager(unitOfWork).createQuery(
            "select count(u) from ApplicationUserEntity u", Long.class).getSingleResult();
    }

    @Override
    public PageResult<ApplicationUser> search(IUnitOfWork unitOfWork, PageRequest request) {
        EntityManager entityManager = entityManager(unitOfWork);
        String sortField = SORT_FIELDS.contains(request.sortBy()) ? request.sortBy() : "username";
        String direction = "desc".equalsIgnoreCase(request.sortDirection()) ? "desc" : "asc";
        String search = request.search() == null ? "" : request.search().trim().toLowerCase();
        String where = search.isBlank()
            ? ""
            : " where lower(u.username) like :search or lower(u.email) like :search or lower(u.displayName) like :search";

        var query = entityManager.createQuery(
            "select u from ApplicationUserEntity u" + where + " order by u." + sortField + " " + direction,
            ApplicationUserEntity.class);
        if (!search.isBlank()) query.setParameter("search", "%" + search + "%");

        List<ApplicationUserEntity> entities = query
            .setFirstResult(request.page() * request.size())
            .setMaxResults(request.size())
            .getResultList();

        var countQuery = entityManager.createQuery(
            "select count(u) from ApplicationUserEntity u" + where,
            Long.class);
        if (!search.isBlank()) countQuery.setParameter("search", "%" + search + "%");
        Long total = countQuery.getSingleResult();

        return new PageResult<>(entities.stream().map(this::map).toList(), total, request.page(), request.size());
    }

    @Override
    public ApplicationUser save(IUnitOfWork unitOfWork, ApplicationUser user) {
        EntityManager entityManager = entityManager(unitOfWork);
        ApplicationUserEntity entity;

        if (user.id() == null) {
            entity = new ApplicationUserEntity();
            entity.initialize(user.username(), user.email(), user.displayName(), user.passwordHash(),
                user.systemRole(), user.mustChangePassword(), user.createdBy());
            entityManager.persist(entity);
        } else {
            entity = entityManager.find(ApplicationUserEntity.class, user.id());
            if (entity == null) throw new NotFoundException("User not found");
            if (entity.getVersion() != user.version()) throw new ConcurrencyException("User changed concurrently");
            entity.setUsername(user.username());
            entity.setEmail(user.email());
            entity.setDisplayName(user.displayName());
            entity.setPasswordHash(user.passwordHash());
            entity.setSystemRole(user.systemRole());
            entity.setActive(user.active());
            entity.setMustChangePassword(user.mustChangePassword());
            entity.setUpdatedBy(user.updatedBy());
        }

        try {
            entityManager.flush();
        } catch (OptimisticLockException exception) {
            throw new ConcurrencyException("User changed concurrently");
        }
        return map(entity);
    }

    private EntityManager entityManager(IUnitOfWork unitOfWork) {
        if (!(unitOfWork instanceof PostgreSqlUnitOfWork postgresqlUnitOfWork)) {
            throw new IllegalArgumentException("User repository requires a PostgreSQL Unit of Work");
        }
        return postgresqlUnitOfWork.entityManager();
    }

    private ApplicationUser map(ApplicationUserEntity entity) {
        return new ApplicationUser(entity.getId(), entity.getUsername(), entity.getEmail(), entity.getDisplayName(),
            entity.getPasswordHash(), entity.getSystemRole(), entity.isActive(), entity.isMustChangePassword(),
            entity.getVersion(), entity.getCreatedAt(), entity.getUpdatedAt(), entity.getCreatedBy(), entity.getUpdatedBy());
    }
}

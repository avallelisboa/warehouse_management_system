package com.wms.dataaccess.postgresql;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;

import com.wms.business.errors.ConcurrencyException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.identity.CompanyMembership;
import com.wms.business.repositories.IMembershipRepository;
import com.wms.business.transactions.IUnitOfWork;
import com.wms.dataaccess.postgresql.entity.CompanyMembershipEntity;

public final class PostgreSqlMembershipRepository implements IMembershipRepository {
    @Override
    public Optional<CompanyMembership> findById(IUnitOfWork unitOfWork, long id) {
        CompanyMembershipEntity entity = entityManager(unitOfWork).find(CompanyMembershipEntity.class, id);
        return Optional.ofNullable(entity).map(this::map);
    }

    @Override
    public Optional<CompanyMembership> find(IUnitOfWork unitOfWork, long userId, long companyId) {
        List<CompanyMembershipEntity> entities = entityManager(unitOfWork).createQuery(
            "select m from CompanyMembershipEntity m where m.userId = :userId and m.companyId = :companyId",
            CompanyMembershipEntity.class)
            .setParameter("userId", userId)
            .setParameter("companyId", companyId)
            .setMaxResults(1)
            .getResultList();
        return entities.stream().findFirst().map(this::map);
    }

    @Override
    public List<CompanyMembership> findByUser(IUnitOfWork unitOfWork, long userId) {
        return entityManager(unitOfWork).createQuery(
            "select m from CompanyMembershipEntity m where m.userId = :userId and m.active = true",
            CompanyMembershipEntity.class)
            .setParameter("userId", userId)
            .getResultList().stream().map(this::map).toList();
    }

    @Override
    public List<CompanyMembership> findByCompany(IUnitOfWork unitOfWork, long companyId) {
        return entityManager(unitOfWork).createQuery(
            "select m from CompanyMembershipEntity m where m.companyId = :companyId",
            CompanyMembershipEntity.class)
            .setParameter("companyId", companyId)
            .getResultList().stream().map(this::map).toList();
    }

    @Override
    public CompanyMembership save(IUnitOfWork unitOfWork, CompanyMembership membership) {
        EntityManager entityManager = entityManager(unitOfWork);
        CompanyMembershipEntity entity;

        if (membership.id() == null) {
            entity = new CompanyMembershipEntity(membership.userId(), membership.companyId(), membership.role(), membership.createdBy());
            entityManager.persist(entity);
        } else {
            entity = entityManager.find(CompanyMembershipEntity.class, membership.id());
            if (entity == null) throw new NotFoundException("Membership not found");
            if (entity.getVersion() != membership.version()) throw new ConcurrencyException("Membership changed concurrently");
            entity.setRole(membership.role());
            entity.setActive(membership.active());
            entity.setUpdatedBy(membership.updatedBy());
        }

        try {
            entityManager.flush();
        } catch (OptimisticLockException exception) {
            throw new ConcurrencyException("Membership changed concurrently");
        }
        return map(entity);
    }

    private EntityManager entityManager(IUnitOfWork unitOfWork) {
        if (!(unitOfWork instanceof PostgreSqlUnitOfWork postgresqlUnitOfWork)) {
            throw new IllegalArgumentException("Membership repository requires a PostgreSQL Unit of Work");
        }
        return postgresqlUnitOfWork.entityManager();
    }

    private CompanyMembership map(CompanyMembershipEntity entity) {
        return new CompanyMembership(entity.getId(), entity.getUserId(), entity.getCompanyId(), entity.getRole(),
            entity.isActive(), entity.getVersion(), entity.getCreatedAt(), entity.getUpdatedAt(),
            entity.getCreatedBy(), entity.getUpdatedBy());
    }
}

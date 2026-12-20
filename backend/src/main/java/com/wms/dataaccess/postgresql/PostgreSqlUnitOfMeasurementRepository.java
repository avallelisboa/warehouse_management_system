package com.wms.dataaccess.postgresql;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import com.wms.business.catalog.UnitOfMeasurement;
import com.wms.business.errors.ConcurrencyException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.IUnitOfMeasurementRepository;
import com.wms.business.transactions.IUnitOfWork;
import com.wms.dataaccess.postgresql.entity.UnitOfMeasurementEntity;

public final class PostgreSqlUnitOfMeasurementRepository implements IUnitOfMeasurementRepository {
    @Override public Optional<UnitOfMeasurement> findById(IUnitOfWork unitOfWork,long id){UnitOfMeasurementEntity entity=entityManager(unitOfWork).find(UnitOfMeasurementEntity.class,id);return Optional.ofNullable(entity).map(this::map);}
    @Override public Optional<UnitOfMeasurement> findByCode(IUnitOfWork unitOfWork,String code){List<UnitOfMeasurementEntity> entities=entityManager(unitOfWork).createQuery("select u from UnitOfMeasurementEntity u where u.code=:code",UnitOfMeasurementEntity.class).setParameter("code",code).setMaxResults(1).getResultList();return entities.stream().findFirst().map(this::map);}
    @Override public List<UnitOfMeasurement> findAll(IUnitOfWork unitOfWork,Boolean active){EntityManager em=entityManager(unitOfWork);String jpql=active==null?"select u from UnitOfMeasurementEntity u order by u.name":"select u from UnitOfMeasurementEntity u where u.active=:active order by u.name";var query=em.createQuery(jpql,UnitOfMeasurementEntity.class);if(active!=null)query.setParameter("active",active);return query.getResultList().stream().map(this::map).toList();}
    @Override public UnitOfMeasurement save(IUnitOfWork unitOfWork,UnitOfMeasurement unit){EntityManager em=entityManager(unitOfWork);UnitOfMeasurementEntity entity;if(unit.id()==null){entity=new UnitOfMeasurementEntity(unit.code(),unit.name(),unit.decimalPlaces(),unit.createdBy());em.persist(entity);}else{entity=em.find(UnitOfMeasurementEntity.class,unit.id());if(entity==null)throw new NotFoundException("Unit of measurement not found");if(entity.getVersion()!=unit.version())throw new ConcurrencyException("Unit changed concurrently");entity.setCode(unit.code());entity.setName(unit.name());entity.setDecimalPlaces(unit.decimalPlaces());entity.setActive(unit.active());entity.setUpdatedBy(unit.updatedBy());}try{em.flush();}catch(OptimisticLockException exception){throw new ConcurrencyException("Unit changed concurrently");}return map(entity);}
    private EntityManager entityManager(IUnitOfWork unitOfWork){if(!(unitOfWork instanceof PostgreSqlUnitOfWork uow))throw new IllegalArgumentException("Unit repository requires PostgreSQL Unit of Work");return uow.entityManager();}
    private UnitOfMeasurement map(UnitOfMeasurementEntity entity){return new UnitOfMeasurement(entity.getId(),entity.getCode(),entity.getName(),entity.getDecimalPlaces(),entity.isActive(),entity.getVersion(),entity.getCreatedAt(),entity.getUpdatedAt(),entity.getCreatedBy(),entity.getUpdatedBy());}
}

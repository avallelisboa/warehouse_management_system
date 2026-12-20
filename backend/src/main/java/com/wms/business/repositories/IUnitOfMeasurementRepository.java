package com.wms.business.repositories;

import java.util.List;
import java.util.Optional;
import com.wms.business.catalog.UnitOfMeasurement;
import com.wms.business.transactions.IUnitOfWork;

public interface IUnitOfMeasurementRepository {
    Optional<UnitOfMeasurement> findById(IUnitOfWork unitOfWork, long id);
    Optional<UnitOfMeasurement> findByCode(IUnitOfWork unitOfWork, String code);
    List<UnitOfMeasurement> findAll(IUnitOfWork unitOfWork, Boolean active);
    UnitOfMeasurement save(IUnitOfWork unitOfWork, UnitOfMeasurement unit);
}

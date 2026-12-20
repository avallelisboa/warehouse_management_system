package com.wms.business.catalog;

import java.util.List;
import com.wms.business.errors.ConflictException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.IUnitOfMeasurementRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class UnitOfMeasurementBusiness {
    private final IUnitOfMeasurementRepository repository;

    public UnitOfMeasurementBusiness(IUnitOfMeasurementRepository repository) {
        this.repository = repository;
    }

    public UnitOfMeasurement create(IUnitOfWork unitOfWork, String code, String name,
                                     int decimalPlaces, Long actorId) {
        String normalizedCode = normalizeCode(code);
        validateName(name);
        validateDecimalPlaces(decimalPlaces);
        if (repository.findByCode(unitOfWork, normalizedCode).isPresent()) {
            throw new ConflictException("Unit of measurement code already exists");
        }
        return repository.save(unitOfWork, new UnitOfMeasurement(
            null, normalizedCode, name.trim(), decimalPlaces, true, 0,
            null, null, actorId, actorId));
    }

    public UnitOfMeasurement update(IUnitOfWork unitOfWork, long id, long version, String code,
                                    String name, int decimalPlaces, boolean active, Long actorId) {
        UnitOfMeasurement existing = repository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Unit of measurement not found"));
        String normalizedCode = normalizeCode(code);
        validateName(name);
        validateDecimalPlaces(decimalPlaces);
        repository.findByCode(unitOfWork, normalizedCode)
            .filter(unit -> !unit.id().equals(id))
            .ifPresent(unit -> { throw new ConflictException("Unit of measurement code already exists"); });
        return repository.save(unitOfWork, new UnitOfMeasurement(id, normalizedCode, name.trim(), decimalPlaces,
            active, version, existing.createdAt(), existing.updatedAt(), existing.createdBy(), actorId));
    }

    public UnitOfMeasurement find(IUnitOfWork unitOfWork, long id) {
        return repository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Unit of measurement not found"));
    }

    public List<UnitOfMeasurement> findAll(IUnitOfWork unitOfWork, Boolean active) {
        return repository.findAll(unitOfWork, active);
    }

    private String normalizeCode(String code) {
        if (code == null || code.trim().isEmpty()) throw new IllegalArgumentException("Unit code is required");
        String normalized = code.trim().toUpperCase();
        if (!normalized.matches("[A-Z0-9_-]{1,32}")) throw new IllegalArgumentException("Invalid unit code");
        return normalized;
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Unit name is required");
        if (name.trim().length() > 255) throw new IllegalArgumentException("Unit name is too long");
    }

    private void validateDecimalPlaces(int decimalPlaces) {
        if (decimalPlaces < 0 || decimalPlaces > 6) {
            throw new IllegalArgumentException("Decimal places must be from 0 to 6");
        }
    }
}

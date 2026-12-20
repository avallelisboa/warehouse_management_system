package com.wms.business.identity;

import java.time.Instant;
import com.wms.business.errors.ConflictException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.ICompanyRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class CompanyBusiness {
    private final ICompanyRepository companyRepository;

    public CompanyBusiness(ICompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public Company create(IUnitOfWork unitOfWork, String code, String name, Long actorId) {
        String normalizedCode = validateCode(code);
        String normalizedName = validateName(name);

        if (companyRepository.findByCode(unitOfWork, normalizedCode).isPresent()) {
            throw new ConflictException("A company with this code already exists");
        }

        return companyRepository.save(unitOfWork, new Company(
            null, normalizedCode, normalizedName, true, 0,
            null, null, actorId, actorId));
    }

    public Company update(IUnitOfWork unitOfWork, long id, long version, String code, String name,
                          boolean active, Long actorId) {
        Company company = companyRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Company not found"));

        String normalizedCode = validateCode(code);
        String normalizedName = validateName(name);
        companyRepository.findByCode(unitOfWork, normalizedCode)
            .filter(existing -> !existing.id().equals(id))
            .ifPresent(existing -> { throw new ConflictException("A company with this code already exists"); });

        return companyRepository.save(unitOfWork, new Company(
            company.id(), normalizedCode, normalizedName, active, version,
            company.createdAt(), company.updatedAt(), company.createdBy(), actorId));
    }

    public Company deactivate(IUnitOfWork unitOfWork, long id, long version, Long actorId) {
        Company company = companyRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Company not found"));

        return companyRepository.save(unitOfWork, new Company(
            company.id(), company.code(), company.name(), false, version,
            company.createdAt(), company.updatedAt(), company.createdBy(), actorId));
    }

    public Company find(IUnitOfWork unitOfWork, long id) {
        return companyRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Company not found"));
    }

    public PageResult<Company> search(IUnitOfWork unitOfWork, PageRequest request) {
        return companyRepository.search(unitOfWork, request);
    }

    private String validateCode(String code) {
        if (code == null || code.trim().isEmpty()) throw new IllegalArgumentException("Company code is required");
        String normalized = code.trim().toUpperCase();
        if (!normalized.matches("[A-Z0-9_-]{2,32}")) {
            throw new IllegalArgumentException("Company code must contain 2 to 32 letters, digits, underscores or hyphens");
        }
        return normalized;
    }

    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Company name is required");
        String normalized = name.trim();
        if (normalized.length() > 255) throw new IllegalArgumentException("Company name is too long");
        return normalized;
    }
}

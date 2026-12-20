package com.wms.business.catalog;

import java.util.List;
import com.wms.business.errors.ConflictException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.ICategoryRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class CategoryBusiness {
    private final ICategoryRepository repository;

    public CategoryBusiness(ICategoryRepository repository) {
        this.repository = repository;
    }

    public Category create(IUnitOfWork unitOfWork, Long parentId, String code, String name, Long actorId) {
        String normalizedCode = normalizeCode(code);
        String normalizedName = normalizeName(name);
        validateParent(unitOfWork, parentId, null);
        if (repository.findByCode(unitOfWork, normalizedCode).isPresent()) {
            throw new ConflictException("Category code already exists");
        }
        return repository.save(unitOfWork, new Category(null, parentId, normalizedCode, normalizedName,
            true, 0, null, null, actorId, actorId));
    }

    public Category update(IUnitOfWork unitOfWork, long id, long version, Long parentId,
                          String code, String name, boolean active, Long actorId) {
        Category existing = repository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Category not found"));
        String normalizedCode = normalizeCode(code);
        String normalizedName = normalizeName(name);
        validateParent(unitOfWork, parentId, id);
        repository.findByCode(unitOfWork, normalizedCode)
            .filter(category -> !category.id().equals(id))
            .ifPresent(category -> { throw new ConflictException("Category code already exists"); });

        return repository.save(unitOfWork, new Category(id, parentId, normalizedCode, normalizedName,
            active, version, existing.createdAt(), existing.updatedAt(), existing.createdBy(), actorId));
    }

    public Category find(IUnitOfWork unitOfWork, long id) {
        return repository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Category not found"));
    }

    public List<Category> findAll(IUnitOfWork unitOfWork, Boolean active) {
        return repository.findAll(unitOfWork, active);
    }

    private void validateParent(IUnitOfWork unitOfWork, Long parentId, Long categoryId) {
        if (parentId == null) return;
        if (categoryId != null && parentId.equals(categoryId)) {
            throw new IllegalArgumentException("A category cannot be its own parent");
        }
        Category parent = repository.findById(unitOfWork, parentId)
            .orElseThrow(() -> new IllegalArgumentException("Parent category not found"));
        if (!parent.active()) throw new IllegalArgumentException("Parent category is inactive");

        if (categoryId != null) {
            Category cursor = parent;
            while (cursor.parentId() != null) {
                if (cursor.parentId().equals(categoryId)) {
                    throw new IllegalArgumentException("Category hierarchy cannot contain cycles");
                }
                cursor = repository.findById(unitOfWork, cursor.parentId())
                    .orElseThrow(() -> new IllegalArgumentException("Category hierarchy is invalid"));
            }
        }
    }

    private String normalizeCode(String code) {
        if (code == null || code.trim().isEmpty()) throw new IllegalArgumentException("Category code is required");
        String normalized = code.trim().toUpperCase();
        if (!normalized.matches("[A-Z0-9_-]{2,32}")) throw new IllegalArgumentException("Invalid category code");
        return normalized;
    }

    private String normalizeName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Category name is required");
        String normalized = name.trim();
        if (normalized.length() > 255) throw new IllegalArgumentException("Category name is too long");
        return normalized;
    }
}

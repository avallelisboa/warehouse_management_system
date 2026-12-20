package com.wms.business.catalog;

import java.math.BigDecimal;
import java.util.List;
import com.wms.business.errors.ConflictException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.ICategoryRepository;
import com.wms.business.repositories.IProductRepository;
import com.wms.business.repositories.IUnitOfMeasurementRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class ProductBusiness {
    private final IProductRepository productRepository;
    private final ICategoryRepository categoryRepository;
    private final IUnitOfMeasurementRepository unitRepository;

    public ProductBusiness(IProductRepository productRepository,
                           ICategoryRepository categoryRepository,
                           IUnitOfMeasurementRepository unitRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.unitRepository = unitRepository;
    }

    public Product create(IUnitOfWork unitOfWork, Long categoryId, Long unitId, String sku,
                          String name, String description, BigDecimal lowStockThreshold,
                          List<String> barcodes, Long actorId) {
        String normalizedSku = normalizeSku(sku);
        validateName(name);
        validateThreshold(lowStockThreshold);
        validateCategory(unitOfWork, categoryId);
        validateUnit(unitOfWork, unitId);
        if (productRepository.findBySku(unitOfWork, normalizedSku).isPresent()) {
            throw new ConflictException("SKU already exists");
        }

        Product product = productRepository.save(unitOfWork, new Product(
            null, categoryId, unitId, normalizedSku, name.trim(), description,
            true, lowStockThreshold == null ? BigDecimal.ZERO : lowStockThreshold,
            0, null, null, actorId, actorId));

        List<String> normalizedBarcodes = normalizeBarcodes(barcodes);
        for (int index = 0; index < normalizedBarcodes.size(); index++) {
            productRepository.saveBarcode(unitOfWork,
                new ProductBarcode(null, product.id(), normalizedBarcodes.get(index), index == 0, 0));
        }
        return product;
    }

    public Product update(IUnitOfWork unitOfWork, long id, long version, Long categoryId, Long unitId,
                          String sku, String name, String description, boolean active,
                          BigDecimal lowStockThreshold, Long actorId) {
        Product existing = productRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Product not found"));
        String normalizedSku = normalizeSku(sku);
        validateName(name);
        validateThreshold(lowStockThreshold);
        validateCategory(unitOfWork, categoryId);
        validateUnit(unitOfWork, unitId);
        productRepository.findBySku(unitOfWork, normalizedSku)
            .filter(product -> !product.id().equals(id))
            .ifPresent(product -> { throw new ConflictException("SKU already exists"); });

        return productRepository.save(unitOfWork, new Product(
            id, categoryId, unitId, normalizedSku, name.trim(), description, active,
            lowStockThreshold == null ? BigDecimal.ZERO : lowStockThreshold,
            version, existing.createdAt(), existing.updatedAt(), existing.createdBy(), actorId));
    }

    public Product find(IUnitOfWork unitOfWork, long id) {
        return productRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("Product not found"));
    }

    public CatalogPageResult<Product> search(IUnitOfWork unitOfWork, CatalogPageRequest request) {
        return productRepository.search(unitOfWork, request);
    }

    public ProductBarcode addBarcode(IUnitOfWork unitOfWork, long productId, String barcode,
                                     boolean primary, Long actorId) {
        if (productRepository.findById(unitOfWork, productId).isEmpty()) {
            throw new NotFoundException("Product not found");
        }
        String normalized = normalizeBarcode(barcode);
        return productRepository.saveBarcode(unitOfWork,
            new ProductBarcode(null, productId, normalized, primary, 0));
    }

    public List<ProductBarcode> findBarcodes(IUnitOfWork unitOfWork, long productId) {
        return productRepository.findBarcodes(unitOfWork, productId);
    }

    private void validateCategory(IUnitOfWork unitOfWork, Long categoryId) {
        if (categoryId != null && categoryRepository.findById(unitOfWork, categoryId).isEmpty()) {
            throw new IllegalArgumentException("Category not found");
        }
    }

    private void validateUnit(IUnitOfWork unitOfWork, Long unitId) {
        if (unitId == null) throw new IllegalArgumentException("Unit of measurement is required");
        if (unitRepository.findById(unitOfWork, unitId).isEmpty()) {
            throw new IllegalArgumentException("Unit of measurement not found");
        }
    }

    private String normalizeSku(String sku) {
        if (sku == null || sku.trim().isEmpty()) throw new IllegalArgumentException("SKU is required");
        String normalized = sku.trim().toUpperCase();
        if (normalized.length() > 64) throw new IllegalArgumentException("SKU is too long");
        return normalized;
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Product name is required");
        if (name.trim().length() > 255) throw new IllegalArgumentException("Product name is too long");
    }

    private void validateThreshold(BigDecimal threshold) {
        if (threshold != null && threshold.signum() < 0) {
            throw new IllegalArgumentException("Low-stock threshold cannot be negative");
        }
    }

    private List<String> normalizeBarcodes(List<String> barcodes) {
        if (barcodes == null || barcodes.isEmpty()) return List.of();
        java.util.LinkedHashSet<String> normalized = new java.util.LinkedHashSet<>();
        for (String barcode : barcodes) normalized.add(normalizeBarcode(barcode));
        return List.copyOf(normalized);
    }

    private String normalizeBarcode(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) throw new IllegalArgumentException("Barcode is required");
        String normalized = barcode.trim();
        if (normalized.length() > 128) throw new IllegalArgumentException("Barcode is too long");
        return normalized;
    }
}

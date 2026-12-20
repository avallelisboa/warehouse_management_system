package com.wms.business.catalog;

public record CatalogPageRequest(int page, int size, String sortBy, String sortDirection,
                                 String search, Long categoryId, Boolean active) {
    public CatalogPageRequest {
        if (page < 0) throw new IllegalArgumentException("Page cannot be negative");
        if (size < 1 || size > 100) throw new IllegalArgumentException("Page size must be from 1 to 100");
    }
}

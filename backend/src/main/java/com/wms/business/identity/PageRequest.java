package com.wms.business.identity;

public record PageRequest(int page, int size, String sortBy, String sortDirection, String search) {
    public PageRequest {
        if (page < 0) throw new IllegalArgumentException("Page cannot be negative");
        if (size < 1 || size > 100) throw new IllegalArgumentException("Page size must be from 1 to 100");
        if (sortDirection != null && !sortDirection.equalsIgnoreCase("asc") && !sortDirection.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException("Sort direction must be asc or desc");
        }
    }
}

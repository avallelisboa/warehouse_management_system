package com.wms.business.catalog;

import java.util.List;

public record CatalogPageResult<T>(List<T> content, long totalElements, int page, int size) {
}

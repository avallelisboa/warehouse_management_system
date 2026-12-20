package com.wms.servicelayer.catalog;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class CatalogResponses {
    private CatalogResponses() {}
    public record CategoryResponse(long id,Long parentId,String code,String name,boolean active,long version,Instant createdAt,Instant updatedAt){}
    public record UnitResponse(long id,String code,String name,int decimalPlaces,boolean active,long version,Instant createdAt,Instant updatedAt){}
    public record BarcodeResponse(long id,long productId,String barcode,boolean primary,long version){}
    public record ProductResponse(long id,Long categoryId,Long unitId,String sku,String name,String description,boolean active,BigDecimal lowStockThreshold,long version,Instant createdAt,Instant updatedAt,List<BarcodeResponse> barcodes){}
    public record PageResponse<T>(List<T> content,long totalElements,int page,int size){}
}

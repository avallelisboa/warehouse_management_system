package com.wms.servicelayer.catalog;

import java.math.BigDecimal;
import java.util.List;

public final class CatalogCommands {
    private CatalogCommands(){}
    public record CategoryCreate(Long parentId,String code,String name){}
    public record CategoryUpdate(long version,Long parentId,String code,String name,boolean active){}
    public record UnitCreate(String code,String name,int decimalPlaces){}
    public record UnitUpdate(long version,String code,String name,int decimalPlaces,boolean active){}
    public record ProductCreate(Long categoryId,Long unitId,String sku,String name,String description,BigDecimal lowStockThreshold,List<String> barcodes){}
    public record ProductUpdate(long version,Long categoryId,Long unitId,String sku,String name,String description,boolean active,BigDecimal lowStockThreshold){}
    public record ProductSearch(int page,int size,String sortBy,String sortDirection,String search,Long categoryId,Boolean active){}
}

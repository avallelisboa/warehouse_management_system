package com.wms.business.operations;

public record WarehouseLocation(Long id,long warehouseId,String code,String name,boolean active,long version) {}

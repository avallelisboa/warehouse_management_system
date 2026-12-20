package com.wms.business.operations;

public record Warehouse(Long id,long companyId,String code,String name,String address,boolean active,long version) {}

package com.wms.business.operations;

public record Supplier(Long id,long companyId,String code,String name,String email,String phone,boolean active,long version) {}

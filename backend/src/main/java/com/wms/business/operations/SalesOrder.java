package com.wms.business.operations;

import java.time.Instant;
import java.util.List;

public record SalesOrder(Long id,long companyId,long customerId,String orderNumber,String status,long version,Instant createdAt,Instant updatedAt,List<SalesOrderLine> lines) {}

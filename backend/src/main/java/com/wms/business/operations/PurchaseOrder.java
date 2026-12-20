package com.wms.business.operations;

import java.time.Instant;
import java.util.List;

public record PurchaseOrder(Long id,long companyId,long supplierId,String orderNumber,String status,long version,Instant createdAt,Instant updatedAt,List<PurchaseOrderLine> lines) {}

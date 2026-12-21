package com.wms.servicelayer.operations;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class OperationResponses {
    private OperationResponses(){}
    public record LowStockResponse(long productId,String sku,String productName,BigDecimal quantity,BigDecimal threshold){}
    public record RecentMovementResponse(long id,long productId,String type,BigDecimal quantity,Instant createdAt){}
    public record DashboardResponse(long companyCount,long warehouseCount,long productCount,long supplierCount,
                                    long customerCount,long purchaseCount,long salesCount,BigDecimal stockQuantity,
                                    List<LowStockResponse> lowStock,List<RecentMovementResponse> recentMovements){}
    public record WarehouseResponse(long id,long companyId,String code,String name,String address,boolean active,long version){}
    public record LocationResponse(long id,long warehouseId,String code,String name,boolean active,long version){}
    public record StockBalanceResponse(long id,long locationId,long productId,BigDecimal quantity,long version){}
    public record MovementResponse(long id,long locationId,long productId,String type,BigDecimal quantity,String referenceType,Long referenceId,String note,Instant createdAt,Long createdBy){}
    public record PartnerResponse(long id,long companyId,String code,String name,String email,String phone,boolean active,long version){}
    public record PurchaseLineResponse(long id,long productId,BigDecimal orderedQuantity,BigDecimal receivedQuantity){}
    public record PurchaseResponse(long id,long companyId,long supplierId,String orderNumber,String status,long version,Instant createdAt,Instant updatedAt,List<PurchaseLineResponse> lines){}
    public record SalesLineResponse(long id,long productId,BigDecimal quantity,BigDecimal dispatchedQuantity){}
    public record SalesResponse(long id,long companyId,long customerId,String orderNumber,String status,long version,Instant createdAt,Instant updatedAt,List<SalesLineResponse> lines){}
}

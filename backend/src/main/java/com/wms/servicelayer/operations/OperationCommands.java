package com.wms.servicelayer.operations;

import java.math.BigDecimal;
import java.util.List;

public final class OperationCommands {
    private OperationCommands(){}
    public record WarehouseCreate(long companyId,String code,String name,String address){}
    public record WarehouseUpdate(long version,String code,String name,String address,boolean active){}
    public record LocationCreate(String code,String name){}
    public record Receive(long locationId,long productId,BigDecimal quantity,String referenceType,Long referenceId,String note){}
    public record Dispatch(long locationId,long productId,BigDecimal quantity,String referenceType,Long referenceId,String note){}
    public record Adjust(long locationId,long productId,BigDecimal quantityDelta,String note){}
    public record Transfer(long fromLocationId,long toLocationId,long productId,BigDecimal quantity){}
    public record SupplierCreate(long companyId,String code,String name,String email,String phone){}
    public record CustomerCreate(long companyId,String code,String name,String email,String phone){}
    public record PurchaseLine(long productId,BigDecimal orderedQuantity){}
    public record PurchaseCreate(long companyId,long supplierId,String orderNumber,List<PurchaseLine> lines){}
    public record PurchaseStatus(long version,String status){}
    public record PurchaseReceive(long version,long locationId,List<PurchaseReceiveLine> lines){}
    public record PurchaseReceiveLine(long lineId,BigDecimal quantity){}
    public record SalesLine(long productId,BigDecimal quantity){}
    public record SalesCreate(long companyId,long customerId,String orderNumber,List<SalesLine> lines){}
    public record SalesStatus(long version,String status){}
    public record SalesDispatch(long version,long locationId,List<SalesDispatchLine> lines){}
    public record SalesDispatchLine(long lineId,BigDecimal quantity){}
}

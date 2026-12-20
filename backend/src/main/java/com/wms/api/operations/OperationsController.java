package com.wms.api.operations;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.wms.configuration.IdentityPrincipal;
import com.wms.servicelayer.ServiceFactory;
import com.wms.servicelayer.operations.IOperationsService;
import com.wms.servicelayer.operations.OperationCommands;

@RestController
@RequestMapping("/api")
public class OperationsController {
    private final IOperationsService service;
    public OperationsController(){service=ServiceFactory.getInstance().createOperationsService();}

    public record WarehouseCreateRequest(long companyId,String code,String name,String address){}
    public record WarehouseUpdateRequest(long version,String code,String name,String address,boolean active){}
    public record LocationCreateRequest(String code,String name){}
    public record StockRequest(long locationId,long productId,BigDecimal quantity,String referenceType,Long referenceId,String note){}
    public record AdjustRequest(long locationId,long productId,BigDecimal quantityDelta,String note){}
    public record TransferRequest(long fromLocationId,long toLocationId,long productId,BigDecimal quantity){}
    public record SupplierRequest(long companyId,String code,String name,String email,String phone){}
    public record CustomerRequest(long companyId,String code,String name,String email,String phone){}
    public record PurchaseLineRequest(long productId,BigDecimal orderedQuantity){}
    public record PurchaseCreateRequest(long companyId,long supplierId,String orderNumber,List<PurchaseLineRequest> lines){}
    public record PurchaseStatusRequest(long version,String status){}
    public record ReceiveLineRequest(long lineId,BigDecimal quantity){}
    public record ReceiveRequest(long locationId,List<ReceiveLineRequest> lines){}
    public record SalesLineRequest(long productId,BigDecimal quantity){}
    public record SalesCreateRequest(long companyId,long customerId,String orderNumber,List<SalesLineRequest> lines){}
    public record SalesStatusRequest(long version,String status){}
    public record DispatchLineRequest(long lineId,BigDecimal quantity){}
    public record DispatchRequest(long locationId,List<DispatchLineRequest> lines){}

    @GetMapping("/warehouses") @PreAuthorize("isAuthenticated()") public Object warehouses(@RequestParam long companyId)throws Exception{return service.warehouses(companyId);}
    @PostMapping("/warehouses") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object createWarehouse(@RequestBody WarehouseCreateRequest r,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return service.createWarehouse(new OperationCommands.WarehouseCreate(r.companyId(),r.code(),r.name(),r.address()),actor.getUserId());}
    @PutMapping("/warehouses/{id}") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object updateWarehouse(@PathVariable long id,@RequestBody WarehouseUpdateRequest r,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return service.updateWarehouse(id,new OperationCommands.WarehouseUpdate(r.version(),r.code(),r.name(),r.address(),r.active),actor.getUserId());}
    @GetMapping("/warehouses/{id}") public Object findWarehouse(@PathVariable long id)throws Exception{return service.findWarehouse(id);}
    @GetMapping("/warehouses/{id}/locations") public Object locations(@PathVariable long id)throws Exception{return service.locations(id);}
    @PostMapping("/warehouses/{id}/locations") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object createLocation(@PathVariable long id,@RequestBody LocationCreateRequest r,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return service.createLocation(id,new OperationCommands.LocationCreate(r.code(),r.name()),actor.getUserId());}

    @GetMapping("/inventory/balances") public Object balances(@RequestParam long locationId)throws Exception{return service.balances(locationId);}
    @GetMapping("/dashboard") public Object dashboard()throws Exception{return service.dashboard();}

    @GetMapping(value="/reports/movements.csv", produces="text/csv")
    public String movementsCsv(@RequestParam(defaultValue="500")int limit)throws Exception{
        var movements=service.movements(limit);
        StringBuilder csv=new StringBuilder("id,locationId,productId,type,quantity,referenceType,referenceId,createdAt\n");
        for(var movement:movements){csv.append(movement.id()).append(',').append(movement.locationId()).append(',').append(movement.productId()).append(',').append(movement.type()).append(',').append(movement.quantity()).append(',').append(movement.referenceType()==null?"":movement.referenceType()).append(',').append(movement.referenceId()==null?"":movement.referenceId()).append(',').append(movement.createdAt()).append('\n');}
        return csv.toString();
    }

    @GetMapping(value="/reports/stock.csv", produces="text/csv")
    public String stockCsv(@RequestParam long locationId)throws Exception{
        var balances=service.balances(locationId);
        StringBuilder csv=new StringBuilder("locationId,productId,quantity\n");
        for(var balance:balances){csv.append(balance.locationId()).append(',').append(balance.productId()).append(',').append(balance.quantity()).append('\n');}
        return csv.toString();
    }

    @GetMapping("/inventory/movements") public Object movements(@RequestParam(defaultValue="50")int limit)throws Exception{return service.movements(limit);}
    @PostMapping("/inventory/receive") @PreAuthorize("hasRole('SYSTEM_ADMIN') or isAuthenticated()") public Object receive(@RequestBody StockRequest r,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return service.receive(new OperationCommands.Receive(r.locationId(),r.productId(),r.quantity,r.referenceType,r.referenceId,r.note),actor.getUserId());}
    @PostMapping("/inventory/dispatch") @PreAuthorize("hasRole('SYSTEM_ADMIN') or isAuthenticated()") public Object dispatch(@RequestBody StockRequest r,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return service.dispatch(new OperationCommands.Dispatch(r.locationId(),r.productId(),r.quantity,r.referenceType,r.referenceId,r.note),actor.getUserId());}
    @PostMapping("/inventory/adjust") @PreAuthorize("hasRole('SYSTEM_ADMIN') or isAuthenticated()") public Object adjust(@RequestBody AdjustRequest r,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return service.adjust(new OperationCommands.Adjust(r.locationId(),r.productId(),r.quantityDelta,r.note),actor.getUserId());}
    @PostMapping("/inventory/transfer") @PreAuthorize("hasRole('SYSTEM_ADMIN') or isAuthenticated()") public Object transfer(@RequestBody TransferRequest r,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return service.transfer(new OperationCommands.Transfer(r.fromLocationId(),r.toLocationId(),r.productId(),r.quantity),actor.getUserId());}

    @GetMapping("/suppliers") public Object suppliers(@RequestParam long companyId)throws Exception{return service.suppliers(companyId);}
    @PostMapping("/suppliers") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object createSupplier(@RequestBody SupplierRequest r)throws Exception{return service.createSupplier(new OperationCommands.SupplierCreate(r.companyId(),r.code(),r.name(),r.email(),r.phone));}
    @GetMapping("/customers") public Object customers(@RequestParam long companyId)throws Exception{return service.customers(companyId);}
    @PostMapping("/customers") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object createCustomer(@RequestBody CustomerRequest r)throws Exception{return service.createCustomer(new OperationCommands.CustomerCreate(r.companyId(),r.code(),r.name(),r.email(),r.phone));}

    @GetMapping("/purchases") public Object purchases(@RequestParam long companyId)throws Exception{return service.purchases(companyId);}
    @PostMapping("/purchases") @PreAuthorize("hasRole('SYSTEM_ADMIN') or isAuthenticated()") public Object createPurchase(@RequestBody PurchaseCreateRequest r)throws Exception{return service.createPurchase(new OperationCommands.PurchaseCreate(r.companyId(),r.supplierId(),r.orderNumber(),r.lines().stream().map(l->new OperationCommands.PurchaseLine(l.productId(),l.orderedQuantity())).toList()));}
    @GetMapping("/purchases/{id}") public Object purchase(@PathVariable long id)throws Exception{return service.findPurchase(id);}
    @PatchMapping("/purchases/{id}/status") public Object purchaseStatus(@PathVariable long id,@RequestBody PurchaseStatusRequest r)throws Exception{return service.updatePurchaseStatus(id,new OperationCommands.PurchaseStatus(r.version,r.status));}
    @PostMapping("/purchases/{id}/receive") public Object purchaseReceive(@PathVariable long id,@RequestBody ReceiveRequest r,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return service.receivePurchase(id,new OperationCommands.PurchaseReceive(r.locationId,r.lines().stream().map(l->new OperationCommands.PurchaseReceiveLine(l.lineId(),l.quantity)).toList()),actor.getUserId());}

    @GetMapping("/sales") public Object sales(@RequestParam long companyId)throws Exception{return service.sales(companyId);}
    @PostMapping("/sales") @PreAuthorize("hasRole('SYSTEM_ADMIN') or isAuthenticated()") public Object createSales(@RequestBody SalesCreateRequest r)throws Exception{return service.createSales(new OperationCommands.SalesCreate(r.companyId(),r.customerId(),r.orderNumber(),r.lines().stream().map(l->new OperationCommands.SalesLine(l.productId(),l.quantity())).toList()));}
    @GetMapping("/sales/{id}") public Object sale(@PathVariable long id)throws Exception{return service.findSales(id);}
    @PatchMapping("/sales/{id}/status") public Object salesStatus(@PathVariable long id,@RequestBody SalesStatusRequest r)throws Exception{return service.updateSalesStatus(id,new OperationCommands.SalesStatus(r.version,r.status));}
    @PostMapping("/sales/{id}/dispatch") public Object salesDispatch(@PathVariable long id,@RequestBody DispatchRequest r,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return service.dispatchSales(id,new OperationCommands.SalesDispatch(r.locationId,r.lines().stream().map(l->new OperationCommands.SalesDispatchLine(l.lineId(),l.quantity)).toList()),actor.getUserId());}
}

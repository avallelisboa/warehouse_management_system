package com.wms.api.operations;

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

    public OperationsController() {
        service = ServiceFactory.getInstance().createOperationsService();
    }

    @GetMapping("/operations/companies")
    public Object companies(@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.accessibleCompanies(actor.getUserId());
    }

    @GetMapping("/warehouses")
    public Object warehouses(@RequestParam long companyId,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.warehouses(companyId,actor.getUserId());
    }
    @PostMapping("/warehouses")
    public Object createWarehouse(@RequestBody OperationCommands.WarehouseCreate command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.createWarehouse(command,actor.getUserId());
    }
    @PutMapping("/warehouses/{id}")
    public Object updateWarehouse(@PathVariable long id,@RequestBody OperationCommands.WarehouseUpdate command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.updateWarehouse(id,command,actor.getUserId());
    }
    @GetMapping("/warehouses/{id}")
    public Object warehouse(@PathVariable long id,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.findWarehouse(id,actor.getUserId());
    }
    @GetMapping("/warehouses/{id}/locations")
    public Object locations(@PathVariable long id,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.locations(id,actor.getUserId());
    }
    @PostMapping("/warehouses/{id}/locations")
    public Object createLocation(@PathVariable long id,@RequestBody OperationCommands.LocationCreate command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.createLocation(id,command,actor.getUserId());
    }
    @GetMapping("/inventory/balances")
    public Object balances(@RequestParam long locationId,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.balances(locationId,actor.getUserId());
    }
    @GetMapping("/inventory/movements")
    public Object movements(@RequestParam(required=false)Long companyId,@RequestParam(defaultValue="50")int limit,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.movements(companyId,limit,actor.getUserId());
    }
    @PostMapping("/inventory/receive")
    public Object receive(@RequestBody OperationCommands.Receive command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.receive(command,actor.getUserId());
    }
    @PostMapping("/inventory/dispatch")
    public Object dispatch(@RequestBody OperationCommands.Dispatch command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.dispatch(command,actor.getUserId());
    }
    @PostMapping("/inventory/adjust")
    public Object adjust(@RequestBody OperationCommands.Adjust command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.adjust(command,actor.getUserId());
    }
    @PostMapping("/inventory/transfer")
    public Object transfer(@RequestBody OperationCommands.Transfer command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.transfer(command,actor.getUserId());
    }
    @GetMapping("/suppliers")
    public Object suppliers(@RequestParam long companyId,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.suppliers(companyId,actor.getUserId());
    }
    @PostMapping("/suppliers")
    public Object createSupplier(@RequestBody OperationCommands.SupplierCreate command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.createSupplier(command,actor.getUserId());
    }
    @GetMapping("/customers")
    public Object customers(@RequestParam long companyId,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.customers(companyId,actor.getUserId());
    }
    @PostMapping("/customers")
    public Object createCustomer(@RequestBody OperationCommands.CustomerCreate command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.createCustomer(command,actor.getUserId());
    }
    @GetMapping("/purchases")
    public Object purchases(@RequestParam long companyId,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.purchases(companyId,actor.getUserId());
    }
    @PostMapping("/purchases")
    public Object createPurchase(@RequestBody OperationCommands.PurchaseCreate command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.createPurchase(command,actor.getUserId());
    }
    @GetMapping("/purchases/{id}")
    public Object purchase(@PathVariable long id,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.findPurchase(id,actor.getUserId());
    }
    @PatchMapping("/purchases/{id}/status")
    public Object purchaseStatus(@PathVariable long id,@RequestBody OperationCommands.PurchaseStatus command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.updatePurchaseStatus(id,command,actor.getUserId());
    }
    @PostMapping("/purchases/{id}/receive")
    public Object purchaseReceive(@PathVariable long id,@RequestBody OperationCommands.PurchaseReceive command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.receivePurchase(id,command,actor.getUserId());
    }
    @GetMapping("/sales")
    public Object sales(@RequestParam long companyId,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.sales(companyId,actor.getUserId());
    }
    @PostMapping("/sales")
    public Object createSales(@RequestBody OperationCommands.SalesCreate command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.createSales(command,actor.getUserId());
    }
    @GetMapping("/sales/{id}")
    public Object sale(@PathVariable long id,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.findSales(id,actor.getUserId());
    }
    @PatchMapping("/sales/{id}/status")
    public Object saleStatus(@PathVariable long id,@RequestBody OperationCommands.SalesStatus command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.updateSalesStatus(id,command,actor.getUserId());
    }
    @PostMapping("/sales/{id}/dispatch")
    public Object salesDispatch(@PathVariable long id,@RequestBody OperationCommands.SalesDispatch command,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.dispatchSales(id,command,actor.getUserId());
    }
    @GetMapping("/dashboard")
    public Object dashboard(@RequestParam(required=false)Long companyId,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        return service.dashboard(companyId,actor.getUserId());
    }
    @GetMapping(value="/reports/movements.csv",produces="text/csv")
    public String movementsCsv(@RequestParam(required=false)Long companyId,@RequestParam(defaultValue="500")int limit,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        StringBuilder csv=new StringBuilder("id,locationId,productId,type,quantity,referenceType,referenceId,createdAt\n");
        for(var m:service.movements(companyId,limit,actor.getUserId())) {
            csv.append(m.id()).append(',').append(m.locationId()).append(',').append(m.productId()).append(',')
                .append(csvCell(m.type())).append(',').append(m.quantity()).append(',').append(csvCell(m.referenceType()))
                .append(',').append(m.referenceId()==null?"":m.referenceId()).append(',').append(m.createdAt()).append('\n');
        }
        return csv.toString();
    }
    @GetMapping(value="/reports/stock.csv",produces="text/csv")
    public String stockCsv(@RequestParam long locationId,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception {
        StringBuilder csv=new StringBuilder("locationId,productId,quantity\n");
        for(var b:service.balances(locationId,actor.getUserId())) {
            csv.append(b.locationId()).append(',').append(b.productId()).append(',').append(b.quantity()).append('\n');
        }
        return csv.toString();
    }
    private static String csvCell(String value) {
        if(value==null)return "";
        if(value.matches("^[=+@\\-].*"))value="'"+value;
        return "\""+value.replace("\"","\"\"")+"\"";
    }
}

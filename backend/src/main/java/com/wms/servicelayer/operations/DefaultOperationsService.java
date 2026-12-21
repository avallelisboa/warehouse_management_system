package com.wms.servicelayer.operations;

import java.util.List;
import com.wms.business.operations.*;
import com.wms.business.transactions.IUnitOfWorkExecutor;
import com.wms.business.identity.AuthorizationBusiness;
import static com.wms.business.identity.AuthorizationBusiness.Permission.*;

public final class DefaultOperationsService implements IOperationsService {
    private final WarehouseBusiness warehouseBusiness;
    private final InventoryBusiness inventoryBusiness;
    private final TradingPartnerBusiness tradingPartnerBusiness;
    private final PurchaseBusiness purchaseBusiness;
    private final SalesBusiness salesBusiness;
    private final IUnitOfWorkExecutor executor;
    private final AuthorizationBusiness authorization;
    private final OperationAccessBusiness access;

    public DefaultOperationsService(WarehouseBusiness warehouseBusiness,InventoryBusiness inventoryBusiness,
                                    TradingPartnerBusiness tradingPartnerBusiness,PurchaseBusiness purchaseBusiness,
                                     SalesBusiness salesBusiness,IUnitOfWorkExecutor executor,
                                     AuthorizationBusiness authorization,OperationAccessBusiness access){
        this.warehouseBusiness=warehouseBusiness;this.inventoryBusiness=inventoryBusiness;this.tradingPartnerBusiness=tradingPartnerBusiness;this.purchaseBusiness=purchaseBusiness;this.salesBusiness=salesBusiness;this.executor=executor;
        this.authorization=authorization;this.access=access;
    }

    @Override public List<CompanyOption> accessibleCompanies(long actor)throws Exception {
        return executor.execute(u->authorization.companies(u,actor).stream().map(c->new CompanyOption(c.id(),c.name())).toList());
    }
    @Override public OperationResponses.WarehouseResponse createWarehouse(OperationCommands.WarehouseCreate c,Long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,c.companyId(),MANAGE);
            return mapWarehouse(warehouseBusiness.create(u,c.companyId(),c.code(),c.name(),c.address(),actor));});
    }
    @Override public OperationResponses.WarehouseResponse updateWarehouse(long id,OperationCommands.WarehouseUpdate c,Long actor)throws Exception {
        return executor.execute(u->{access.warehouse(u,actor,id,MANAGE);
            return mapWarehouse(warehouseBusiness.update(u,id,c.version(),c.code(),c.name(),c.address(),c.active()));});
    }
    @Override public OperationResponses.WarehouseResponse findWarehouse(long id,long actor)throws Exception {
        return executor.execute(u->mapWarehouse(access.warehouse(u,actor,id,READ)));
    }
    @Override public List<OperationResponses.WarehouseResponse> warehouses(long company,long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,company,READ);
            return warehouseBusiness.findByCompany(u,company).stream().map(this::mapWarehouse).toList();});
    }
    @Override public OperationResponses.LocationResponse createLocation(long warehouse,OperationCommands.LocationCreate c,Long actor)throws Exception {
        return executor.execute(u->{access.warehouse(u,actor,warehouse,MANAGE);
            return mapLocation(warehouseBusiness.createLocation(u,warehouse,c.code(),c.name(),actor));});
    }
    @Override public List<OperationResponses.LocationResponse> locations(long warehouse,long actor)throws Exception {
        return executor.execute(u->{access.warehouse(u,actor,warehouse,READ);
            return warehouseBusiness.locations(u,warehouse).stream().map(this::mapLocation).toList();});
    }

    @Override public OperationResponses.StockBalanceResponse receive(OperationCommands.Receive c,Long actor)throws Exception {
        return executor.execute(u->{access.location(u,actor,c.locationId(),OPERATE);access.quantity(u,c.productId(),c.quantity());
            return mapBalance(inventoryBusiness.receive(u,c.locationId(),c.productId(),c.quantity(),"MANUAL",null,c.note(),actor));});
    }
    @Override public OperationResponses.StockBalanceResponse dispatch(OperationCommands.Dispatch c,Long actor)throws Exception {
        return executor.execute(u->{access.location(u,actor,c.locationId(),OPERATE);access.quantity(u,c.productId(),c.quantity());
            return mapBalance(inventoryBusiness.dispatch(u,c.locationId(),c.productId(),c.quantity(),"MANUAL",null,c.note(),actor));});
    }
    @Override public OperationResponses.StockBalanceResponse adjust(OperationCommands.Adjust c,Long actor)throws Exception {
        return executor.execute(u->{access.location(u,actor,c.locationId(),OPERATE);access.quantity(u,c.productId(),c.quantityDelta());
            if(c.note()==null||c.note().isBlank())throw new IllegalArgumentException("Adjustment reason is required");
            return mapBalance(inventoryBusiness.adjust(u,c.locationId(),c.productId(),c.quantityDelta(),"ADJUSTMENT","MANUAL",null,c.note(),actor));});
    }
    @Override public OperationResponses.StockBalanceResponse transfer(OperationCommands.Transfer c,Long actor)throws Exception {
        return executor.execute(u->{long company=access.location(u,actor,c.fromLocationId(),OPERATE);
            access.sameCompany(company,access.location(u,actor,c.toLocationId(),OPERATE));access.quantity(u,c.productId(),c.quantity());
            inventoryBusiness.transfer(u,c.fromLocationId(),c.toLocationId(),c.productId(),c.quantity(),actor);
            return mapBalance(inventoryBusiness.balances(u,c.toLocationId()).stream().filter(b->b.productId()==c.productId()).findFirst().orElseThrow());});
    }
    @Override public List<OperationResponses.StockBalanceResponse> balances(long location,long actor)throws Exception {
        return executor.execute(u->{access.location(u,actor,location,READ);
            return inventoryBusiness.balances(u,location).stream().map(this::mapBalance).toList();});
    }
    @Override public List<OperationResponses.MovementResponse> movements(Long company,int limit,long actor)throws Exception {
        return executor.execute(u->{authorization.report(u,actor,company);
            return inventoryBusiness.movements(u,company,limit).stream().map(this::mapMovement).toList();});
    }

    @Override public OperationResponses.PartnerResponse createSupplier(OperationCommands.SupplierCreate c,long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,c.companyId(),MANAGE);
            return mapSupplier(tradingPartnerBusiness.createSupplier(u,c.companyId(),c.code(),c.name(),c.email(),c.phone()));});
    }
    @Override public OperationResponses.PartnerResponse createCustomer(OperationCommands.CustomerCreate c,long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,c.companyId(),MANAGE);
            return mapCustomer(tradingPartnerBusiness.createCustomer(u,c.companyId(),c.code(),c.name(),c.email(),c.phone()));});
    }
    @Override public List<OperationResponses.PartnerResponse> suppliers(long company,long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,company,READ);
            return tradingPartnerBusiness.suppliers(u,company).stream().map(this::mapSupplier).toList();});
    }
    @Override public List<OperationResponses.PartnerResponse> customers(long company,long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,company,READ);
            return tradingPartnerBusiness.customers(u,company).stream().map(this::mapCustomer).toList();});
    }

    @Override public OperationResponses.PurchaseResponse createPurchase(OperationCommands.PurchaseCreate c,long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,c.companyId(),OPERATE);access.supplier(u,c.companyId(),c.supplierId());
            if(c.lines()==null)throw new IllegalArgumentException("Order lines are required");
            c.lines().forEach(l->access.quantity(u,l.productId(),l.orderedQuantity()));
            List<PurchaseOrderLine> lines=c.lines().stream().map(l->new PurchaseOrderLine(null,l.productId(),l.orderedQuantity(),java.math.BigDecimal.ZERO)).toList();
            return mapPurchase(purchaseBusiness.create(u,c.companyId(),c.supplierId(),c.orderNumber(),lines));});
    }
    @Override public OperationResponses.PurchaseResponse findPurchase(long id,long actor)throws Exception {
        return executor.execute(u->{var order=purchaseBusiness.find(u,id);authorization.company(u,actor,order.companyId(),READ);return mapPurchase(order);});
    }
    @Override public List<OperationResponses.PurchaseResponse> purchases(long company,long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,company,READ);
            return purchaseBusiness.findByCompany(u,company).stream().map(this::mapPurchase).toList();});
    }
    @Override public OperationResponses.PurchaseResponse updatePurchaseStatus(long id,OperationCommands.PurchaseStatus c,long actor)throws Exception {
        return executor.execute(u->{var order=purchaseBusiness.find(u,id);authorization.company(u,actor,order.companyId(),OPERATE);
            return mapPurchase(purchaseBusiness.updateStatus(u,id,c.version(),c.status()));});
    }
    @Override public OperationResponses.PurchaseResponse receivePurchase(long id,OperationCommands.PurchaseReceive c,Long actor)throws Exception {
        return executor.execute(u->{var order=purchaseBusiness.find(u,id);authorization.company(u,actor,order.companyId(),OPERATE);
            access.sameCompany(order.companyId(),access.location(u,actor,c.locationId(),OPERATE));
            if(c.lines()==null)throw new IllegalArgumentException("Receipt lines are required");
            c.lines().forEach(l->{var line=order.lines().stream().filter(x->x.id()==l.lineId()).findFirst()
                .orElseThrow(()->new IllegalArgumentException("Line does not belong to order"));access.quantity(u,line.productId(),l.quantity());});
            var lines=c.lines().stream().map(l->new PurchaseReceiveLine(l.lineId(),l.quantity())).toList();
            return mapPurchase(purchaseBusiness.receive(u,id,c.version(),c.locationId(),lines,actor));});
    }

    @Override public OperationResponses.SalesResponse createSales(OperationCommands.SalesCreate c,long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,c.companyId(),OPERATE);access.customer(u,c.companyId(),c.customerId());
            if(c.lines()==null)throw new IllegalArgumentException("Order lines are required");
            c.lines().forEach(l->access.quantity(u,l.productId(),l.quantity()));
            List<SalesOrderLine> lines=c.lines().stream().map(l->new SalesOrderLine(null,l.productId(),l.quantity(),java.math.BigDecimal.ZERO)).toList();
            return mapSales(salesBusiness.create(u,c.companyId(),c.customerId(),c.orderNumber(),lines));});
    }
    @Override public OperationResponses.SalesResponse findSales(long id,long actor)throws Exception {
        return executor.execute(u->{var order=salesBusiness.find(u,id);authorization.company(u,actor,order.companyId(),READ);return mapSales(order);});
    }
    @Override public List<OperationResponses.SalesResponse> sales(long company,long actor)throws Exception {
        return executor.execute(u->{authorization.company(u,actor,company,READ);
            return salesBusiness.findByCompany(u,company).stream().map(this::mapSales).toList();});
    }
    @Override public OperationResponses.SalesResponse updateSalesStatus(long id,OperationCommands.SalesStatus c,long actor)throws Exception {
        return executor.execute(u->{var order=salesBusiness.find(u,id);authorization.company(u,actor,order.companyId(),OPERATE);
            return mapSales(salesBusiness.updateStatus(u,id,c.version(),c.status()));});
    }
    @Override public OperationResponses.SalesResponse dispatchSales(long id,OperationCommands.SalesDispatch c,Long actor)throws Exception {
        return executor.execute(u->{var order=salesBusiness.find(u,id);authorization.company(u,actor,order.companyId(),OPERATE);
            access.sameCompany(order.companyId(),access.location(u,actor,c.locationId(),OPERATE));
            if(c.lines()==null)throw new IllegalArgumentException("Dispatch lines are required");
            c.lines().forEach(l->{var line=order.lines().stream().filter(x->x.id()==l.lineId()).findFirst()
                .orElseThrow(()->new IllegalArgumentException("Line does not belong to order"));access.quantity(u,line.productId(),l.quantity());});
            var lines=c.lines().stream().map(l->new SalesDispatchLine(l.lineId(),l.quantity())).toList();
            return mapSales(salesBusiness.dispatch(u,id,c.version(),c.locationId(),lines,actor));});
    }
    @Override public OperationResponses.DashboardResponse dashboard(Long company,long actor)throws Exception {
        return executor.execute(u->{
            authorization.report(u,actor,company);
            var summary=inventoryBusiness.dashboard(u,company);
            return new OperationResponses.DashboardResponse(summary.companyCount(),summary.warehouseCount(),
                summary.productCount(),summary.supplierCount(),summary.customerCount(),summary.purchaseCount(),
                summary.salesCount(),summary.stockQuantity(),
                summary.lowStock().stream().map(item->new OperationResponses.LowStockResponse(item.productId(),
                    item.sku(),item.productName(),item.quantity(),item.threshold())).toList(),
                summary.recentMovements().stream().map(item->new OperationResponses.RecentMovementResponse(
                    item.id(),item.productId(),item.type(),item.quantity(),item.createdAt())).toList());
        });
    }

    private OperationResponses.WarehouseResponse mapWarehouse(Warehouse x){return new OperationResponses.WarehouseResponse(x.id(),x.companyId(),x.code(),x.name(),x.address(),x.active(),x.version());}
    private OperationResponses.LocationResponse mapLocation(WarehouseLocation x){return new OperationResponses.LocationResponse(x.id(),x.warehouseId(),x.code(),x.name(),x.active(),x.version());}
    private OperationResponses.StockBalanceResponse mapBalance(StockBalance x){return new OperationResponses.StockBalanceResponse(x.id(),x.locationId(),x.productId(),x.quantity(),x.version());}
    private OperationResponses.MovementResponse mapMovement(StockMovement x){return new OperationResponses.MovementResponse(x.id(),x.locationId(),x.productId(),x.type(),x.quantity(),x.referenceType(),x.referenceId(),x.note(),x.createdAt(),x.createdBy());}
    private OperationResponses.PartnerResponse mapSupplier(Supplier x){return new OperationResponses.PartnerResponse(x.id(),x.companyId(),x.code(),x.name(),x.email(),x.phone(),x.active(),x.version());}
    private OperationResponses.PartnerResponse mapCustomer(Customer x){return new OperationResponses.PartnerResponse(x.id(),x.companyId(),x.code(),x.name(),x.email(),x.phone(),x.active(),x.version());}
    private OperationResponses.PurchaseResponse mapPurchase(PurchaseOrder x){return new OperationResponses.PurchaseResponse(x.id(),x.companyId(),x.supplierId(),x.orderNumber(),x.status(),x.version(),x.createdAt(),x.updatedAt(),x.lines().stream().map(l->new OperationResponses.PurchaseLineResponse(l.id(),l.productId(),l.orderedQuantity(),l.receivedQuantity())).toList());}
    private OperationResponses.SalesResponse mapSales(SalesOrder x){return new OperationResponses.SalesResponse(x.id(),x.companyId(),x.customerId(),x.orderNumber(),x.status(),x.version(),x.createdAt(),x.updatedAt(),x.lines().stream().map(l->new OperationResponses.SalesLineResponse(l.id(),l.productId(),l.quantity(),l.dispatchedQuantity())).toList());}
}

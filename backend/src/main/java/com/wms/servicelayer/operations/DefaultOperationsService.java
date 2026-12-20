package com.wms.servicelayer.operations;

import java.util.List;
import com.wms.business.operations.*;
import com.wms.business.transactions.IUnitOfWorkExecutor;

public final class DefaultOperationsService implements IOperationsService {
    private final WarehouseBusiness warehouseBusiness;
    private final InventoryBusiness inventoryBusiness;
    private final TradingPartnerBusiness tradingPartnerBusiness;
    private final PurchaseBusiness purchaseBusiness;
    private final SalesBusiness salesBusiness;
    private final IUnitOfWorkExecutor executor;

    public DefaultOperationsService(WarehouseBusiness warehouseBusiness,InventoryBusiness inventoryBusiness,
                                    TradingPartnerBusiness tradingPartnerBusiness,PurchaseBusiness purchaseBusiness,
                                    SalesBusiness salesBusiness,IUnitOfWorkExecutor executor){
        this.warehouseBusiness=warehouseBusiness;this.inventoryBusiness=inventoryBusiness;this.tradingPartnerBusiness=tradingPartnerBusiness;this.purchaseBusiness=purchaseBusiness;this.salesBusiness=salesBusiness;this.executor=executor;
    }

    @Override public OperationResponses.WarehouseResponse createWarehouse(OperationCommands.WarehouseCreate c,Long actorId)throws Exception{return executor.execute(u->mapWarehouse(warehouseBusiness.create(u,c.companyId(),c.code(),c.name(),c.address(),actorId)));}
    @Override public OperationResponses.WarehouseResponse updateWarehouse(long id,OperationCommands.WarehouseUpdate c,Long actorId)throws Exception{return executor.execute(u->mapWarehouse(warehouseBusiness.update(u,id,c.version(),c.code(),c.name(),c.address(),c.active())));}
    @Override public OperationResponses.WarehouseResponse findWarehouse(long id)throws Exception{return executor.execute(u->mapWarehouse(warehouseBusiness.find(u,id)));}
    @Override public List<OperationResponses.WarehouseResponse> warehouses(long companyId)throws Exception{return executor.execute(u->warehouseBusiness.findByCompany(u,companyId).stream().map(this::mapWarehouse).toList());}
    @Override public OperationResponses.LocationResponse createLocation(long warehouseId,OperationCommands.LocationCreate c,Long actorId)throws Exception{return executor.execute(u->mapLocation(warehouseBusiness.createLocation(u,warehouseId,c.code(),c.name(),actorId)));}
    @Override public List<OperationResponses.LocationResponse> locations(long warehouseId)throws Exception{return executor.execute(u->warehouseBusiness.locations(u,warehouseId).stream().map(this::mapLocation).toList());}

    @Override public OperationResponses.StockBalanceResponse receive(OperationCommands.Receive c,Long actorId)throws Exception{return executor.execute(u->mapBalance(inventoryBusiness.receive(u,c.locationId(),c.productId(),c.quantity(),c.referenceType(),c.referenceId(),c.note(),actorId)));}
    @Override public OperationResponses.StockBalanceResponse dispatch(OperationCommands.Dispatch c,Long actorId)throws Exception{return executor.execute(u->mapBalance(inventoryBusiness.dispatch(u,c.locationId(),c.productId(),c.quantity(),c.referenceType(),c.referenceId(),c.note(),actorId)));}
    @Override public OperationResponses.StockBalanceResponse adjust(OperationCommands.Adjust c,Long actorId)throws Exception{return executor.execute(u->mapBalance(inventoryBusiness.adjust(u,c.locationId(),c.productId(),c.quantityDelta(),"ADJUSTMENT","MANUAL",null,c.note(),actorId)));}
    @Override public OperationResponses.StockBalanceResponse transfer(OperationCommands.Transfer c,Long actorId)throws Exception{return executor.execute(u->{inventoryBusiness.transfer(u,c.fromLocationId(),c.toLocationId(),c.productId(),c.quantity(),actorId);return mapBalance(inventoryBusiness.balances(u,c.toLocationId()).stream().filter(b->b.productId()==c.productId()).findFirst().orElseThrow());});}
    @Override public List<OperationResponses.StockBalanceResponse> balances(long locationId)throws Exception{return executor.execute(u->inventoryBusiness.balances(u,locationId).stream().map(this::mapBalance).toList());}
    @Override public List<OperationResponses.MovementResponse> movements(int limit)throws Exception{return executor.execute(u->inventoryBusiness.movements(u,limit).stream().map(this::mapMovement).toList());}

    @Override public OperationResponses.PartnerResponse createSupplier(OperationCommands.SupplierCreate c)throws Exception{return executor.execute(u->{Supplier s=tradingPartnerBusiness.createSupplier(u,c.companyId(),c.code(),c.name(),c.email(),c.phone());return mapSupplier(s);});}
    @Override public OperationResponses.PartnerResponse createCustomer(OperationCommands.CustomerCreate c)throws Exception{return executor.execute(u->{Customer cst=tradingPartnerBusiness.createCustomer(u,c.companyId(),c.code(),c.name(),c.email(),c.phone());return mapCustomer(cst);});}
    @Override public List<OperationResponses.PartnerResponse> suppliers(long companyId)throws Exception{return executor.execute(u->tradingPartnerBusiness.suppliers(u,companyId).stream().map(this::mapSupplier).toList());}
    @Override public List<OperationResponses.PartnerResponse> customers(long companyId)throws Exception{return executor.execute(u->tradingPartnerBusiness.customers(u,companyId).stream().map(this::mapCustomer).toList());}

    @Override public OperationResponses.PurchaseResponse createPurchase(OperationCommands.PurchaseCreate c)throws Exception{return executor.execute(u->{List<PurchaseOrderLine> lines=c.lines().stream().map(l->new PurchaseOrderLine(null,l.productId(),l.orderedQuantity(),java.math.BigDecimal.ZERO)).toList();return mapPurchase(purchaseBusiness.create(u,c.companyId(),c.supplierId(),c.orderNumber(),lines));});}
    @Override public OperationResponses.PurchaseResponse findPurchase(long id)throws Exception{return executor.execute(u->mapPurchase(purchaseBusiness.find(u,id)));}
    @Override public List<OperationResponses.PurchaseResponse> purchases(long companyId)throws Exception{return executor.execute(u->purchaseBusiness.findByCompany(u,companyId).stream().map(this::mapPurchase).toList());}
    @Override public OperationResponses.PurchaseResponse updatePurchaseStatus(long id,OperationCommands.PurchaseStatus c)throws Exception{return executor.execute(u->mapPurchase(purchaseBusiness.updateStatus(u,id,c.version(),c.status())));}
    @Override public OperationResponses.PurchaseResponse receivePurchase(long id,OperationCommands.PurchaseReceive c,Long actorId)throws Exception{return executor.execute(u->{PurchaseOrder order=purchaseBusiness.find(u,id);var lines=c.lines().stream().map(line->new com.wms.business.operations.PurchaseReceiveLine(line.lineId(),line.quantity())).toList();return mapPurchase(purchaseBusiness.receive(u,id,order.version(),c.locationId(),lines,actorId));});}

    @Override public OperationResponses.SalesResponse createSales(OperationCommands.SalesCreate c)throws Exception{return executor.execute(u->{List<SalesOrderLine> lines=c.lines().stream().map(l->new SalesOrderLine(null,l.productId(),l.quantity(),java.math.BigDecimal.ZERO)).toList();return mapSales(salesBusiness.create(u,c.companyId(),c.customerId(),c.orderNumber(),lines));});}
    @Override public OperationResponses.SalesResponse findSales(long id)throws Exception{return executor.execute(u->mapSales(salesBusiness.find(u,id)));}
    @Override public List<OperationResponses.SalesResponse> sales(long companyId)throws Exception{return executor.execute(u->salesBusiness.findByCompany(u,companyId).stream().map(this::mapSales).toList());}
    @Override public OperationResponses.SalesResponse updateSalesStatus(long id,OperationCommands.SalesStatus c)throws Exception{return executor.execute(u->mapSales(salesBusiness.updateStatus(u,id,c.version(),c.status())));}
    @Override public OperationResponses.SalesResponse dispatchSales(long id,OperationCommands.SalesDispatch c,Long actorId)throws Exception{return executor.execute(u->{SalesOrder order=salesBusiness.find(u,id);var lines=c.lines().stream().map(line->new com.wms.business.operations.SalesDispatchLine(line.lineId(),line.quantity())).toList();return mapSales(salesBusiness.dispatch(u,id,order.version(),c.locationId(),lines,actorId));});}
    @Override public com.wms.business.reporting.DashboardSummary dashboard()throws Exception{return executor.execute(u->inventoryBusiness.dashboard(u));}

    private OperationResponses.WarehouseResponse mapWarehouse(Warehouse x){return new OperationResponses.WarehouseResponse(x.id(),x.companyId(),x.code(),x.name(),x.address(),x.active(),x.version());}
    private OperationResponses.LocationResponse mapLocation(WarehouseLocation x){return new OperationResponses.LocationResponse(x.id(),x.warehouseId(),x.code(),x.name(),x.active(),x.version());}
    private OperationResponses.StockBalanceResponse mapBalance(StockBalance x){return new OperationResponses.StockBalanceResponse(x.id(),x.locationId(),x.productId(),x.quantity(),x.version());}
    private OperationResponses.MovementResponse mapMovement(StockMovement x){return new OperationResponses.MovementResponse(x.id(),x.locationId(),x.productId(),x.type(),x.quantity(),x.referenceType(),x.referenceId(),x.note(),x.createdAt(),x.createdBy());}
    private OperationResponses.PartnerResponse mapSupplier(Supplier x){return new OperationResponses.PartnerResponse(x.id(),x.companyId(),x.code(),x.name(),x.email(),x.phone(),x.active(),x.version());}
    private OperationResponses.PartnerResponse mapCustomer(Customer x){return new OperationResponses.PartnerResponse(x.id(),x.companyId(),x.code(),x.name(),x.email(),x.phone(),x.active(),x.version());}
    private OperationResponses.PurchaseResponse mapPurchase(PurchaseOrder x){return new OperationResponses.PurchaseResponse(x.id(),x.companyId(),x.supplierId(),x.orderNumber(),x.status(),x.version(),x.createdAt(),x.updatedAt(),x.lines().stream().map(l->new OperationResponses.PurchaseLineResponse(l.id(),l.productId(),l.orderedQuantity(),l.receivedQuantity())).toList());}
    private OperationResponses.SalesResponse mapSales(SalesOrder x){return new OperationResponses.SalesResponse(x.id(),x.companyId(),x.customerId(),x.orderNumber(),x.status(),x.version(),x.createdAt(),x.updatedAt(),x.lines().stream().map(l->new OperationResponses.SalesLineResponse(l.id(),l.productId(),l.quantity(),l.dispatchedQuantity())).toList());}
}

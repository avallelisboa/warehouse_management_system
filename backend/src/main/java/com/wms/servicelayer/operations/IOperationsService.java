package com.wms.servicelayer.operations;

import java.util.List;
import com.wms.business.reporting.DashboardSummary;

public interface IOperationsService {
    record CompanyOption(long id,String name) {}
    List<CompanyOption> accessibleCompanies(long actor)throws Exception;
    OperationResponses.WarehouseResponse createWarehouse(OperationCommands.WarehouseCreate command,Long actor)throws Exception;
    OperationResponses.WarehouseResponse updateWarehouse(long id,OperationCommands.WarehouseUpdate command,Long actor)throws Exception;
    OperationResponses.WarehouseResponse findWarehouse(long id,long actor)throws Exception;
    List<OperationResponses.WarehouseResponse> warehouses(long companyId,long actor)throws Exception;
    OperationResponses.LocationResponse createLocation(long warehouseId,OperationCommands.LocationCreate command,Long actor)throws Exception;
    List<OperationResponses.LocationResponse> locations(long warehouseId,long actor)throws Exception;
    OperationResponses.StockBalanceResponse receive(OperationCommands.Receive command,Long actor)throws Exception;
    OperationResponses.StockBalanceResponse dispatch(OperationCommands.Dispatch command,Long actor)throws Exception;
    OperationResponses.StockBalanceResponse adjust(OperationCommands.Adjust command,Long actor)throws Exception;
    OperationResponses.StockBalanceResponse transfer(OperationCommands.Transfer command,Long actor)throws Exception;
    List<OperationResponses.StockBalanceResponse> balances(long locationId,long actor)throws Exception;
    List<OperationResponses.MovementResponse> movements(Long companyId,int limit,long actor)throws Exception;
    OperationResponses.PartnerResponse createSupplier(OperationCommands.SupplierCreate command,long actor)throws Exception;
    OperationResponses.PartnerResponse createCustomer(OperationCommands.CustomerCreate command,long actor)throws Exception;
    List<OperationResponses.PartnerResponse> suppliers(long companyId,long actor)throws Exception;
    List<OperationResponses.PartnerResponse> customers(long companyId,long actor)throws Exception;
    OperationResponses.PurchaseResponse createPurchase(OperationCommands.PurchaseCreate command,long actor)throws Exception;
    OperationResponses.PurchaseResponse findPurchase(long id,long actor)throws Exception;
    List<OperationResponses.PurchaseResponse> purchases(long companyId,long actor)throws Exception;
    OperationResponses.PurchaseResponse updatePurchaseStatus(long id,OperationCommands.PurchaseStatus command,long actor)throws Exception;
    OperationResponses.PurchaseResponse receivePurchase(long id,OperationCommands.PurchaseReceive command,Long actor)throws Exception;
    OperationResponses.SalesResponse createSales(OperationCommands.SalesCreate command,long actor)throws Exception;
    OperationResponses.SalesResponse findSales(long id,long actor)throws Exception;
    List<OperationResponses.SalesResponse> sales(long companyId,long actor)throws Exception;
    OperationResponses.SalesResponse updateSalesStatus(long id,OperationCommands.SalesStatus command,long actor)throws Exception;
    OperationResponses.SalesResponse dispatchSales(long id,OperationCommands.SalesDispatch command,Long actor)throws Exception;
    DashboardSummary dashboard(Long companyId,long actor)throws Exception;
}

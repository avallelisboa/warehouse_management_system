package com.wms.servicelayer.operations;

import java.util.List;
import com.wms.business.reporting.DashboardSummary;

public interface IOperationsService {
    OperationResponses.WarehouseResponse createWarehouse(OperationCommands.WarehouseCreate command,Long actorId)throws Exception;
    OperationResponses.WarehouseResponse updateWarehouse(long id,OperationCommands.WarehouseUpdate command,Long actorId)throws Exception;
    OperationResponses.WarehouseResponse findWarehouse(long id)throws Exception;
    List<OperationResponses.WarehouseResponse> warehouses(long companyId)throws Exception;
    OperationResponses.LocationResponse createLocation(long warehouseId,OperationCommands.LocationCreate command,Long actorId)throws Exception;
    List<OperationResponses.LocationResponse> locations(long warehouseId)throws Exception;
    OperationResponses.StockBalanceResponse receive(OperationCommands.Receive command,Long actorId)throws Exception;
    OperationResponses.StockBalanceResponse dispatch(OperationCommands.Dispatch command,Long actorId)throws Exception;
    OperationResponses.StockBalanceResponse adjust(OperationCommands.Adjust command,Long actorId)throws Exception;
    OperationResponses.StockBalanceResponse transfer(OperationCommands.Transfer command,Long actorId)throws Exception;
    List<OperationResponses.StockBalanceResponse> balances(long locationId)throws Exception;
    List<OperationResponses.MovementResponse> movements(int limit)throws Exception;
    OperationResponses.PartnerResponse createSupplier(OperationCommands.SupplierCreate command)throws Exception;
    OperationResponses.PartnerResponse createCustomer(OperationCommands.CustomerCreate command)throws Exception;
    List<OperationResponses.PartnerResponse> suppliers(long companyId)throws Exception;
    List<OperationResponses.PartnerResponse> customers(long companyId)throws Exception;
    OperationResponses.PurchaseResponse createPurchase(OperationCommands.PurchaseCreate command)throws Exception;
    OperationResponses.PurchaseResponse findPurchase(long id)throws Exception;
    List<OperationResponses.PurchaseResponse> purchases(long companyId)throws Exception;
    OperationResponses.PurchaseResponse updatePurchaseStatus(long id,OperationCommands.PurchaseStatus command)throws Exception;
    OperationResponses.PurchaseResponse receivePurchase(long id,OperationCommands.PurchaseReceive command,Long actorId)throws Exception;
    OperationResponses.SalesResponse createSales(OperationCommands.SalesCreate command)throws Exception;
    OperationResponses.SalesResponse findSales(long id)throws Exception;
    List<OperationResponses.SalesResponse> sales(long companyId)throws Exception;
    OperationResponses.SalesResponse updateSalesStatus(long id,OperationCommands.SalesStatus command)throws Exception;
    OperationResponses.SalesResponse dispatchSales(long id,OperationCommands.SalesDispatch command,Long actorId)throws Exception;
    DashboardSummary dashboard()throws Exception;
}

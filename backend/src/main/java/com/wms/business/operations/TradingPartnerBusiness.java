package com.wms.business.operations;

import java.util.List;
import com.wms.business.repositories.ITradingPartnerRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class TradingPartnerBusiness {
    private final ITradingPartnerRepository repository;
    public TradingPartnerBusiness(ITradingPartnerRepository repository){this.repository=repository;}
    public Supplier createSupplier(IUnitOfWork u,long companyId,String code,String name,String email,String phone){
        return repository.saveSupplier(u,new Supplier(null,companyId,OperationValues.required(code,"Code",32).toUpperCase(),
            OperationValues.required(name,"Name",255),email,phone,true,0));
    }
    public Customer createCustomer(IUnitOfWork u,long companyId,String code,String name,String email,String phone){
        return repository.saveCustomer(u,new Customer(null,companyId,OperationValues.required(code,"Code",32).toUpperCase(),
            OperationValues.required(name,"Name",255),email,phone,true,0));
    }
    public List<Supplier> suppliers(IUnitOfWork u,long companyId){return repository.suppliers(u,companyId);}
    public List<Customer> customers(IUnitOfWork u,long companyId){return repository.customers(u,companyId);}
}

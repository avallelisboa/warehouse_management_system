package com.wms.business.operations;

import java.util.List;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.IWarehouseRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class WarehouseBusiness {
    private final IWarehouseRepository repository;
    public WarehouseBusiness(IWarehouseRepository repository){this.repository=repository;}
    public Warehouse create(IUnitOfWork u,long companyId,String code,String name,String address,Long actorId){if(code==null||code.isBlank())throw new IllegalArgumentException("Warehouse code is required");if(name==null||name.isBlank())throw new IllegalArgumentException("Warehouse name is required");return repository.save(u,new Warehouse(null,companyId,code.trim().toUpperCase(),name.trim(),address,true,0));}
    public Warehouse update(IUnitOfWork u,long id,long version,String code,String name,String address,boolean active){Warehouse x=repository.findById(u,id).orElseThrow(()->new NotFoundException("Warehouse not found"));return repository.save(u,new Warehouse(id,x.companyId(),OperationValues.required(code,"Code",32).toUpperCase(),OperationValues.required(name,"Name",255),address,active,version));}
    public Warehouse find(IUnitOfWork u,long id){return repository.findById(u,id).orElseThrow(()->new NotFoundException("Warehouse not found"));}
    public List<Warehouse> findByCompany(IUnitOfWork u,long companyId){return repository.findByCompany(u,companyId);}
    public WarehouseLocation createLocation(IUnitOfWork u,long warehouseId,String code,String name,Long actorId){return repository.saveLocation(u,new WarehouseLocation(null,warehouseId,OperationValues.required(code,"Code",32).toUpperCase(),OperationValues.required(name,"Name",255),true,0));}
    public List<WarehouseLocation> locations(IUnitOfWork u,long warehouseId){return repository.locations(u,warehouseId);}
}

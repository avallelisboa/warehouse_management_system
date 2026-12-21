package com.wms.business.repositories;

import java.util.List;
import java.util.Optional;
import com.wms.business.operations.Warehouse;
import com.wms.business.operations.WarehouseLocation;
import com.wms.business.transactions.IUnitOfWork;

public interface IWarehouseRepository {
    Optional<Warehouse> findById(IUnitOfWork unitOfWork,long id);
    Optional<WarehouseLocation> findLocation(IUnitOfWork unitOfWork,long id);
    List<Warehouse> findByCompany(IUnitOfWork unitOfWork,long companyId);
    Warehouse save(IUnitOfWork unitOfWork,Warehouse warehouse);
    List<WarehouseLocation> locations(IUnitOfWork unitOfWork,long warehouseId);
    WarehouseLocation saveLocation(IUnitOfWork unitOfWork,WarehouseLocation location);
}

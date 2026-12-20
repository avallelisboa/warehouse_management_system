package com.wms.business.repositories;

import java.util.List;
import java.util.Optional;
import com.wms.business.operations.Supplier;
import com.wms.business.operations.Customer;
import com.wms.business.transactions.IUnitOfWork;

public interface ITradingPartnerRepository {
    Supplier saveSupplier(IUnitOfWork unitOfWork,Supplier supplier);
    Customer saveCustomer(IUnitOfWork unitOfWork,Customer customer);
    Optional<Supplier> findSupplier(IUnitOfWork unitOfWork,long id);
    Optional<Customer> findCustomer(IUnitOfWork unitOfWork,long id);
    List<Supplier> suppliers(IUnitOfWork unitOfWork,long companyId);
    List<Customer> customers(IUnitOfWork unitOfWork,long companyId);
}

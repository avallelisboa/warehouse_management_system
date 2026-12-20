package com.wms.business.transactions;

@FunctionalInterface
public interface UnitOfWorkOperation<T> {
    T execute(IUnitOfWork unitOfWork) throws Exception;
}

package com.wms.business.transactions;

public interface IUnitOfWorkExecutor {
    <T> T execute(UnitOfWorkOperation<T> operation) throws Exception;
}

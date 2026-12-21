package com.wms.business.operations;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import com.wms.business.errors.ConflictException;
import com.wms.business.repositories.IInventoryRepository;
import com.wms.business.repositories.ISalesRepository;
import com.wms.business.transactions.IUnitOfWork;

class SalesBusinessTest {
    @Test
    void rejectsDuplicateSalesDispatch() {
        ISalesRepository salesRepository=mock(ISalesRepository.class);
        IInventoryRepository inventoryRepository=mock(IInventoryRepository.class);
        IUnitOfWork unitOfWork=mock(IUnitOfWork.class);
        SalesOrder order=new SalesOrder(1L,1L,1L,"SO-1","DISPATCHED",0,null,null,List.of());
        when(salesRepository.findSalesById(unitOfWork,1L)).thenReturn(Optional.of(order));
        SalesBusiness business=new SalesBusiness(salesRepository,new InventoryBusiness(inventoryRepository));
        assertThrows(ConflictException.class,()->business.dispatch(unitOfWork,1L,0,1,List.of(),1L));
    }
}

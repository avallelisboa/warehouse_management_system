package com.wms.business.operations;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import com.wms.business.repositories.IInventoryRepository;
import com.wms.business.transactions.IUnitOfWork;

class InventoryBusinessTest {
    @Test
    void receptionAndDispatchRejectMissingOrNonPositiveQuantitiesBeforeStorage() {
        IInventoryRepository repository = mock(IInventoryRepository.class);
        IUnitOfWork unitOfWork = mock(IUnitOfWork.class);
        InventoryBusiness business = new InventoryBusiness(repository);

        for (BigDecimal quantity : new BigDecimal[] {null, BigDecimal.ZERO, BigDecimal.ONE.negate()}) {
            assertThrows(IllegalArgumentException.class,
                () -> business.receive(unitOfWork, 1, 1, quantity, "MANUAL", null, "", 1L));
            assertThrows(IllegalArgumentException.class,
                () -> business.dispatch(unitOfWork, 1, 1, quantity, "MANUAL", null, "", 1L));
        }
        verifyNoInteractions(repository);
    }

    @Test
    void signedAdjustmentRemainsSupported() {
        IInventoryRepository repository = mock(IInventoryRepository.class);
        IUnitOfWork unitOfWork = mock(IUnitOfWork.class);
        InventoryBusiness business = new InventoryBusiness(repository);

        org.mockito.Mockito.when(repository.findOrCreateBalance(unitOfWork, 1, 2))
            .thenReturn(new StockBalance(1L, 1, 2, BigDecimal.TEN, 0));
        business.adjust(unitOfWork, 1, 2, BigDecimal.ONE.negate(),
            "ADJUSTMENT", "MANUAL", null, "Count correction", 1L);

        verify(repository).adjust(unitOfWork, 1, 2, BigDecimal.ONE.negate(),
            "ADJUSTMENT", "MANUAL", null, "Count correction", 1L);
    }

    @Test
    void dispatchIsRejectedForZeroQuantity() {
        IInventoryRepository repository=mock(IInventoryRepository.class);
        IUnitOfWork unitOfWork=mock(IUnitOfWork.class);
        InventoryBusiness business=new InventoryBusiness(repository);
        assertThrows(IllegalArgumentException.class,()->business.dispatch(unitOfWork,1,1,BigDecimal.ZERO,"SALES",1L,"test",1L));
    }

    @Test
    void transferRequestsStockInAndOut() {
        IInventoryRepository repository=mock(IInventoryRepository.class);
        IUnitOfWork unitOfWork=mock(IUnitOfWork.class);
        InventoryBusiness business=new InventoryBusiness(repository);
        org.mockito.Mockito.when(repository.findOrCreateBalance(unitOfWork,1,10))
            .thenReturn(new StockBalance(1L,1,10,BigDecimal.TEN,0));
        org.mockito.Mockito.when(repository.findOrCreateBalance(unitOfWork,2,10))
            .thenReturn(new StockBalance(2L,2,10,BigDecimal.ZERO,0));
        business.transfer(unitOfWork,1,2,10,BigDecimal.valueOf(5),1L);
        verify(repository).adjust(unitOfWork,1,10,BigDecimal.valueOf(-5),"TRANSFER_OUT","TRANSFER",null,"Warehouse transfer",1L);
        verify(repository).adjust(unitOfWork,2,10,BigDecimal.valueOf(5),"TRANSFER_IN","TRANSFER",null,"Warehouse transfer",1L);
    }
}

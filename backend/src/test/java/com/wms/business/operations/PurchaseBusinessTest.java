package com.wms.business.operations;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import com.wms.business.errors.ConflictException;
import com.wms.business.repositories.IInventoryRepository;
import com.wms.business.repositories.IPurchaseRepository;
import com.wms.business.transactions.IUnitOfWork;

class PurchaseBusinessTest {
    @Test
    void rejectsAlreadyReceivedPurchase() {
        IPurchaseRepository purchaseRepository=mock(IPurchaseRepository.class);
        IInventoryRepository inventoryRepository=mock(IInventoryRepository.class);
        IUnitOfWork unitOfWork=mock(IUnitOfWork.class);
        PurchaseOrder order=new PurchaseOrder(1L,1L,1L,"PO-1","RECEIVED",0,null,null,List.of());
        when(purchaseRepository.findPurchaseById(unitOfWork,1L)).thenReturn(Optional.of(order));
        PurchaseBusiness business=new PurchaseBusiness(purchaseRepository,new InventoryBusiness(inventoryRepository));
        assertThrows(ConflictException.class,()->business.receive(unitOfWork,1L,0,1,List.of(new PurchaseReceiveLine(1L,BigDecimal.ONE)),1L));
    }
}

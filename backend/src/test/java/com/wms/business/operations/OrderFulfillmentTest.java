package com.wms.business.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.wms.business.errors.ConcurrencyException;
import com.wms.business.errors.ConflictException;
import com.wms.business.repositories.IInventoryRepository;
import com.wms.business.repositories.IPurchaseRepository;
import com.wms.business.repositories.ISalesRepository;
import com.wms.business.transactions.IUnitOfWork;

class OrderFulfillmentTest {
    private final IUnitOfWork unit = mock(IUnitOfWork.class);
    private final IPurchaseRepository purchases = mock(IPurchaseRepository.class);
    private final ISalesRepository sales = mock(ISalesRepository.class);
    private final IInventoryRepository inventory = mock(IInventoryRepository.class);
    private final PurchaseBusiness purchaseBusiness = new PurchaseBusiness(purchases, new InventoryBusiness(inventory));
    private final SalesBusiness salesBusiness = new SalesBusiness(sales, new InventoryBusiness(inventory));
    private final BigDecimal ordered = BigDecimal.TEN;

    @BeforeEach
    void arrangeOrders() {
        when(inventory.findOrCreateBalance(unit,1,20))
            .thenReturn(new StockBalance(1L,1,20,BigDecimal.TEN,0));
        when(purchases.findPurchaseById(unit, 1)).thenReturn(Optional.of(purchase("CONFIRMED")));
        when(sales.findSalesById(unit, 1)).thenReturn(Optional.of(sale("CONFIRMED")));
        when(purchases.save(eq(unit), any(PurchaseOrder.class), any()))
            .thenAnswer(call -> call.getArgument(1));
        when(sales.save(eq(unit), any(SalesOrder.class), any()))
            .thenAnswer(call -> call.getArgument(1));
    }

    @Test
    void rejectsLinesFromAnotherOrderBeforeAnyMutation() {
        assertThrows(IllegalArgumentException.class, () -> receive(99, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> dispatch(99, BigDecimal.ONE));
        verify(purchases, never()).receiveLine(any(), eq(99L), any());
        verify(sales, never()).dispatchLine(any(), eq(99L), any());
        verifyNoInteractions(inventory);
    }

    @Test
    void validatesTheWholeRequestBeforeChangingTheFirstLine() {
        assertThrows(IllegalArgumentException.class, () -> purchaseBusiness.receive(unit, 1, 3, 1,
            List.of(new PurchaseReceiveLine(10, BigDecimal.ONE),
                new PurchaseReceiveLine(99, BigDecimal.ONE)), 1L));
        assertThrows(IllegalArgumentException.class, () -> salesBusiness.dispatch(unit, 1, 3, 1,
            List.of(new SalesDispatchLine(10, BigDecimal.ONE),
                new SalesDispatchLine(99, BigDecimal.ONE)), 1L));
        verify(purchases, never()).receiveLine(any(), eq(10L), any());
        verify(sales, never()).dispatchLine(any(), eq(10L), any());
        verifyNoInteractions(inventory);
    }

    @Test
    void rejectsDuplicateLines() {
        assertThrows(IllegalArgumentException.class, () -> purchaseBusiness.receive(unit, 1, 3, 1,
            List.of(new PurchaseReceiveLine(10, BigDecimal.ONE),
                new PurchaseReceiveLine(10, BigDecimal.ONE)), 1L));
        assertThrows(IllegalArgumentException.class, () -> salesBusiness.dispatch(unit, 1, 3, 1,
            List.of(new SalesDispatchLine(10, BigDecimal.ONE),
                new SalesDispatchLine(10, BigDecimal.ONE)), 1L));
        verify(purchases, never()).receiveLine(any(), eq(10L), any());
        verify(sales, never()).dispatchLine(any(), eq(10L), any());
        verifyNoInteractions(inventory);
    }

    @Test
    void rejectsInvalidQuantitiesInBusinessLayer() {
        for (BigDecimal quantity : new BigDecimal[] {null, BigDecimal.ZERO,
            BigDecimal.ONE.negate(), ordered.add(BigDecimal.ONE)}) {
            assertThrows(IllegalArgumentException.class, () -> receive(10, quantity));
            assertThrows(IllegalArgumentException.class, () -> dispatch(10, quantity));
        }
        verify(purchases, never()).receiveLine(any(), eq(10L), any());
        verify(sales, never()).dispatchLine(any(), eq(10L), any());
        verifyNoInteractions(inventory);
    }

    @Test
    void rejectsStaleVersionsBeforeStockChanges() {
        assertThrows(ConcurrencyException.class, () -> purchaseBusiness.receive(unit, 1, 2, 1,
            List.of(new PurchaseReceiveLine(10, BigDecimal.ONE)), 1L));
        assertThrows(ConcurrencyException.class, () -> salesBusiness.dispatch(unit, 1, 2, 1,
            List.of(new SalesDispatchLine(10, BigDecimal.ONE)), 1L));
        verifyNoInteractions(inventory);
    }

    @Test
    void partialFulfillmentDoesNotMarkOrderComplete() {
        arrangeUpdatedLines(BigDecimal.ONE);
        assertEquals("CONFIRMED", receive(10, BigDecimal.ONE).status());
        assertEquals("CONFIRMED", dispatch(10, BigDecimal.ONE).status());
        verify(inventory).adjust(unit, 1, 20, BigDecimal.ONE,
            "RECEPTION", "PURCHASE", 1L, "Purchase receipt", 1L);
        verify(inventory).adjust(unit, 1, 20, BigDecimal.ONE.negate(),
            "DISPATCH", "SALES", 1L, "Sales dispatch", 1L);
    }

    @Test
    void fullFulfillmentMarksOrderComplete() {
        arrangeUpdatedLines(ordered);
        assertEquals("RECEIVED", receive(10, ordered).status());
        assertEquals("DISPATCHED", dispatch(10, ordered).status());
    }

    @Test
    void cannotMarkOrdersFulfilledWithoutStockOperations() {
        assertThrows(ConflictException.class,
            () -> purchaseBusiness.updateStatus(unit, 1, 3, "RECEIVED"));
        assertThrows(ConflictException.class,
            () -> salesBusiness.updateStatus(unit, 1, 3, "DISPATCHED"));
        verifyNoInteractions(inventory);
    }

    @Test
    void cancelledOrdersCannotBeFulfilled() {
        when(purchases.findPurchaseById(unit, 1)).thenReturn(Optional.of(purchase("CANCELLED")));
        when(sales.findSalesById(unit, 1)).thenReturn(Optional.of(sale("CANCELLED")));
        assertThrows(ConflictException.class, () -> receive(10, BigDecimal.ONE));
        assertThrows(ConflictException.class, () -> dispatch(10, BigDecimal.ONE));
        verifyNoInteractions(inventory);
    }

    private void arrangeUpdatedLines(BigDecimal quantity) {
        when(purchases.receiveLine(unit, 10, quantity))
            .thenReturn(new PurchaseOrderLine(10L, 20, ordered, quantity));
        when(sales.dispatchLine(unit, 10, quantity))
            .thenReturn(new SalesOrderLine(10L, 20, ordered, quantity));
    }

    private PurchaseOrder receive(long lineId, BigDecimal quantity) {
        return purchaseBusiness.receive(unit, 1, 3, 1,
            List.of(new PurchaseReceiveLine(lineId, quantity)), 1L);
    }

    private SalesOrder dispatch(long lineId, BigDecimal quantity) {
        return salesBusiness.dispatch(unit, 1, 3, 1,
            List.of(new SalesDispatchLine(lineId, quantity)), 1L);
    }

    private PurchaseOrder purchase(String status) {
        return new PurchaseOrder(1L, 1, 1, "PO-1", status, 3, null, null,
            List.of(new PurchaseOrderLine(10L, 20, ordered, BigDecimal.ZERO)));
    }

    private SalesOrder sale(String status) {
        return new SalesOrder(1L, 1, 1, "SO-1", status, 3, null, null,
            List.of(new SalesOrderLine(10L, 20, ordered, BigDecimal.ZERO)));
    }
}

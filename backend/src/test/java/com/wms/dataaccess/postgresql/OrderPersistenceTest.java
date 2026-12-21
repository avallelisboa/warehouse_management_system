package com.wms.dataaccess.postgresql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.testcontainers.postgresql.PostgreSQLContainer;
import com.wms.business.errors.ConcurrencyException;
import com.wms.business.operations.PurchaseBusiness;
import com.wms.business.operations.PurchaseOrder;
import com.wms.business.operations.PurchaseOrderLine;
import com.wms.business.operations.PurchaseReceiveLine;
import com.wms.business.operations.SalesBusiness;
import com.wms.business.operations.SalesDispatchLine;
import com.wms.business.operations.SalesOrder;
import com.wms.business.operations.SalesOrderLine;
import com.wms.business.operations.WarehouseLocation;
import com.wms.business.transactions.IUnitOfWorkExecutor;
import com.wms.dataaccess.DatabaseConfiguration;

@EnabledIfEnvironmentVariable(named = "WMS_POSTGRES_TESTS", matches = "true")
class OrderPersistenceTest {
    private static final PostgreSQLContainer database = new PostgreSQLContainer("postgres:18-alpine");
    private static PostgreSqlDataAccessFactory factory;
    private static IUnitOfWorkExecutor executor;
    private static PurchaseBusiness purchases;
    private static SalesBusiness sales;
    private static long companyId;
    private static long productId;
    private static long supplierId;
    private static long customerId;
    private static long warehouseId;
    private static long locationId;

    @BeforeAll
    static void initialize() throws Exception {
        database.start();
        factory = PostgreSqlDataAccessFactory.initialize(new DatabaseConfiguration(
            database.getJdbcUrl(), database.getUsername(), database.getPassword()));
        executor = factory.createUnitOfWorkExecutor();
        purchases = new PurchaseBusiness(factory.createPurchaseRepository(), new com.wms.business.operations.InventoryBusiness(factory.createInventoryRepository()));
        sales = new SalesBusiness(factory.createSalesRepository(), new com.wms.business.operations.InventoryBusiness(factory.createInventoryRepository()));
        executor.execute(unit -> {
            companyId = factory.createCompanyRepository().findByCode(unit, "ACME").orElseThrow().id();
            productId = factory.createProductRepository().findBySku(unit, "SKU-LAPTOP").orElseThrow().id();
            supplierId = factory.createTradingPartnerRepository().suppliers(unit, companyId).getFirst().id();
            customerId = factory.createTradingPartnerRepository().customers(unit, companyId).getFirst().id();
            warehouseId = factory.createWarehouseRepository().findByCompany(unit, companyId).getFirst().id();
            locationId = factory.createWarehouseRepository().locations(unit, warehouseId).getFirst().id();
            return null;
        });
    }

    @AfterAll
    static void shutdown() {
        try {
            if (factory != null) factory.shutdown();
        } finally {
            database.stop();
        }
    }

    @Test
    void successiveReceiptsAdvanceVersionAndCompleteOnlyAfterAllStockArrives() throws Exception {
        PurchaseOrder order = createPurchase();
        BigDecimal before = quantity(locationId);
        PurchaseOrder partial = executor.execute(unit -> purchases.receive(unit, order.id(), order.version(),
            locationId, List.of(new PurchaseReceiveLine(order.lines().getFirst().id(), BigDecimal.ONE)), null));
        assertEquals("DRAFT", partial.status());
        assertTrue(partial.version() > order.version());
        PurchaseOrder complete = executor.execute(unit -> purchases.receive(unit, partial.id(), partial.version(),
            locationId, List.of(new PurchaseReceiveLine(partial.lines().getFirst().id(), BigDecimal.ONE)), null));
        assertEquals("RECEIVED", complete.status());
        assertTrue(complete.version() > partial.version());
        assertEquals(0, before.add(BigDecimal.TWO).compareTo(quantity(locationId)));
    }

    @Test
    void successiveDispatchesAdvanceVersionAndCompleteOnlyAfterAllStockLeaves() throws Exception {
        SalesOrder order = createSale();
        BigDecimal before = quantity(locationId);
        SalesOrder partial = executor.execute(unit -> sales.dispatch(unit, order.id(), order.version(),
            locationId, List.of(new SalesDispatchLine(order.lines().getFirst().id(), BigDecimal.ONE)), null));
        assertEquals("DRAFT", partial.status());
        assertTrue(partial.version() > order.version());
        SalesOrder complete = executor.execute(unit -> sales.dispatch(unit, partial.id(), partial.version(),
            locationId, List.of(new SalesDispatchLine(partial.lines().getFirst().id(), BigDecimal.ONE)), null));
        assertEquals("DISPATCHED", complete.status());
        assertTrue(complete.version() > partial.version());
        assertEquals(0, before.subtract(BigDecimal.TWO).compareTo(quantity(locationId)));
    }

    @Test
    void receiptConflictRollsBackLinesStockAndMovementTogether() throws Exception {
        PurchaseOrder order = createPurchase();
        long otherLocation = createLocation();
        assertThrows(ConcurrencyException.class, () -> executor.execute(staleUnit -> {
            PurchaseOrder stale = purchases.find(staleUnit, order.id());
            executor.execute(unit -> purchases.receive(unit, order.id(), order.version(), locationId,
                List.of(new PurchaseReceiveLine(order.lines().getFirst().id(), BigDecimal.ONE)), null));
            return purchases.receive(staleUnit, stale.id(), stale.version(), otherLocation,
                List.of(new PurchaseReceiveLine(stale.lines().getFirst().id(), BigDecimal.ONE)), null);
        }));
        PurchaseOrder saved = executor.execute(unit -> purchases.find(unit, order.id()));
        assertEquals(0, BigDecimal.ONE.compareTo(saved.lines().getFirst().receivedQuantity()));
        assertEquals(0, BigDecimal.ZERO.compareTo(quantity(otherLocation)));
        assertNoMovements(otherLocation);
    }

    @Test
    void dispatchConflictRollsBackLinesStockAndMovementTogether() throws Exception {
        SalesOrder order = createSale();
        long otherLocation = createLocation();
        executor.execute(unit -> factory.createInventoryRepository().adjust(unit, otherLocation,
            productId, BigDecimal.TEN, "RECEPTION", "TEST", null, "Test stock", null));
        assertThrows(ConcurrencyException.class, () -> executor.execute(staleUnit -> {
            SalesOrder stale = sales.find(staleUnit, order.id());
            executor.execute(unit -> sales.dispatch(unit, order.id(), order.version(), locationId,
                List.of(new SalesDispatchLine(order.lines().getFirst().id(), BigDecimal.ONE)), null));
            return sales.dispatch(staleUnit, stale.id(), stale.version(), otherLocation,
                List.of(new SalesDispatchLine(stale.lines().getFirst().id(), BigDecimal.ONE)), null);
        }));
        SalesOrder saved = executor.execute(unit -> sales.find(unit, order.id()));
        assertEquals(0, BigDecimal.ONE.compareTo(saved.lines().getFirst().dispatchedQuantity()));
        assertEquals(0, BigDecimal.TEN.compareTo(quantity(otherLocation)));
        assertTrue(executor.<Boolean>execute(unit -> factory.createInventoryRepository().movements(unit, 500).stream()
            .noneMatch(movement -> movement.locationId() == otherLocation && "DISPATCH".equals(movement.type()))));
    }

    private PurchaseOrder createPurchase() throws Exception {
        return executor.execute(unit -> purchases.create(unit, companyId, supplierId, UUID.randomUUID().toString(),
            List.of(new PurchaseOrderLine(null, productId, BigDecimal.TWO, BigDecimal.ZERO))));
    }

    private SalesOrder createSale() throws Exception {
        return executor.execute(unit -> sales.create(unit, companyId, customerId, UUID.randomUUID().toString(),
            List.of(new SalesOrderLine(null, productId, BigDecimal.TWO, BigDecimal.ZERO))));
    }

    private long createLocation() throws Exception {
        return executor.execute(unit -> factory.createWarehouseRepository().saveLocation(unit,
            new WarehouseLocation(null, warehouseId, UUID.randomUUID().toString().substring(0, 8),
                "Integration test", true, 0)).id());
    }

    private BigDecimal quantity(long location) throws Exception {
        return executor.execute(unit -> factory.createInventoryRepository().balancesByLocation(unit, location)
            .stream().filter(balance -> balance.productId() == productId)
            .map(balance -> balance.quantity()).findFirst().orElse(BigDecimal.ZERO));
    }

    private void assertNoMovements(long location) throws Exception {
        assertTrue(executor.<Boolean>execute(unit -> factory.createInventoryRepository().movements(unit, 500)
            .stream().noneMatch(movement -> movement.locationId() == location)));
    }
}

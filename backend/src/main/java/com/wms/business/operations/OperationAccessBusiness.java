package com.wms.business.operations;

import java.math.BigDecimal;
import com.wms.business.errors.ForbiddenException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.identity.AuthorizationBusiness;
import com.wms.business.identity.AuthorizationBusiness.Permission;
import com.wms.business.repositories.IWarehouseRepository;
import com.wms.business.repositories.ITradingPartnerRepository;
import com.wms.business.repositories.IProductRepository;
import com.wms.business.repositories.IUnitOfMeasurementRepository;
import com.wms.business.transactions.IUnitOfWork;

/** Checks actual operational parent relationships before a service invokes mutations. */
public final class OperationAccessBusiness {
    private final AuthorizationBusiness authorization;
    private final IWarehouseRepository warehouses;
    private final ITradingPartnerRepository partners;
    private final IProductRepository products;
    private final IUnitOfMeasurementRepository units;

    public OperationAccessBusiness(AuthorizationBusiness authorization, IWarehouseRepository warehouses,
                                    ITradingPartnerRepository partners, IProductRepository products,
                                    IUnitOfMeasurementRepository units) {
        this.authorization = authorization;
        this.warehouses = warehouses;
        this.partners = partners;
        this.products = products;
        this.units = units;
    }

    public Warehouse warehouse(IUnitOfWork unit, long actor, long id, Permission permission) {
        Warehouse warehouse = warehouses.findById(unit, id)
            .orElseThrow(() -> new NotFoundException("Warehouse not found"));
        authorization.company(unit, actor, warehouse.companyId(), permission);
        if (permission == Permission.OPERATE && !warehouse.active()) {
            throw new IllegalArgumentException("Warehouse is inactive");
        }
        return warehouse;
    }

    public long location(IUnitOfWork unit, long actor, long id, Permission permission) {
        WarehouseLocation location = warehouses.findLocation(unit, id)
            .orElseThrow(() -> new NotFoundException("Location not found"));
        Warehouse warehouse = warehouse(unit, actor, location.warehouseId(), permission);
        if (permission != Permission.READ && !location.active()) {
            throw new IllegalArgumentException("Location is inactive");
        }
        return warehouse.companyId();
    }

    public void sameCompany(long expected, long actual) {
        if (expected != actual) throw new ForbiddenException("Resources must belong to the same company");
    }

    public void supplier(IUnitOfWork unit, long company, long id) {
        Supplier supplier = partners.findSupplier(unit, id)
            .orElseThrow(() -> new NotFoundException("Supplier not found"));
        sameCompany(company, supplier.companyId());
        if (!supplier.active()) throw new IllegalArgumentException("Supplier is inactive");
    }

    public void customer(IUnitOfWork unit, long company, long id) {
        Customer customer = partners.findCustomer(unit, id)
            .orElseThrow(() -> new NotFoundException("Customer not found"));
        sameCompany(company, customer.companyId());
        if (!customer.active()) throw new IllegalArgumentException("Customer is inactive");
    }

    public void quantity(IUnitOfWork unit, long productId, BigDecimal quantity) {
        var product = products.findById(unit, productId)
            .orElseThrow(() -> new NotFoundException("Product not found"));
        if (!product.active()) throw new IllegalArgumentException("Product is inactive");
        var measurement = units.findById(unit, product.unitId()).orElseThrow();
        if (!measurement.active()) throw new IllegalArgumentException("Unit is inactive");
        if (quantity == null || quantity.signum() == 0
            || quantity.stripTrailingZeros().scale() > measurement.decimalPlaces()
            || quantity.abs().compareTo(new BigDecimal("10000000000000")) >= 0) {
            throw new IllegalArgumentException("Quantity must be non-zero and respect the product unit precision");
        }
    }
}

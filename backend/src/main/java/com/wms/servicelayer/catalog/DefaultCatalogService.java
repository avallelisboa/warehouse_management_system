package com.wms.servicelayer.catalog;

import java.util.List;
import com.wms.business.catalog.CategoryBusiness;
import com.wms.business.catalog.UnitOfMeasurementBusiness;
import com.wms.business.catalog.ProductBusiness;
import com.wms.business.catalog.CatalogPageRequest;
import com.wms.business.transactions.IUnitOfWorkExecutor;

public final class DefaultCatalogService implements ICatalogService {
    private final CategoryBusiness categoryBusiness;
    private final UnitOfMeasurementBusiness unitBusiness;
    private final ProductBusiness productBusiness;
    private final IUnitOfWorkExecutor executor;

    public DefaultCatalogService(CategoryBusiness categoryBusiness,UnitOfMeasurementBusiness unitBusiness,
                                 ProductBusiness productBusiness,IUnitOfWorkExecutor executor){
        this.categoryBusiness=categoryBusiness;this.unitBusiness=unitBusiness;this.productBusiness=productBusiness;this.executor=executor;
    }

    @Override public CatalogResponses.CategoryResponse createCategory(CatalogCommands.CategoryCreate c,Long actorId)throws Exception{return executor.execute(u->mapCategory(categoryBusiness.create(u,c.parentId(),c.code(),c.name(),actorId)));}
    @Override public CatalogResponses.CategoryResponse updateCategory(long id,CatalogCommands.CategoryUpdate c,Long actorId)throws Exception{return executor.execute(u->mapCategory(categoryBusiness.update(u,id,c.version(),c.parentId(),c.code(),c.name(),c.active(),actorId)));}
    @Override public List<CatalogResponses.CategoryResponse> listCategories(Boolean active)throws Exception{return executor.execute(u->categoryBusiness.findAll(u,active).stream().map(this::mapCategory).toList());}
    @Override public CatalogResponses.UnitResponse createUnit(CatalogCommands.UnitCreate c,Long actorId)throws Exception{return executor.execute(u->mapUnit(unitBusiness.create(u,c.code(),c.name(),c.decimalPlaces(),actorId)));}
    @Override public CatalogResponses.UnitResponse updateUnit(long id,CatalogCommands.UnitUpdate c,Long actorId)throws Exception{return executor.execute(u->mapUnit(unitBusiness.update(u,id,c.version(),c.code(),c.name(),c.decimalPlaces(),c.active(),actorId)));}
    @Override public List<CatalogResponses.UnitResponse> listUnits(Boolean active)throws Exception{return executor.execute(u->unitBusiness.findAll(u,active).stream().map(this::mapUnit).toList());}
    @Override public CatalogResponses.ProductResponse createProduct(CatalogCommands.ProductCreate c,Long actorId)throws Exception{return executor.execute(u->mapProduct(u,productBusiness.create(u,c.categoryId(),c.unitId(),c.sku(),c.name(),c.description(),c.lowStockThreshold(),c.barcodes(),actorId)));}
    @Override public CatalogResponses.ProductResponse updateProduct(long id,CatalogCommands.ProductUpdate c,Long actorId)throws Exception{return executor.execute(u->mapProduct(u,productBusiness.update(u,id,c.version(),c.categoryId(),c.unitId(),c.sku(),c.name(),c.description(),c.active(),c.lowStockThreshold(),actorId)));}
    @Override public CatalogResponses.ProductResponse findProduct(long id)throws Exception{return executor.execute(u->mapProduct(u,productBusiness.find(u,id)));}
    @Override public CatalogResponses.PageResponse<CatalogResponses.ProductResponse> searchProducts(CatalogCommands.ProductSearch c)throws Exception{return executor.execute(u->{var r=productBusiness.search(u,new CatalogPageRequest(c.page(),c.size(),c.sortBy(),c.sortDirection(),c.search(),c.categoryId(),c.active()));return new CatalogResponses.PageResponse<>(r.content().stream().map(p->mapProduct(u,p)).toList(),r.totalElements(),r.page(),r.size());});}

    private CatalogResponses.CategoryResponse mapCategory(com.wms.business.catalog.Category c){return new CatalogResponses.CategoryResponse(c.id(),c.parentId(),c.code(),c.name(),c.active(),c.version(),c.createdAt(),c.updatedAt());}
    private CatalogResponses.UnitResponse mapUnit(com.wms.business.catalog.UnitOfMeasurement u){return new CatalogResponses.UnitResponse(u.id(),u.code(),u.name(),u.decimalPlaces(),u.active(),u.version(),u.createdAt(),u.updatedAt());}
    private CatalogResponses.ProductResponse mapProduct(com.wms.business.transactions.IUnitOfWork u,com.wms.business.catalog.Product p){var barcodes=productBusiness.findBarcodes(u,p.id()).stream().map(b->new CatalogResponses.BarcodeResponse(b.id(),b.productId(),b.barcode(),b.primary(),b.version())).toList();return new CatalogResponses.ProductResponse(p.id(),p.categoryId(),p.unitId(),p.sku(),p.name(),p.description(),p.active(),p.lowStockThreshold(),p.version(),p.createdAt(),p.updatedAt(),barcodes);}
}

package com.wms.servicelayer.catalog;

import java.util.List;

public interface ICatalogService {
    CatalogResponses.CategoryResponse createCategory(CatalogCommands.CategoryCreate command,Long actorId)throws Exception;
    CatalogResponses.CategoryResponse updateCategory(long id,CatalogCommands.CategoryUpdate command,Long actorId)throws Exception;
    List<CatalogResponses.CategoryResponse> listCategories(Boolean active)throws Exception;
    CatalogResponses.UnitResponse createUnit(CatalogCommands.UnitCreate command,Long actorId)throws Exception;
    CatalogResponses.UnitResponse updateUnit(long id,CatalogCommands.UnitUpdate command,Long actorId)throws Exception;
    List<CatalogResponses.UnitResponse> listUnits(Boolean active)throws Exception;
    CatalogResponses.ProductResponse createProduct(CatalogCommands.ProductCreate command,Long actorId)throws Exception;
    CatalogResponses.ProductResponse updateProduct(long id,CatalogCommands.ProductUpdate command,Long actorId)throws Exception;
    CatalogResponses.ProductResponse findProduct(long id)throws Exception;
    CatalogResponses.PageResponse<CatalogResponses.ProductResponse> searchProducts(CatalogCommands.ProductSearch command)throws Exception;
}

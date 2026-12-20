package com.wms.business.repositories;

import java.util.List;
import java.util.Optional;
import com.wms.business.catalog.CatalogPageRequest;
import com.wms.business.catalog.CatalogPageResult;
import com.wms.business.catalog.Product;
import com.wms.business.catalog.ProductBarcode;
import com.wms.business.transactions.IUnitOfWork;

public interface IProductRepository {
    Optional<Product> findById(IUnitOfWork unitOfWork, long id);
    Optional<Product> findBySku(IUnitOfWork unitOfWork, String sku);
    CatalogPageResult<Product> search(IUnitOfWork unitOfWork, CatalogPageRequest request);
    Product save(IUnitOfWork unitOfWork, Product product);
    List<ProductBarcode> findBarcodes(IUnitOfWork unitOfWork, long productId);
    ProductBarcode saveBarcode(IUnitOfWork unitOfWork, ProductBarcode barcode);
}

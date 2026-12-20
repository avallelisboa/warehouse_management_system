package com.wms.business.catalog;

public record ProductBarcode(Long id, Long productId, String barcode,
                             boolean primary, long version) {
}

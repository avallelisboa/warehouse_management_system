package com.wms.dataaccess.postgresql.entity;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name="product_barcodes")
public class ProductBarcodeEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="product_id",nullable=false) private Long productId;
    @Column(nullable=false,length=128,unique=true) private String barcode;
    @Column(name="primary_barcode",nullable=false) private boolean primary;
    @Version private long version;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @Column(name="created_by") private Long createdBy;
    @Column(name="updated_by") private Long updatedBy;
    protected ProductBarcodeEntity() {}
    public ProductBarcodeEntity(Long productId,String barcode,boolean primary){this.productId=productId;this.barcode=barcode;this.primary=primary;}
    @PrePersist void onCreate(){Instant now=Instant.now();if(createdAt==null)createdAt=now;updatedAt=now;} @PreUpdate void onUpdate(){updatedAt=Instant.now();}
    public Long getId(){return id;} public Long getProductId(){return productId;} public String getBarcode(){return barcode;} public boolean isPrimary(){return primary;} public void setPrimary(boolean primary){this.primary=primary;} public long getVersion(){return version;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}

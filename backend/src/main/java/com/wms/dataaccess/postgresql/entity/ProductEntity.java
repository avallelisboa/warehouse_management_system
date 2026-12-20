package com.wms.dataaccess.postgresql.entity;

import java.math.BigDecimal;
import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name="products")
public class ProductEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="category_id") private Long categoryId;
    @Column(name="unit_id",nullable=false) private Long unitId;
    @Column(nullable=false,length=64,unique=true) private String sku;
    @Column(nullable=false) private String name;
    @Column(columnDefinition="text") private String description;
    @Column(nullable=false) private boolean active=true;
    @Column(name="low_stock_threshold",nullable=false,precision=19,scale=6) private BigDecimal lowStockThreshold;
    @Version private long version;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @Column(name="created_by") private Long createdBy;
    @Column(name="updated_by") private Long updatedBy;
    protected ProductEntity() {}
    public ProductEntity(Long categoryId,Long unitId,String sku,String name,String description,BigDecimal lowStockThreshold,Long actorId){this.categoryId=categoryId;this.unitId=unitId;this.sku=sku;this.name=name;this.description=description;this.lowStockThreshold=lowStockThreshold;this.createdBy=actorId;this.updatedBy=actorId;}
    @PrePersist void onCreate(){Instant now=Instant.now();if(createdAt==null)createdAt=now;updatedAt=now;} @PreUpdate void onUpdate(){updatedAt=Instant.now();}
    public Long getId(){return id;} public Long getCategoryId(){return categoryId;} public void setCategoryId(Long categoryId){this.categoryId=categoryId;} public Long getUnitId(){return unitId;} public void setUnitId(Long unitId){this.unitId=unitId;} public String getSku(){return sku;} public void setSku(String sku){this.sku=sku;} public String getName(){return name;} public void setName(String name){this.name=name;} public String getDescription(){return description;} public void setDescription(String description){this.description=description;} public boolean isActive(){return active;} public void setActive(boolean active){this.active=active;} public BigDecimal getLowStockThreshold(){return lowStockThreshold;} public void setLowStockThreshold(BigDecimal lowStockThreshold){this.lowStockThreshold=lowStockThreshold;} public long getVersion(){return version;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public Long getCreatedBy(){return createdBy;} public Long getUpdatedBy(){return updatedBy;} public void setUpdatedBy(Long updatedBy){this.updatedBy=updatedBy;}
}

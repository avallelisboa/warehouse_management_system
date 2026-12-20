package com.wms.dataaccess.postgresql.entity;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class CategoryEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "parent_id") private Long parentId;
    @Column(nullable=false,length=32,unique=true) private String code;
    @Column(nullable=false) private String name;
    @Column(nullable=false) private boolean active=true;
    @Version private long version;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @Column(name="created_by") private Long createdBy;
    @Column(name="updated_by") private Long updatedBy;
    protected CategoryEntity() {}
    public CategoryEntity(Long parentId, String code, String name, Long actorId) { this.parentId=parentId; this.code=code; this.name=name; this.createdBy=actorId; this.updatedBy=actorId; }
    @PrePersist void onCreate(){ Instant now=Instant.now(); if(createdAt==null)createdAt=now; updatedAt=now; }
    @PreUpdate void onUpdate(){ updatedAt=Instant.now(); }
    public Long getId(){return id;} public Long getParentId(){return parentId;} public void setParentId(Long parentId){this.parentId=parentId;} public String getCode(){return code;} public void setCode(String code){this.code=code;} public String getName(){return name;} public void setName(String name){this.name=name;} public boolean isActive(){return active;} public void setActive(boolean active){this.active=active;} public long getVersion(){return version;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public Long getCreatedBy(){return createdBy;} public Long getUpdatedBy(){return updatedBy;} public void setUpdatedBy(Long updatedBy){this.updatedBy=updatedBy;}
}

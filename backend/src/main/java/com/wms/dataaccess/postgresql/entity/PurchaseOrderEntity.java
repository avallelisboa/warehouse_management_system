package com.wms.dataaccess.postgresql.entity;
import java.time.Instant;import jakarta.persistence.*;
@Entity
@Table(name = "purchase_orders")
public class PurchaseOrderEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "company_id", nullable = false)
    private long companyId;
    @Column(name = "supplier_id", nullable = false)
    private long supplierId;
    @Column(name = "order_number", nullable = false)
    private String orderNumber;
    @Column(nullable = false)
    private String status = "DRAFT";
    @Version
    private long version;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected PurchaseOrderEntity() {}

    public PurchaseOrderEntity(long companyId, long supplierId, String orderNumber) {
        this.companyId = companyId;
        this.supplierId = supplierId;
        this.orderNumber = orderNumber;
    }

    public Long getId() { return id; }
    public long getCompanyId() { return companyId; }
    public long getSupplierId() { return supplierId; }
    public String getOrderNumber() { return orderNumber; }
    public String getStatus() { return status; }

    public void setStatus(String status) {
        this.status = status;
        // Partial receipts retain their status but must still advance the aggregate version.
        Instant now = Instant.now();
        updatedAt = now.isAfter(updatedAt) ? now : updatedAt.plusNanos(1);
    }

    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}

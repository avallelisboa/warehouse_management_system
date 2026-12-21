package com.wms.dataaccess.postgresql;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import com.wms.business.errors.ConcurrencyException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.operations.*;
import com.wms.business.repositories.*;
import com.wms.business.transactions.IUnitOfWork;
import com.wms.dataaccess.postgresql.entity.*;
import com.wms.business.reporting.DashboardSummary;
import com.wms.business.reporting.LowStockItem;
import com.wms.business.reporting.RecentMovement;

public final class PostgreSqlOperationsRepository implements IWarehouseRepository,IInventoryRepository,IPurchaseRepository,ISalesRepository,ITradingPartnerRepository {
    private EntityManager em(IUnitOfWork unitOfWork){if(!(unitOfWork instanceof PostgreSqlUnitOfWork uow))throw new IllegalArgumentException("Operations repository requires PostgreSQL Unit of Work");return uow.entityManager();}

    @Override public Optional<Warehouse> findById(IUnitOfWork u,long id){WarehouseEntity e=em(u).find(WarehouseEntity.class,id);return Optional.ofNullable(e).map(x->new Warehouse(x.getId(),x.getCompanyId(),x.getCode(),x.getName(),x.getAddress(),x.isActive(),x.getVersion()));}
    @Override public Optional<WarehouseLocation> findLocation(IUnitOfWork u,long id) {
        return Optional.ofNullable(em(u).find(WarehouseLocationEntity.class, id))
            .map(x -> new WarehouseLocation(x.getId(), x.getWarehouseId(), x.getCode(), x.getName(), x.isActive(), x.getVersion()));
    }
    @Override public List<Warehouse> findByCompany(IUnitOfWork u,long companyId){return em(u).createQuery("select w from WarehouseEntity w where w.companyId=:companyId order by w.name",WarehouseEntity.class).setParameter("companyId",companyId).getResultList().stream().map(x->new Warehouse(x.getId(),x.getCompanyId(),x.getCode(),x.getName(),x.getAddress(),x.isActive(),x.getVersion())).toList();}
    @Override public Warehouse save(IUnitOfWork u,Warehouse warehouse){EntityManager e=em(u);WarehouseEntity x;if(warehouse.id()==null){x=new WarehouseEntity(warehouse.companyId(),warehouse.code(),warehouse.name(),warehouse.address(),null);e.persist(x);}else{x=e.find(WarehouseEntity.class,warehouse.id());if(x==null)throw new NotFoundException("Warehouse not found");if(x.getVersion()!=warehouse.version())throw new ConcurrencyException("Warehouse changed concurrently");x.setCode(warehouse.code());x.setName(warehouse.name());x.setAddress(warehouse.address());x.setActive(warehouse.active());}try{e.flush();}catch(OptimisticLockException ex){throw new ConcurrencyException("Warehouse changed concurrently");}return new Warehouse(x.getId(),x.getCompanyId(),x.getCode(),x.getName(),x.getAddress(),x.isActive(),x.getVersion());}
    @Override public List<WarehouseLocation> locations(IUnitOfWork u,long warehouseId){return em(u).createQuery("select l from WarehouseLocationEntity l where l.warehouseId=:warehouseId order by l.name",WarehouseLocationEntity.class).setParameter("warehouseId",warehouseId).getResultList().stream().map(x->new WarehouseLocation(x.getId(),x.getWarehouseId(),x.getCode(),x.getName(),x.isActive(),x.getVersion())).toList();}
    @Override public WarehouseLocation saveLocation(IUnitOfWork u,WarehouseLocation location){EntityManager e=em(u);WarehouseLocationEntity x;if(location.id()==null){x=new WarehouseLocationEntity(location.warehouseId(),location.code(),location.name(),null);e.persist(x);}else{x=e.find(WarehouseLocationEntity.class,location.id());if(x==null)throw new NotFoundException("Location not found");if(x.getVersion()!=location.version())throw new ConcurrencyException("Location changed concurrently");x.setCode(location.code());x.setName(location.name());x.setActive(location.active());}try{e.flush();}catch(OptimisticLockException ex){throw new ConcurrencyException("Location changed concurrently");}return new WarehouseLocation(x.getId(),x.getWarehouseId(),x.getCode(),x.getName(),x.isActive(),x.getVersion());}

    @Override public StockBalance findOrCreateBalance(IUnitOfWork u,long locationId,long productId){
        EntityManager e=em(u);
        if(e.find(WarehouseLocationEntity.class,locationId,jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)==null)
            throw new NotFoundException("Location not found");
        List<StockBalanceEntity> list=e.createQuery("select s from StockBalanceEntity s where s.locationId=:locationId and s.productId=:productId",StockBalanceEntity.class).setParameter("locationId",locationId).setParameter("productId",productId).setMaxResults(1).getResultList();
        StockBalanceEntity x;
        if(list.isEmpty()){x=new StockBalanceEntity(locationId,productId);e.persist(x);e.flush();}
        else{x=list.get(0);}
        return new StockBalance(x.getId(),x.getLocationId(),x.getProductId(),x.getQuantity(),x.getVersion());
    }
    @Override public StockBalance adjust(IUnitOfWork u,long locationId,long productId,BigDecimal delta,String movementType,String referenceType,Long referenceId,String note,Long actorId){StockBalance balance=findOrCreateBalance(u,locationId,productId);EntityManager e=em(u);StockBalanceEntity x=e.find(StockBalanceEntity.class,balance.id());BigDecimal next=x.getQuantity().add(delta);if(next.signum()<0)throw new IllegalArgumentException("Insufficient stock");x.setQuantity(next);e.persist(new StockMovementEntity(locationId,productId,movementType,delta,referenceType,referenceId,note,actorId));try{e.flush();}catch(OptimisticLockException ex){throw new ConcurrencyException("Stock changed concurrently");}return new StockBalance(x.getId(),x.getLocationId(),x.getProductId(),x.getQuantity(),x.getVersion());}
    @Override public List<StockBalance> balancesByLocation(IUnitOfWork u,long locationId){return em(u).createQuery("select s from StockBalanceEntity s where s.locationId=:locationId order by s.productId",StockBalanceEntity.class).setParameter("locationId",locationId).getResultList().stream().map(x->new StockBalance(x.getId(),x.getLocationId(),x.getProductId(),x.getQuantity(),x.getVersion())).toList();}
    @Override public DashboardSummary dashboard(IUnitOfWork u){
        EntityManager e=em(u);
        long companyCount=e.createQuery("select count(c) from CompanyEntity c",Long.class).getSingleResult();
        long warehouseCount=e.createQuery("select count(w) from WarehouseEntity w",Long.class).getSingleResult();
        long productCount=e.createQuery("select count(p) from ProductEntity p",Long.class).getSingleResult();
        long supplierCount=e.createQuery("select count(s) from SupplierEntity s",Long.class).getSingleResult();
        long customerCount=e.createQuery("select count(c) from CustomerEntity c",Long.class).getSingleResult();
        long purchaseCount=e.createQuery("select count(p) from PurchaseOrderEntity p",Long.class).getSingleResult();
        long salesCount=e.createQuery("select count(s) from SalesOrderEntity s",Long.class).getSingleResult();
        BigDecimal stockQuantity=e.createQuery("select coalesce(sum(s.quantity),0) from StockBalanceEntity s",BigDecimal.class).getSingleResult();
        java.util.List<LowStockItem> lowStock=new java.util.ArrayList<>();
        for(StockBalanceEntity balance:e.createQuery("select s from StockBalanceEntity s",StockBalanceEntity.class).getResultList()){
            ProductEntity product=e.find(ProductEntity.class,balance.getProductId());
            if(product!=null&&balance.getQuantity().compareTo(product.getLowStockThreshold())<0){
                lowStock.add(new LowStockItem(product.getId(),product.getSku(),product.getName(),balance.getQuantity(),product.getLowStockThreshold()));
            }
            if(lowStock.size()>=20)break;
        }
        java.util.List<RecentMovement> recent=e.createQuery("select m from StockMovementEntity m order by m.createdAt desc",StockMovementEntity.class).setMaxResults(10).getResultList().stream()
            .map(m->new RecentMovement(m.getId(),m.getProductId(),m.getMovementType(),m.getQuantity(),m.getCreatedAt())).toList();
        return new DashboardSummary(companyCount,warehouseCount,productCount,supplierCount,customerCount,purchaseCount,salesCount,stockQuantity,lowStock,recent);
    }

    @Override public List<StockMovement> movements(IUnitOfWork u,int limit){return em(u).createQuery("select m from StockMovementEntity m order by m.createdAt desc",StockMovementEntity.class).setMaxResults(Math.max(1,Math.min(limit,500))).getResultList().stream().map(x->new StockMovement(x.getId(),x.getLocationId(),x.getProductId(),x.getMovementType(),x.getQuantity(),x.getReferenceType(),x.getReferenceId(),x.getNote(),x.getCreatedAt(),x.getCreatedBy())).toList();}

    @Override public List<StockMovement> movements(IUnitOfWork unit,Long companyId,int limit) {
        if(companyId==null) return movements(unit,limit);
        return em(unit).createQuery("""
            select m from StockMovementEntity m, WarehouseLocationEntity l, WarehouseEntity w
            where m.locationId=l.id and l.warehouseId=w.id and w.companyId=:company
            order by m.createdAt desc, m.id desc
            """, StockMovementEntity.class).setParameter("company",companyId)
            .setMaxResults(Math.max(1,Math.min(limit,500))).getResultList().stream()
            .map(x->new StockMovement(x.getId(),x.getLocationId(),x.getProductId(),x.getMovementType(),
                x.getQuantity(),x.getReferenceType(),x.getReferenceId(),x.getNote(),x.getCreatedAt(),x.getCreatedBy())).toList();
    }

    @Override public DashboardSummary dashboard(IUnitOfWork unit,Long companyId) {
        if(companyId==null) return dashboard(unit);
        EntityManager e=em(unit);
        List<StockBalanceEntity> balances=e.createQuery("""
            select s from StockBalanceEntity s, WarehouseLocationEntity l, WarehouseEntity w
            where s.locationId=l.id and l.warehouseId=w.id and w.companyId=:company
            """,StockBalanceEntity.class).setParameter("company",companyId).getResultList();
        var lowStock=balances.stream().map(balance -> {
            ProductEntity product=e.find(ProductEntity.class,balance.getProductId());
            return new LowStockItem(product.getId(),product.getSku(),product.getName(),
                balance.getQuantity(),product.getLowStockThreshold());
        }).filter(item->item.quantity().compareTo(item.threshold())<0).limit(20).toList();
        var recent=movements(unit,companyId,10).stream()
            .map(m->new RecentMovement(m.id(),m.productId(),m.type(),m.quantity(),m.createdAt())).toList();
        return new DashboardSummary(1,count(e,"WarehouseEntity",companyId),
            e.createQuery("select count(p) from ProductEntity p",Long.class).getSingleResult(),
            count(e,"SupplierEntity",companyId),count(e,"CustomerEntity",companyId),
            count(e,"PurchaseOrderEntity",companyId),count(e,"SalesOrderEntity",companyId),
            balances.stream().map(StockBalanceEntity::getQuantity).reduce(BigDecimal.ZERO,BigDecimal::add),
            lowStock,recent);
    }

    private long count(EntityManager manager,String entity,long companyId) {
        return manager.createQuery("select count(e) from "+entity+" e where e.companyId=:company",Long.class)
            .setParameter("company",companyId).getSingleResult();
    }

    @Override public PurchaseOrder save(IUnitOfWork u,PurchaseOrder order,List<PurchaseOrderLine> lines){EntityManager e=em(u);PurchaseOrderEntity x;if(order.id()==null){x=new PurchaseOrderEntity(order.companyId(),order.supplierId(),order.orderNumber());e.persist(x);e.flush();for(PurchaseOrderLine line:lines)e.persist(new PurchaseOrderLineEntity(x.getId(),line.productId(),line.orderedQuantity()));}else{x=e.find(PurchaseOrderEntity.class,order.id());if(x==null)throw new NotFoundException("Purchase order not found");if(x.getVersion()!=order.version())throw new ConcurrencyException("Purchase order changed concurrently");x.setStatus(order.status());}try{e.flush();}catch(OptimisticLockException ex){throw new ConcurrencyException("Purchase order changed concurrently");}return mapPurchase(e,x);}
    @Override public Optional<PurchaseOrder> findPurchaseById(IUnitOfWork u,long id){PurchaseOrderEntity x=em(u).find(PurchaseOrderEntity.class,id);return Optional.ofNullable(x).map(e->mapPurchase(em(u),e));}
    @Override public List<PurchaseOrder> findPurchasesByCompany(IUnitOfWork u,long companyId){return em(u).createQuery("select p from PurchaseOrderEntity p where p.companyId=:companyId order by p.createdAt desc",PurchaseOrderEntity.class).setParameter("companyId",companyId).getResultList().stream().map(x->mapPurchase(em(u),x)).toList();}
    @Override public PurchaseOrderLine receiveLine(IUnitOfWork u,long lineId,BigDecimal quantity){PurchaseOrderLineEntity line=em(u).find(PurchaseOrderLineEntity.class,lineId);if(line==null)throw new NotFoundException("Purchase order line not found");if(quantity==null||quantity.signum()<=0)throw new IllegalArgumentException("Received quantity must be positive");BigDecimal next=line.getReceivedQuantity().add(quantity);if(next.compareTo(line.getOrderedQuantity())>0)throw new IllegalArgumentException("Received quantity exceeds ordered quantity");line.setReceivedQuantity(next);try{em(u).flush();}catch(OptimisticLockException ex){throw new ConcurrencyException("Purchase line changed concurrently");}return new PurchaseOrderLine(line.getId(),line.getProductId(),line.getOrderedQuantity(),line.getReceivedQuantity());}
    private PurchaseOrder mapPurchase(EntityManager e,PurchaseOrderEntity x){List<PurchaseOrderLine> lines=e.createQuery("select l from PurchaseOrderLineEntity l where l.purchaseOrderId=:id",PurchaseOrderLineEntity.class).setParameter("id",x.getId()).getResultList().stream().map(l->new PurchaseOrderLine(l.getId(),l.getProductId(),l.getOrderedQuantity(),l.getReceivedQuantity())).toList();return new PurchaseOrder(x.getId(),x.getCompanyId(),x.getSupplierId(),x.getOrderNumber(),x.getStatus(),x.getVersion(),x.getCreatedAt(),x.getUpdatedAt(),lines);}

    @Override public SalesOrder save(IUnitOfWork u,SalesOrder order,List<SalesOrderLine> lines){EntityManager e=em(u);SalesOrderEntity x;if(order.id()==null){x=new SalesOrderEntity(order.companyId(),order.customerId(),order.orderNumber());e.persist(x);e.flush();for(SalesOrderLine line:lines)e.persist(new SalesOrderLineEntity(x.getId(),line.productId(),line.quantity()));}else{x=e.find(SalesOrderEntity.class,order.id());if(x==null)throw new NotFoundException("Sales order not found");if(x.getVersion()!=order.version())throw new ConcurrencyException("Sales order changed concurrently");x.setStatus(order.status());}try{e.flush();}catch(OptimisticLockException ex){throw new ConcurrencyException("Sales order changed concurrently");}return mapSales(e,x);}
    @Override public Optional<SalesOrder> findSalesById(IUnitOfWork u,long id){SalesOrderEntity x=em(u).find(SalesOrderEntity.class,id);return Optional.ofNullable(x).map(e->mapSales(em(u),e));}
    @Override public List<SalesOrder> findSalesByCompany(IUnitOfWork u,long companyId){return em(u).createQuery("select s from SalesOrderEntity s where s.companyId=:companyId order by s.createdAt desc",SalesOrderEntity.class).setParameter("companyId",companyId).getResultList().stream().map(x->mapSales(em(u),x)).toList();}
    @Override public SalesOrderLine dispatchLine(IUnitOfWork u,long lineId,BigDecimal quantity){SalesOrderLineEntity line=em(u).find(SalesOrderLineEntity.class,lineId);if(line==null)throw new NotFoundException("Sales order line not found");if(quantity==null||quantity.signum()<=0)throw new IllegalArgumentException("Dispatched quantity must be positive");BigDecimal next=line.getDispatchedQuantity().add(quantity);if(next.compareTo(line.getQuantity())>0)throw new IllegalArgumentException("Dispatched quantity exceeds ordered quantity");line.setDispatchedQuantity(next);try{em(u).flush();}catch(OptimisticLockException ex){throw new ConcurrencyException("Sales line changed concurrently");}return new SalesOrderLine(line.getId(),line.getProductId(),line.getQuantity(),line.getDispatchedQuantity());}
    private SalesOrder mapSales(EntityManager e,SalesOrderEntity x){List<SalesOrderLine> lines=e.createQuery("select l from SalesOrderLineEntity l where l.salesOrderId=:id",SalesOrderLineEntity.class).setParameter("id",x.getId()).getResultList().stream().map(l->new SalesOrderLine(l.getId(),l.getProductId(),l.getQuantity(),l.getDispatchedQuantity())).toList();return new SalesOrder(x.getId(),x.getCompanyId(),x.getCustomerId(),x.getOrderNumber(),x.getStatus(),x.getVersion(),x.getCreatedAt(),x.getUpdatedAt(),lines);}

    @Override public Supplier saveSupplier(IUnitOfWork u,Supplier supplier){EntityManager e=em(u);List<SupplierEntity> existing=e.createQuery("select s from SupplierEntity s where s.companyId=:companyId and s.code=:code",SupplierEntity.class).setParameter("companyId",supplier.companyId()).setParameter("code",supplier.code()).setMaxResults(1).getResultList();SupplierEntity x;if(supplier.id()==null){if(!existing.isEmpty())throw new com.wms.business.errors.ConflictException("Supplier code already exists");x=new SupplierEntity(supplier.companyId(),supplier.code(),supplier.name(),supplier.email(),supplier.phone());e.persist(x);}else{x=e.find(SupplierEntity.class,supplier.id());if(x==null)throw new NotFoundException("Supplier not found");if(x.getVersion()!=supplier.version())throw new ConcurrencyException("Supplier changed concurrently");x.setCode(supplier.code());x.setName(supplier.name());x.setEmail(supplier.email());x.setPhone(supplier.phone());x.setActive(supplier.active());}e.flush();return new Supplier(x.getId(),x.getCompanyId(),x.getCode(),x.getName(),x.getEmail(),x.getPhone(),x.isActive(),x.getVersion());}
    @Override public Customer saveCustomer(IUnitOfWork u,Customer customer){EntityManager e=em(u);List<CustomerEntity> existing=e.createQuery("select c from CustomerEntity c where c.companyId=:companyId and c.code=:code",CustomerEntity.class).setParameter("companyId",customer.companyId()).setParameter("code",customer.code()).setMaxResults(1).getResultList();CustomerEntity x;if(customer.id()==null){if(!existing.isEmpty())throw new com.wms.business.errors.ConflictException("Customer code already exists");x=new CustomerEntity(customer.companyId(),customer.code(),customer.name(),customer.email(),customer.phone());e.persist(x);}else{x=e.find(CustomerEntity.class,customer.id());if(x==null)throw new NotFoundException("Customer not found");if(x.getVersion()!=customer.version())throw new ConcurrencyException("Customer changed concurrently");x.setCode(customer.code());x.setName(customer.name());x.setEmail(customer.email());x.setPhone(customer.phone());x.setActive(customer.active());}e.flush();return new Customer(x.getId(),x.getCompanyId(),x.getCode(),x.getName(),x.getEmail(),x.getPhone(),x.isActive(),x.getVersion());}
    @Override public Optional<Supplier> findSupplier(IUnitOfWork u,long id){SupplierEntity x=em(u).find(SupplierEntity.class,id);return Optional.ofNullable(x).map(e->new Supplier(e.getId(),e.getCompanyId(),e.getCode(),e.getName(),e.getEmail(),e.getPhone(),e.isActive(),e.getVersion()));}
    @Override public Optional<Customer> findCustomer(IUnitOfWork u,long id){CustomerEntity x=em(u).find(CustomerEntity.class,id);return Optional.ofNullable(x).map(e->new Customer(e.getId(),e.getCompanyId(),e.getCode(),e.getName(),e.getEmail(),e.getPhone(),e.isActive(),e.getVersion()));}
    @Override public List<Supplier> suppliers(IUnitOfWork u,long companyId){return em(u).createQuery("select s from SupplierEntity s where s.companyId=:companyId order by s.name",SupplierEntity.class).setParameter("companyId",companyId).getResultList().stream().map(x->new Supplier(x.getId(),x.getCompanyId(),x.getCode(),x.getName(),x.getEmail(),x.getPhone(),x.isActive(),x.getVersion())).toList();}
    @Override public List<Customer> customers(IUnitOfWork u,long companyId){return em(u).createQuery("select c from CustomerEntity c where c.companyId=:companyId order by c.name",CustomerEntity.class).setParameter("companyId",companyId).getResultList().stream().map(x->new Customer(x.getId(),x.getCompanyId(),x.getCode(),x.getName(),x.getEmail(),x.getPhone(),x.isActive(),x.getVersion())).toList();}
}

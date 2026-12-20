# Inventory and warehouse management system

## Objective

Build a full-stack business application for managing products, warehouses, stock and related purchasing and sales workflows. Prioritize correctness, maintainability and efficient daily operations. Java/Spring Boot backend and React/JavaScript frontend; Modular Layered Architecture, not microservices. See the architecture and frontend documents for binding implementation constraints.

## Approved application model

The application supports multiple ordinary `Company` business entities in one database. Companies own warehouses and company-operational resources through standard domain relationships. This is not a multi-tenant architecture: there is no tenant identifier, tenant resolution, tenant context propagation, tenant-specific schema or implicit tenant repository filtering.

Company-specific visibility and access are implemented through authorization and business rules. A `CompanyId` foreign key is permitted only where it represents a legitimate ownership relationship. It must not be added to every entity.

### Ownership policy

- A warehouse is owned by a company through a direct relationship.
- Suppliers and customers are company-operational resources and are owned by a company unless a later approved requirement establishes a genuinely shared or cross-company relationship.
- Purchase orders, goods receipts, sales orders, dispatches, reservations and returns belong to the company through their operational parent relationships.
- Stock levels and stock movements derive company ownership through warehouses or other actual operational relationships. A redundant CompanyId must not be introduced unless detailed business rules require it.
- Products, variants and categories are initially shared catalog masters. They are not automatically assigned CompanyId values.
- Units of measurement are initially shared catalog data.
- Product visibility or company-specific product participation must be modeled explicitly if future requirements require it; no speculative company-product abstraction is authorized in Phase 1 or 2 until that need is approved.

Cross-company transfers, purchases, sales and reporting are authorized only through explicit business operations and authorization policies. They must not be implemented as implicit repository filtering or automatic company switching.

## Proposed functional scope

The following is the working product scope, not a finalized set of business rules or acceptance criteria. Confirm detailed workflows before implementing them.

| Area | Capabilities |
|---|---|
| Catalog | Products, categories, SKU, barcodes, variants |
| Warehouses | Warehouse records and stock by warehouse |
| Inventory | Stock levels, movement history, adjustments, transfers, low-stock alerts |
| Purchasing | Suppliers, purchase orders, goods receipts |
| Sales | Customers, sales orders, reservations, dispatches, returns |
| Reporting | Inventory and movement reports, dashboard metrics |
| Administration | Users, roles, permissions, company settings and potential multi-company isolation |

Candidate domain concepts: Product, Category, ProductVariant, Warehouse, StockLevel, StockMovement, StockAdjustment, StockTransfer, Supplier, PurchaseOrder, PurchaseOrderLine, GoodsReceipt, Customer, SalesOrder, SalesOrderLine, Reservation, Dispatch, Return, Company, User, Role and Permission. These are conceptual names, not an approved schema.

## Correctness expectations

BusinessLayer is authoritative for stock changes, validation, authorization-related business policies and workflow transitions. Preserve inventory consistency and auditability; define atomicity, uniqueness and concurrency guarantees independent of storage provider. Do not assume negative stock, reservation, costing, cancellation, return or transfer policies without approval. API must enforce access independently of UI visibility.

## Approved Phase 2 plan

Phase 2 is divided into the following subphases:

1. **Phase 2.1: Company and identity management**
   - Company CRUD, activation and deactivation.
   - Application-wide user CRUD, activation and deactivation.
   - Secure authentication, logout and password management.
   - Role-based authorization and company memberships.
   - Secure initial administrator provisioning.
   - Membership and company-permission management.

2. **Phase 2.2: Catalog reference data**
   - Shared categories and units of measurement.
   - Shared catalog reference-data administration.

3. **Phase 2.3: Product management**
   - Shared products and approved product attributes.
   - Product search, pagination and lifecycle management.

4. **Phase 2.4: Integration, verification and acceptance**
   - End-to-end identity and company workflow verification.
   - Integration tests, security tests and acceptance verification.

Warehouse management, inventory, purchasing, sales and operational reporting are implemented in the autonomous portfolio scope. Product variants, unit conversions and complex approval workflows remain excluded.

This sequence is proposed, not a commitment to implement all features in the first release.

## Autonomous completion authorization

The project owner has authorized autonomous implementation of the remaining modules after Phase 2.1. This authorization covers catalog, warehouses, inventory, purchasing, sales, dashboard/reporting and portfolio demonstration data.

Current development order:

1. Product catalog: categories, units and products.
2. Warehouse and storage locations.
3. Inventory and movements.
4. Purchasing.
5. Sales.
6. Dashboard and reports.
7. Demonstration data and final verification.

Warehouse, inventory, purchasing, sales and reporting are outside earlier subphases but are authorized only in this dependency order.

## Approved foundation decisions

The project uses Java 25 LTS, Maven, Spring Boot 4.x, PostgreSQL, JPA/Hibernate and Flyway. Versions are selected from mutually compatible stable dependency baselines and are documented in the implementation status and README.

## Pending decisions

Confirm MVP boundaries, entity schema and relationships, SKU uniqueness and sharing rules, units and quantities, inventory costing, stock reservation and concurrency rules, transfer lifecycle, receipt/dispatch/return rules, audit requirements, company membership, roles and permissions, API contracts and deployment. Phase 2.1 authentication and authorization behavior is implemented; production deployment hardening remains pending. Company ownership and cross-company operations must be specified by approved domain rules before implementation. Do not implement alternative storage providers until required.

## Project documentation deliverable

Maintain a root README.md as a living, human-facing project guide under the mandatory rules in AGENTS.md. Include the project purpose, implemented scope, architecture and links to requirements, prerequisites, installation, configuration, local execution, testing, production build and deployment instructions. Distinguish planned capabilities from implemented ones. Create or update the README during the approved foundation phase and keep it current throughout subsequent phases. Deployment target and operational decisions remain pending until approved; do not fabricate instructions.

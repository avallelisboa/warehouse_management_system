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

The following scope is implemented under the owner's autonomous completion authorization. Routine workflow decisions are delegated to the AI; the release exclusions and approved policies below take precedence over earlier proposed capabilities.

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

BusinessLayer is authoritative for stock changes, validation, authorization-related business policies and workflow transitions. Preserve inventory consistency and auditability; define atomicity, uniqueness and concurrency guarantees independent of storage provider. API must enforce access independently of UI visibility. Routine policy decisions are delegated under the following approved release rules.

## Approved portfolio release policies

- System administrators access all companies. Ordinary users require an active company membership and applicable permissions; the backend validates ownership on operational requests.
- Shared catalog is application-wide; modifications are restricted to system administrators.
- OWNER and ADMIN manage company resources and operations; MEMBER performs purchasing, sales and stock operations; VIEWER is read-only. System administrators manage users and memberships.
- Transfers are immediate, atomic and restricted to locations of the same company. Cross-company transfers and advanced cross-company workflows are excluded.
- Company reporting is available to authorized members; all-company reporting is restricted to system administrators.
- Reservations and returns are deferred. Dispatch validates available stock atomically; negative stock is prohibited.
- Partial receipts and dispatches are supported. Fulfillment requires the displayed order version; stale/replayed requests fail without additional stock updates. Orders start as drafts, may be confirmed, and may be fulfilled directly; cancellation is allowed only before any fulfillment.
- Inventory changes, movements and fulfillment commit together. Quantities respect product unit precision (up to six decimal places). Cost valuation is excluded.
- The AI may resolve remaining routine functional and technical decisions autonomously, document them briefly and continue without intermediate approvals.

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

The owner requested a beginner-friendly local demonstration setup with public demo credentials included in Docker Compose. Compose runs PostgreSQL, the backend and the existing Vite frontend together; no host Java/Node installation or manual credential exports are needed for this workflow. Initial password change and existing-account preservation still apply. This local demo does not establish a production deployment target.

## Pending decisions

Routine functional policies and API contracts are delegated to the AI under the approved release rules. Production deployment target, secrets and production hardening remain pending; alternative storage providers are excluded until required. Explicit architecture requirements remain binding.

## Project documentation deliverable

Maintain a root README.md as a living, human-facing project guide under the mandatory rules in AGENTS.md. Include the project purpose, implemented scope, architecture and links to requirements, prerequisites, installation, configuration, local execution, testing, production build and deployment instructions. Distinguish planned capabilities from implemented ones. Create or update the README during the approved foundation phase and keep it current throughout subsequent phases. Deployment target and operational decisions remain pending until approved; do not fabricate instructions.

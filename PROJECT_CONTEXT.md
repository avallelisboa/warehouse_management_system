# Inventory and warehouse management system

## Objective

Build a full-stack business application for managing products, warehouses, stock and related purchasing and sales workflows. Prioritize correctness, maintainability and efficient daily operations. Java/Spring Boot backend and React/JavaScript frontend; Modular Layered Architecture, not microservices. See the architecture and frontend documents for binding implementation constraints.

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

## Suggested delivery sequence

1. Foundation: repository, architecture, configuration, factories, application shell and testing setup.
2. Catalog and warehouses, then inventory levels and movement workflows.
3. Purchasing and sales workflows.
4. Reporting, alerts and advanced administration.
5. Production hardening, security, performance and deployment.

This sequence is proposed, not a commitment to implement all features in the first release.

## Approved foundation decisions

The project uses Java 25 LTS, Maven, Spring Boot 4.x, PostgreSQL, JPA/Hibernate and Flyway. Versions are selected from mutually compatible stable dependency baselines and are documented in the implementation status and README.

## Pending decisions

Confirm MVP boundaries, entity schema, SKU uniqueness, units and quantities, inventory costing, stock reservation and concurrency rules, transfer lifecycle, receipt/dispatch/return rules, audit requirements, company isolation, roles and permissions, authentication, API contracts and deployment. Do not implement alternative storage providers until required.

## Project documentation deliverable

Maintain a root README.md as a living, human-facing project guide under the mandatory rules in AGENTS.md. Include the project purpose, implemented scope, architecture and links to requirements, prerequisites, installation, configuration, local execution, testing, production build and deployment instructions. Distinguish planned capabilities from implemented ones. Create or update the README during the approved foundation phase and keep it current throughout subsequent phases. Deployment target and operational decisions remain pending until approved; do not fabricate instructions.

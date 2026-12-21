# Frontend requirements

## Approved stack

JavaScript ES modules (.js and .jsx), React, Vite, Redux Toolkit, RTK Query, React Router, Material UI and Material UI Icons, Sass/SCSS, custom React hooks, React Hook Form, Zod, @hookform/resolvers, Vitest, React Testing Library and ESLint. No TypeScript. Prefer free/community MUI features; paid dependencies require approval. Exact versions remain pending.

Playwright is a development-only browser acceptance tool selected under the delegated verification decisions. Browser tests run the real React UI, REST API and disposable PostgreSQL database without mocking application layers.

## Responsibilities

React components render UI and handle interactions. Extract reusable UI logic into custom hooks; pure utilities remain ordinary JavaScript functions. Use local React state for local interactions, Redux Toolkit for shared client state (authentication context, permissions, selected company/warehouse, preferences, cross-screen drafts), RTK Query for server state, caching, requests and invalidation. Do not duplicate server data in slices. Organize slices and endpoints by functional module; prefer a shared base API with injected endpoints for the same backend. Keep Redux state serializable and reducers pure. Clear user-specific state and relevant caches on logout or company changes. Avoid persisting sensitive information unnecessarily.

React Hook Form manages forms; Zod validates schemas through the resolver. Frontend validation improves usability but never replaces authoritative backend validation or authorization. React communicates directly with REST API via RTK Query; no frontend abstract factories, DI containers, interchangeable implementations or additional architectural layers. PresentationLayer is concrete and never mocked.

## Styling

Use Material UI for standard controls and accessibility foundations, Sass for application-specific layouts and styles. Use SCSS Modules for component-specific styles, shared SCSS variables/mixins and @use/@forward. Use MUI ThemeProvider and centralized component overrides; share design tokens with Sass through CSS custom properties where appropriate. Avoid duplicated tokens, generated MUI class selectors, excessive nesting, unnecessary !important, inline styling and extensive sx usage. Build custom components only when justified; avoid redundant wrappers.

## Approved visual direction and navigation

Professional ERP-style interface, collapsible sidebar, persistent header, breadcrumbs, main content area, consistent feedback. Separate authentication layout. Header contains account, notifications and company/warehouse selection where appropriate. Company and warehouse selection are ordinary shared client state; they must not implement tenant context, tenant resolution or implicit server-side tenancy.

The frontend must support explicit company-owned resource views and authorized cross-company operations without hiding or automatically filtering server data by a tenant mechanism.
**Ideally three primary navigation options; never more than five.** Group related options into meaningful subcategories; apply the same principle to secondary navigation. Prefer no more than three navigation levels. Highlight active page and ancestors, collapse groups, filter by permissions, and keep account/logout/notifications separate. Do not create a primary navigation entry for every new feature. Actions such as create, edit, delete, import, export, receive or dispatch belong in relevant page contexts rather than sidebar entries.

Approved hierarchy:

- Overview
  - Dashboard
  - Reports: Inventory reports, Movement reports
- Operations
  - Inventory: Stock levels, Stock movements, Stock adjustments, Stock transfers
  - Purchasing: Purchase orders, Goods receipts
  - Sales: Sales orders, Dispatches (returns deferred)
- Management
  - Catalog: Products, Categories
  - Resources: Warehouses, Suppliers, Customers
  - Administration: Users, Roles and permissions, Company settings

## Reusable UI and screens

Build shared components progressively: ApplicationLayout, Sidebar, Header, PageHeader, DataTable, SearchBar, FilterPanel, ConfirmationDialog, LoadingIndicator, EmptyState, ErrorState, StatusIndicator, NotificationContainer and PermissionGuard. These names are proposals, not a mandate to build unused abstractions. Shared hooks may include usePagination, useSorting, useDebounce, useDisclosure and permission/notification hooks. Keep module-specific hooks within their module until genuinely reusable.

Data tables should support server-side pagination, sorting, filtering and search, configurable actions, loading/empty/error states, and selection/export where required. Preserve filters across navigation where appropriate; avoid fetching entire large datasets to filter locally. Dashboard may show stock KPIs, movements, warehouse summaries and recent activity. Product, warehouse, purchasing, sales and administration screens follow the functional scope in PROJECT_CONTEXT.md; detailed workflows remain pending.

## Proposed source organization

```text
PresentationLayer/
  public/
  src/
    app/                 # store.js, router.jsx, providers
    layouts/
    modules/             # authentication, dashboard, products, categories,
                         # warehouses, inventory, purchasing, sales,
                         # suppliers, customers, reports, administration
      products/
        components/
        pages/
        hooks/
        productsApi.js
    shared/
      api/               # baseApi.js
      components/
      hooks/
      utilities/
    styles/              # abstracts, base, main.scss
    theme/
    App.jsx
    main.jsx
  package.json
  vite.config.js
  index.html
```

Follow AGENTS.md engineering principles. Test real React components, hooks and state implementations using Vitest and React Testing Library; do not substitute mock PresentationLayer or API implementations. Coordinate integration test setup with backend architecture; exact test transport strategy remains pending.

## Approved foundation

Phase 1 includes the React application shell, approved routing, Redux Toolkit, RTK Query, MUI theme infrastructure and the three-primary-navigation hierarchy. Navigation destinations may use clearly identified placeholders until approved domain functionality exists.

## Phase 2.1 application-model planning

Phase 2.1 adds authenticated company, user and membership management. Management navigation remains within the existing Administration group. The interface must expose only authorized actions and must treat backend authorization as authoritative.

The authentication strategy will use secure server-side sessions with CSRF protection. Frontend permissions are presentation-only and must be backed by server authorization.

Shared catalog data, company-owned resources and cross-company operations must be organized as ordinary functional modules. The frontend must not create tenant-specific state, routes or API abstractions.

Catalog placeholders initially represent shared products, categories and units of measurement. Company, warehouse, supplier, customer and operational screens are introduced as approved vertical slices.

## Pending decisions

Routine screen, accessibility, responsive-layout and API decisions are delegated to the AI. Use an English, light-theme, responsive portfolio UI with accessible labeled controls, consistent errors and confirmations. Authentication uses the approved server-session strategy. Reservations, returns, advanced cross-company workflows and speculative preference/i18n systems are deferred. Explicit architecture and stack requirements remain unchanged.

## Frontend operational documentation

Keep the root README.md synchronized with frontend changes according to AGENTS.md. Document actual Node.js/package-manager prerequisites, dependency installation, Vite development startup, API base URL and environment configuration, local frontend URL, lint/test/build commands, production build output and approved hosting/deployment procedure (including React Router fallback and API connectivity where applicable). Explain how frontend and backend run together locally. Use safe example values and identify pending or unverified steps. Never expose secrets in frontend configuration or documentation.

# Agent instructions

Read PROJECT_CONTEXT.md, BACKEND_ARCHITECTURE.md and FRONTEND_REQUIREMENTS.md before planning or modifying code.

The application supports multiple ordinary Company domain entities in one database. It must not introduce multi-tenancy, tenant identifiers, tenant resolution, tenant contexts, tenant-specific schemas or implicit tenant repository filtering. Company ownership and access must be expressed through domain relationships and business/authorization rules. These documents define the approved Modular Layered Architecture and project scope. Do not introduce microservices, additional architectural layers, TypeScript, or framework-driven implementation selection. The owner delegates routine functional and technical decisions to the AI: choose the simplest coherent solution, document significant decisions and continue. Ask only before changing explicit architectural requirements or when an essential external blocker prevents progress.

## Autonomous implementation authorization

The project owner has authorized autonomous completion of remaining functional phases after Phase 2.1, subject to the approved architecture and scope limitations. Do not stop between routine modules, request approval for routine decisions or implement excluded speculative functionality. Stop only for an essential external blocker or a change to an explicitly approved architectural requirement.

## Mandatory engineering discipline

Apply Robert C. Martin's Clean Code, The Clean Coder and Clean Architecture to production code and tests, frontend and backend. Follow SOLID:

- SRP: one cohesive responsibility and reason to change per unit.
- OCP: extend behavior without unnecessary changes to existing implementations.
- LSP: interchangeable implementations preserve behavioral contracts.
- ISP: focused interfaces, no unnecessary consumer dependencies.
- DIP: respect approved dependency boundaries and abstractions; do not introduce interfaces in concrete layers merely to satisfy a generic interpretation.

Use DRY, KISS, YAGNI, separation of concerns, high cohesion, low coupling and composition over inheritance where appropriate. Use established design patterns when justified; Abstract Factory and constructor dependency injection are mandatory as specified in the backend document. Avoid speculative abstractions, unnecessary dependencies, duplicated logic, magic values, oversized functions and unrelated refactoring. Use meaningful names, explicit error handling, readable code and comments explaining non-obvious intent. Leave modified code cleaner than before.

## Professional conduct (The Clean Coder)

Own correctness and maintainability. Do not knowingly ship defective or incomplete work. Write and execute appropriate automated tests; use test-first development where practical. Never claim tests passed without running them. Report actual commands, results, blockers, limitations and assumptions. Communicate risks early; do not sacrifice quality for speed or silently incur technical debt. Keep changes focused and reviewable. Do not expose secrets or commit credentials.

## Workflow

1. Inspect existing repository and read all four documents.
2. Summarize requirements and proceed incrementally under the owner's autonomous completion authorization; no intermediate functional-policy approvals are required.
3. For each approved task, inspect affected code, implement the smallest cohesive change, test and review it against these documents.
4. Review and update README.md as part of the same change whenever documentation is affected. Update the requirements documents when an approved decision changes.
5. Report changes, verification, documentation updates and outstanding issues.

Only ServiceLayer and DataAccessLayer may have interchangeable implementations or mocks. PresentationLayer, API and BusinessLayer remain concrete and are exercised as real implementations in their tests. Do not mock them to bypass behavior. See backend and frontend documents for details.

## Mandatory README.md maintenance (definition of done)

Create README.md at the repository root during the approved foundation phase if absent; otherwise preserve and update it. It is the human-facing entry point for the project, not a replacement for the binding requirements documents. Review it for accuracy in every task and update affected sections in the same change as the implementation. A task that changes documented behavior or operational procedures is not complete until the README is synchronized.

The README must cover:

- Project purpose, implemented features, architecture, technology stack, repository structure and links to the four requirements documents.
- Installation: supported prerequisites and versions, dependency installation, configuration files and environment variables (required/optional, purpose and safe example values), database setup and migrations, and any approved seed/setup steps.
- Local development: exact commands and working directories to start the backend and frontend, required services, ports/URLs, and how to stop or restart them where relevant.
- Verification: commands to build, lint and run automated tests, with prerequisites and test database setup where applicable.
- Deployment: approved target and prerequisites, production build artifacts, configuration and secret injection, database migration procedure, deployment/start commands, health verification, and rollback/backup guidance where supported.
- Troubleshooting, known limitations and pending setup or deployment decisions.

Use actual repository scripts and configuration as the source for commands. Verify instructions against the implementation and execute safe local checks where feasible; distinguish verified from unverified steps. Never claim a deployment or command succeeded without evidence. Never publish real secrets, credentials or sensitive environment values. Use placeholders and documented example configuration. Do not invent infrastructure, deployment targets, commands or supported features; mark undecided or unimplemented items as pending and request approval where required. Documentation does not authorize deployment or infrastructure changes. Keep detailed supporting documentation linked from README.md if it grows too large, while retaining clear installation, local execution and deployment entry points in the README itself.

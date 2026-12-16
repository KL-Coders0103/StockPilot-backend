# StockPilot — Backend

> Multi-tenant SaaS backend for small and medium retailers: inventory, purchasing, POS sales, payments, subscriptions, GST/e-invoicing, loyalty, multi-currency, accounting integrations and an AI assistant.

**Product-level documentation** (overview, releases, roles, business rules, design system) is maintained in the [StockPilot documentation set](#documentation-index). This README covers the **backend repository** — setup, architecture, modules, API, and contribution workflow.

---

## Table of Contents

1. Backend Overview
2. Tech Stack
3. Architecture
4. Repository Structure
5. Prerequisites
6. Local Setup
7. Database & Migrations
8. Running the Application
9. API Documentation
10. Authentication & RBAC
11. Modules & Endpoints
12. Environment Variables
13. Testing
14. Git Workflow
15. Documentation Index
16. Contributing
17. Quick Reference

---

## 1. Backend Overview

The backend is a **Spring Boot modular monolith** that exposes a REST API for the StockPilot platform. It handles:

- Authentication and RBAC (business members + portal principals)
- Multi-tenant data isolation (tenant context resolved server-side)
- Business operations: branches, employees, products, categories, units
- Inventory, batches, suppliers, purchase orders, sales, payments
- Subscriptions, billing, GST/e-invoicing, currency, accounting integrations
- Loyalty, notifications, analytics, audit logs
- AI assistant (tenant-scoped, tool-call allow-listed)

**Architecture:** Layered modular monolith — all modules run in one Spring Boot deployment with clear package boundaries. Do not split into microservices.

**For product overview, target customers, release scope, user roles, business rules and design system**, see the product-level README and documentation index in section 15.

---

## 2. Tech Stack

| Layer | Technology | Purpose |
| --- | --- | --- |
| Language | Java 17 | Backend runtime |
| Framework | Spring Boot 4.x | REST API, security, validation, scheduling |
| Security | Spring Security + JWT | Authentication and authorization |
| Persistence | Hibernate / Spring Data JPA | ORM and repository access |
| Database | PostgreSQL 15+ | Relational source of truth |
| Migrations | Flyway | Versioned schema changes |
| API Docs | OpenAPI / Swagger | Contract documentation |
| Build | Maven | Dependency management and build |
| Containers | Docker | Reproducible deployment |
| Cache | Redis (optional) | Justified high-value cache use cases |
| File Storage | S3-compatible object storage | Product images, supplier invoices |
| Secrets | Secrets store (Vault / AWS Secrets Manager) | Provider credentials |
| Testing | JUnit 5, Mockito, Spring Boot Test, Testcontainers | Unit and integration tests |

**External providers** (all behind adapter interfaces):

| Integration | Adapter Interface | Default Provider(s) |
| --- | --- | --- |
| Payments | PaymentGatewayAdapter | Razorpay, Stripe |
| Accounting | AccountingProviderAdapter | TBD |
| GST / E-invoice | GstEInvoiceAdapter | GSTN / IRP |
| FX rates | FxRateProvider | TBD |
| AI model | AiChatProvider | TBD |
| Email | EmailProvider | TBD |

Exact dependency versions are pinned in `pom.xml` and recorded in `TECH_STACK.md`.

---

## 3. Architecture

StockPilot uses a **layered modular monolith** — all backend modules run in one Spring Boot deployment while retaining clear business responsibilities and package boundaries.

### High-Level Architecture

Clients (React SPA — role-aware portals)
        |
        v
Spring Boot REST API
        |
        +-- Security (JWT / RBAC / Tenant & Portal Context)
        +-- Domain Modules
        +-- Provider Adapters
        |
        v
PostgreSQL  |  Redis (optional)  |  S3-compatible storage  |  Scheduler/Worker
        |
        v
External Providers (Payment, GST, Accounting, AI, FX, Email)

### Layer Responsibilities

| Layer | Responsibility |
| --- | --- |
| Controller | HTTP concerns and request/response mapping |
| Security | Authentication, authorization, tenant and portal context |
| Validation | Request and business input validation |
| Application Service | Use-case orchestration and transaction boundaries |
| Domain | Business rules and state transitions |
| Adapter | Provider integration behind interfaces |
| Repository | Database access |
| Database | Persistent relational records and constraints |

### Module Dependency Rules

- Purchase and Sales call the Inventory module's public application service.
- Purchase/Sales must not independently update inventory tables.
- Sales calls Loyalty and Tax through their public application services within the same transaction.
- Sales and Billing call Payment through its public application service; Payment never calls Sales or Billing.
- Payment, Tax, Accounting and AI integrations depend on adapter interfaces, not on provider code.
- Shared security, audit and error handling belong in common infrastructure.
- Avoid cross-module repository access.
- Portal modules (supplierportal, customerportal) call the owning business modules' public services, not their repositories.

---

## 4. Repository Structure

stockpilot-backend/
├── src/
│   ├── main/
│   │   ├── java/com/stockpilot/
│   │   │   ├── StockPilotApplication.java
│   │   │   ├── config/
│   │   │   ├── common/
│   │   │   │   ├── exception/
│   │   │   │   ├── response/
│   │   │   │   ├── pagination/
│   │   │   │   ├── security/
│   │   │   │   └── controller/
│   │   │   ├── auth/
│   │   │   ├── user/
│   │   │   ├── business/
│   │   │   ├── branch/
│   │   │   ├── employee/
│   │   │   ├── product/
│   │   │   ├── category/
│   │   │   ├── unit/
│   │   │   ├── supplier/
│   │   │   ├── inventory/
│   │   │   ├── batch/
│   │   │   ├── purchase/
│   │   │   ├── sales/
│   │   │   ├── payment/
│   │   │   ├── customer/
│   │   │   ├── loyalty/
│   │   │   ├── expense/
│   │   │   ├── tax/
│   │   │   ├── currency/
│   │   │   ├── notification/
│   │   │   ├── analytics/
│   │   │   ├── audit/
│   │   │   ├── subscription/
│   │   │   ├── billing/
│   │   │   ├── accounting/
│   │   │   ├── ai/
│   │   │   ├── supplierportal/
│   │   │   └── customerportal/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       └── db/migration/
│   └── test/
├── pom.xml
├── Dockerfile
├── .gitignore
├── .env.example
└── README.md

### Standard Backend Feature Structure

product/
├── controller/
├── service/
├── repository/
├── entity/
├── dto/
│   ├── request/
│   └── response/
├── mapper/
├── enums/
└── exception/

- Controllers handle HTTP concerns only.
- Services contain business logic and transaction boundaries.
- Repositories encapsulate database access.
- DTOs are separate from JPA entities.
- Use constructor injection.
- Avoid cross-module repository access; call public application services instead.
- Flyway is the schema-change source of truth.
- External providers are isolated in adapter packages (e.g. payment/adapter/razorpay, payment/adapter/stripe, accounting/adapter/*, ai/adapter/*) behind interfaces.

---

## 5. Prerequisites

| Tool | Version | Purpose |
| --- | --- | --- |
| Java JDK | 17 | Runtime and compilation |
| Maven | 3.9+ | Build and dependency management |
| PostgreSQL | 15+ | Database |
| Git | Latest | Version control |
| Eclipse IDE | Latest (Enterprise Java) | Development IDE |
| Lombok | Latest | Boilerplate reduction (Eclipse plugin) |

Verify installation:

java -version          # Java 17+
mvn -version           # Maven 3.9+
psql --version         # PostgreSQL 15+
git --version

---

## 6. Local Setup

### 6.1 Clone the repository

git clone https://github.com/<your-org>/stockpilot-backend.git
cd stockpilot-backend

### 6.2 Create the database

psql -U postgres -c "CREATE DATABASE stockpilot_db;"

Or with Docker:

docker run --name sp-pg -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=stockpilot_db -p 5432:5432 -d postgres:16

### 6.3 Configure application.yml

Path: src/main/resources/application.yml

spring:
  application:
    name: stockpilot-backend
  datasource:
    url: jdbc:postgresql://localhost:5432/stockpilot_db
    username: postgres
    password: <your-postgres-password>
  jpa:
    hibernate:
      ddl-auto: update
    open-in-view: false
    show-sql: true
  flyway:
    enabled: true
    locations: classpath:db/migration
  jackson:
    default-property-inclusion: non_null

server:
  port: 8080

app:
  jwt:
    secret: change-this-to-a-very-long-random-256-bit-secret-key-for-dev-only
    access-expiry: 900000
    refresh-expiry: 604800000
    portal-expiry: 86400000
    issuer: stockpilot
    business-audience: stockpilot-business
    portal-audience: stockpilot-portal

Note: password apna PostgreSQL password daalo. Har developer ka apna local application.yml hota hai (Git mein commit nahi hota).

### 6.4 Install Lombok (Eclipse)

1. Download lombok.jar from projectlombok.org/download
2. Run in CMD: java -jar lombok.jar
3. Click Specify location -> select your Eclipse's eclipse.ini
4. Click Install / Update -> restart Eclipse

### 6.5 Import project in Eclipse

1. Eclipse -> File -> Import -> Maven -> Existing Maven Projects
2. Select the stockpilot-backend folder (where pom.xml is)
3. Finish -> wait for Maven dependencies to download
4. Right-click project -> Maven -> Update Project (Alt+F5) -> check "Force Update" -> OK

### 6.6 Enable annotation processing (Eclipse)

1. Window -> Preferences -> Java -> Compiler -> Annotation Processing
2. Check Enable annotation processing
3. Check Obtain processors from project classpath
4. Apply & Close

---

## 7. Database & Migrations

Flyway is the schema-change source of truth. Migrations live in:

src/main/resources/db/migration/

### Migration files

| Version | File | Purpose |
| --- | --- | --- |
| V1 | V1__auth_and_rbac.sql | users, businesses, business_members, refresh_tokens, portal users |
| V2 | V2__password_reset_tokens.sql | password_reset_tokens |
| V3 | V3__branches.sql | branches |
| V4 | V4__employees.sql | employee_branches |
| V5 | V5__products_categories_units.sql | categories, units, products |
| V6+ | (upcoming) | inventory, batches, suppliers, purchases, sales, payments, etc. |

### Migration rules

- Never edit an already-applied migration — add a forward migration.
- Test migrations from an empty database and from the previous release.
- Include indexes, constraints, foreign keys and tenant-scope checks in migrations.
- Production migration must be reviewed and backed up before deployment.

Flyway runs automatically on application startup.

---

## 8. Running the Application

### From Eclipse

1. Open StockPilotBackendApplication.java
2. Right-click -> Run As -> Spring Boot App (or Java Application)
3. Console should show:
   Flyway Community Edition ... Migrating schema "public" to version "5 - products categories units"
   Successfully applied 5 migrations to schema "public"
   Tomcat started on port 8080
   Started StockPilotBackendApplication

### From terminal

mvn clean spring-boot:run

### Verify startup

- Backend: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html

---

## 9. API Documentation

Swagger/OpenAPI is the API source of truth for frontend/backend integration.

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

Keep DTO validation, OpenAPI schemas and actual endpoint behavior synchronized. Do not invent endpoints in frontend code without adding them to the contract.

### Response envelope

All endpoints return a consistent envelope:

{
  "success": true,
  "message": "Product created successfully",
  "data": { ... }
}

List responses include pagination metadata:

{
  "success": true,
  "message": "Products retrieved successfully",
  "data": [],
  "meta": {
    "page": 0,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0
  }
}

### Error envelope

{
  "success": false,
  "code": "VALIDATION_ERROR",
  "message": "Validation failed",
  "fieldErrors": {
    "email": "must be a well-formed email address"
  }
}

### HTTP status codes

| Code | Meaning |
| --- | --- |
| 200 | Successful request |
| 201 | Resource created |
| 204 | Successful request without body |
| 400 | Validation error |
| 401 | Unauthorized |
| 402 | Payment required |
| 403 | Forbidden |
| 404 | Resource not found |
| 409 | Business conflict |
| 422 | Invalid business operation |
| 429 | Rate limit exceeded |
| 500 | Internal server error |

### Idempotency

Retryable operations accept Idempotency-Key: <uuid> on the request. Required on: POST /sales, POST /sales/{id}/payments, POST /payments/gateway/initiate, POST /purchase-orders/{id}/receive, POST /purchase-returns, POST /subscriptions/{id}/charge, and all accounting export endpoints.

### Webhook endpoints

Provider callback endpoints (POST /payments/webhooks/{provider}, POST /gst/e-invoice/webhook, POST /accounting/webhook) do not use the standard envelope; they verify provider signatures and return 200 OK on successful processing, otherwise a retryable error.

---

## 10. Authentication & RBAC

### Authentication flow

1. POST /api/v1/auth/register — register business owner
2. POST /api/v1/auth/login — login, returns accessToken + refreshToken
3. POST /api/v1/auth/refresh — get new access token
4. POST /api/v1/auth/logout — revoke refresh token
5. POST /api/v1/auth/forgot-password — request password reset
6. POST /api/v1/auth/reset-password — reset password

### JWT token structure

Business member token:
{
  "sub": "userId",
  "businessId": "uuid",
  "role": "OWNER",
  "type": "BUSINESS_MEMBER",
  "aud": "stockpilot-business"
}

Portal principal token:
{
  "sub": "portalUserId",
  "businessId": "uuid",
  "supplierId": "uuid" (or customerId),
  "type": "SUPPLIER_PORTAL" (or "CUSTOMER_PORTAL"),
  "aud": "stockpilot-portal"
}

### Roles

| Role | Scope | Description |
| --- | --- | --- |
| SUPER_ADMIN | Platform | Platform businesses, plans, billing, support |
| OWNER | Business | Full business operations |
| MANAGER | Business | Branch operations, purchasing, reports |
| INVENTORY_STAFF | Business | Stock receiving, counts, batches |
| CASHIER | Business | POS billing, sales history, returns |
| SUPPLIER_PORTAL | Portal | Assigned POs, invoice upload |
| CUSTOMER_PORTAL | Portal | Own orders, invoices, loyalty |

### RBAC rules

- Backend permission checks for every protected operation — never rely on UI hiding.
- Tenant context resolved server-side from authenticated membership.
- Never trust business_id supplied by browser as proof of access.
- Portal principals are scoped to (business_id, supplier_id) or (business_id, customer_id).
- Portal tokens cannot be used on business-member endpoints and vice versa.
- A cashier cannot access owner-only employee administration or reports.
- User cannot change their own role through request tampering.

### Seed test users (dev only)

After registering an owner and getting a businessId:

POST /api/v1/dev/seed-users
Body: { "businessId": "<businessId>" }

POST /api/v1/dev/seed-portal-users
Body: { "businessId": "<businessId>" }

Default password: password123 (for all seeded users)

---

## 11. Modules & Endpoints

### Completed modules

| Module | Status | Key Endpoints |
| --- | --- | --- |
| Auth | Done | POST /auth/register, POST /auth/login, POST /auth/refresh, POST /auth/logout, POST /auth/forgot-password, POST /auth/reset-password |
| Business | Done | GET /businesses/current, PATCH /businesses/{id} |
| Branch | Done | GET /branches, POST /branches, PATCH /branches/{id}, PATCH /branches/{id}/status |
| Employee | Done | GET /employees, POST /employees, PATCH /employees/{id}, PATCH /employees/{id}/role, PATCH /employees/{id}/status |
| Portal Auth | Done | POST /supplier-portal/auth/login, POST /customer-portal/auth/login |
| Category | Done | GET /categories, POST /categories, PATCH /categories/{id} |
| Unit | Done | GET /units, POST /units, PATCH /units/{id} |
| Product | Done | GET /products, GET /products/{id}, POST /products, PATCH /products/{id}, DELETE /products/{id}, GET /products/search, GET /products/barcode/{code} |

### Upcoming modules

| Module | Migration | Priority | Release |
| --- | --- | --- | --- |
| Inventory + StockMovement | V6 | P0 | R1 |
| Batch | V6 | P1 | R2 |
| Stock Count | V7 | P1 | R2 |
| Damaged Stock | V7 | P2 | R2 |
| Stock Transfer | V8 | P2 | R2 |
| Supplier | V8 | P1 | R1 |
| Purchase Order + Goods Receipt | V9 | P1 | R1 |
| Purchase Return | V9 | P2 | R2 |
| Sales + SaleItem + Payment | V10 | P0 | R1 |
| Sales Return | V11 | P2 | R2 |
| Customer | V12 | P1 | R1 |
| Loyalty | V12 | P2 | R2 |
| Payment (Gateway) | V13 | P1 | R2 |
| Expense | V14 | P1 | R1 |
| Notification | V14 | P1 | R1 |
| Analytics | V15 | P1 | R2 |
| Audit | V15 | P1 | R1 |
| Subscription + Billing | V16 | P2 | R3 |
| Tax/GST | V17 | P2 | R3 |
| Currency | V17 | P2 | R3 |
| Accounting | V18 | P2 | R3 |
| AI Assistant | V18 | P2 | R3 |

### Complete endpoint catalogue

See API_SPECIFICATION.md for the full endpoint catalogue (~150 endpoints) with request/response conventions, idempotency, and webhook semantics.

---

## 12. Environment Variables

Copy .env.example to .env and fill in your local values:

cp .env.example .env

### .env.example

DB_HOST=localhost
DB_PORT=5432
DB_NAME=stockpilot_db
DB_USER=postgres
DB_PASSWORD=your_password_here
JWT_SECRET=your_256_bit_secret_here_change_this_in_production
JWT_ACCESS_EXPIRY=900000
JWT_REFRESH_EXPIRY=604800000
JWT_PORTAL_EXPIRY=86400000

### Rules

- .env files are never committed (see .gitignore).
- Provider credentials (payment gateway, accounting, AI, GST) are stored in a secrets store (Vault, AWS Secrets Manager, or equivalent) and referenced from configuration by key name.
- Local development uses .env.example with placeholder values.
- CI injects secrets through the CI platform's secret store, not through repository files.

---

## 13. Testing

### Test stack

| Level | Tools | Focus |
| --- | --- | --- |
| Backend unit | JUnit 5, Mockito | Business rules, calculations, validation |
| Backend integration | Spring Boot Test, Testcontainers, WireMock | Database constraints, transactional stock updates, provider adapters |
| Frontend | Vitest, React Testing Library | Forms, routes, role-aware UI |
| E2E | Playwright | Login, receiving, POS sale, payments, portals, reports |
| Security | Automated + manual | Tenant isolation, RBAC, IDOR, portal scope |
| Contract | OpenAPI schema validation | API contract parity |

### Run tests

mvn clean verify          # All tests
mvn test                  # Unit tests only
mvn clean install -DskipTests   # Skip tests (fast build)

### Mandatory critical scenarios

- Product creation followed by stock receiving.
- Purchase order receiving updates inventory exactly once.
- Sale creation deducts correct product quantities.
- Failed transaction rolls back sale and stock changes.
- Two concurrent cashiers cannot sell the same final unit.
- A user from Business A cannot read or modify Business B records.
- A cashier cannot access owner-only reports or employee administration.
- Payment webhook with invalid signature is rejected; duplicate webhook is ignored.
- Supplier and customer portal principals cannot access other suppliers, other customers, or business-member endpoints.
- Revoked portal access fails immediately.
- Subscription billing is idempotent per (business_id, billing_period).
- GST IRN regeneration attempts are rejected.
- Currency mismatch between payment and sale is rejected.
- Accounting export retry does not duplicate journals.
- AI assistant cannot access another tenant's data or invoke non-allow-listed tools.

### Release gates

A release cannot proceed if:
- Any mandatory critical scenario fails.
- Cross-tenant access is possible.
- Portal principals can cross supplier/customer scope or call business-member endpoints.
- Sale/receipt can partially commit.
- Concurrent stock operations can oversell.
- A cashier can access owner-only functions.
- Payment webhook with invalid signature is accepted or a duplicate event is processed twice.
- Subscription billing produces duplicate invoices for the same period.
- GST IRN regeneration succeeds.
- FX rate history is mutated.
- Accounting export duplicates journals.
- AI assistant can access another tenant's data or invoke non-allow-listed tools.
- Flyway migration fails from clean database.
- Build/typecheck/lint/test commands fail.
- A critical/high security defect is unresolved.

---

## 14. Git Workflow

### Branch strategy

main          <- production-ready, protected
  ^
develop       <- integration branch, all features merge here
  ^
feature/*     <- individual features
bugfix/*      <- bug fixes
hotfix/*      <- production urgent fixes

### Rules

- main pe direct push nahi — PR (Pull Request) se merge.
- develop pe bhi PR se merge.
- Feature branches develop se banao aur develop mein merge karo.
- PR mein 1 reviewer zaroori.
- CI checks pass hone ke baad hi merge.

### Daily sync

git checkout develop
git pull origin develop
git checkout feature/your-branch
git merge develop
# resolve conflicts if any
git push origin feature/your-branch

### Conflict resolution

git status
# edit conflicting files
git add <resolved-file>
git commit -m "resolve: merge conflict with develop"
git push origin feature/your-branch

### Commit message conventions

- feat: ... — new feature
- fix: ... — bug fix
- chore: ... — maintenance
- docs: ... — documentation
- refactor: ... — code refactoring
- test: ... — tests

Example:
feat(product): add product, category, unit modules

- V5 migration: categories, units, products tables
- Category CRUD (list, get, create, update)
- Unit CRUD (list, create, update)
- Product CRUD (list, get, create, update, archive)
- Product search and barcode lookup
- RBAC: OWNER/MANAGER create/update, all roles read

---

## 15. Documentation Index

### Product-level documentation (shared across repos)

These documents live in the documentation repository (or frontend repo docs/ folder). They describe the product, requirements, architecture, and cross-cutting rules:

| File | Purpose |
| --- | --- |
| StockPilot product README | Product overview, releases, roles, business rules, design system, provider integrations |
| PROJECT_REQUIREMENTS.md | Functional and non-functional requirements |
| PRD.md | Product goals, journeys, use cases and acceptance criteria |
| SCOPE_AND_MILESTONES.md | Release scope, priorities and milestones |
| USER_STORIES.md | Actor-based stories and acceptance criteria |
| SYSTEM_ARCHITECTURE.md | System boundaries, layers and transaction flows |
| TECH_STACK.md | Technology choices, version policy and rationale |
| DATABASE_SCHEMA.md | Logical entities, relationships, constraints and indexes |
| API_SPECIFICATION.md | REST contracts, request/response conventions and endpoint catalogue |
| PROJECT_STRUCTURE.md | Repository and package structure |
| UI_UX_GUIDELINES.md | Palette, 60-30-10 rule, theme toggle and responsive patterns |
| SECURITY_GUIDELINES.md | Authentication, authorization, tenant isolation and secure operations |
| CODING_STANDARDS.md | Frontend/backend conventions and implementation rules |
| TESTING_STRATEGY.md | Test levels, critical scenarios and release gates |
| AI_AGENT_INSTRUCTIONS.md | Rules for AI coding agents and completion protocol |

### Backend-specific documentation (this repo)

| File | Purpose |
| --- | --- |
| README.md | This file — backend setup, architecture, modules, API, contribution workflow |
| API_SPECIFICATION.md (copy or link) | Backend API contract |
| DATABASE_SCHEMA.md (copy or link) | Backend database schema |

**Rule:** Product-level docs are maintained in one place and linked from both repos. Do not duplicate and diverge.

---

## 16. Contributing

### Before editing

1. Inspect the existing repository and current branch.
2. Read the relevant documentation and source files.
3. Identify the exact requirement IDs and user story being implemented.
4. Identify affected frontend, backend, database, API and tests.
5. Report assumptions and unresolved decisions.
6. Propose a small implementation plan.

### During implementation

1. Make the smallest coherent change.
2. Reuse existing patterns and components.
3. Keep domain boundaries intact.
4. Add/modify migrations when persistence changes.
5. Update OpenAPI/API docs and frontend types together.
6. Add tests for normal, invalid, unauthorized and failure paths.
7. Do not silently swallow exceptions or return fake success data.
8. Wrap third-party SDKs behind adapter interfaces.

### After implementation

1. Run relevant backend tests.
2. Run frontend tests, typecheck and lint.
3. Run migration checks/integration tests where applicable.
4. Inspect diff for secrets, debug code, dead code and unrelated changes.
5. Update documentation and report exact commands/results.
6. List remaining risks or decisions; never claim a check passed if it was not run.

### Definition of Done

A feature is done only when:
1. Requirement and role permissions are understood.
2. UI and API contract are implemented.
3. Validation and business rules exist on the backend.
4. Tenant scope is enforced.
5. Database migration/constraints are included if needed.
6. Loading, empty, error and success states exist.
7. Unit/integration tests cover normal and failure paths.
8. Relevant E2E/security tests pass.
9. Swagger and documentation are updated.
10. Build, lint/typecheck and tests pass.
11. No secrets or debug code remain.
12. The reviewer can reproduce the behavior.
13. For financial features: idempotency and webhook signature verification are implemented and tested.
14. For portal features: tenant scoping and tool-call authorization are verified, and no PII is sent to the model beyond the documented minimum.

---

## 17. Quick Reference

| What | Where |
| --- | --- |
| Backend URL | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Database | stockpilot_db on PostgreSQL |
| Migrations | src/main/resources/db/migration/ |
| Config | src/main/resources/application.yml |
| Env vars | .env (never committed) |
| Dev seed users | POST /api/v1/dev/seed-users |
| Dev seed portal users | POST /api/v1/dev/seed-portal-users |
| Default seed password | password123 |

---

Last updated: 2026-12-17
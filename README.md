# StockPilot Backend

**A Multi-Tenant SaaS Backend for Modern Retail Management**

StockPilot is a retail management platform designed to help small and medium-sized businesses manage their operations through a centralized system. The backend provides REST APIs for business management, products, inventory, purchasing, point-of-sale (POS), payments, subscriptions, analytics, and related retail workflows.

Built with **Java 17, Spring Boot 4.x, and PostgreSQL**, the backend follows a layered modular monolith architecture. The design emphasizes maintainable module boundaries, secure tenant isolation, reliable transactions, and extensible integrations.

---

## Table of Contents

1. [Overview](#1-overview)
2. [Core Capabilities](#2-core-capabilities)
3. [Technology Stack](#3-technology-stack)
4. [System Architecture](#4-system-architecture)
5. [Project Structure](#5-project-structure)
6. [Prerequisites](#6-prerequisites)
7. [Getting Started](#7-getting-started)
8. [Database Management](#8-database-management)
9. [Running the Application](#9-running-the-application)
10. [API Documentation](#10-api-documentation)
11. [Authentication and Authorization](#11-authentication-and-authorization)
12. [Backend Modules](#12-backend-modules)
13. [Environment Configuration](#13-environment-configuration)
14. [Testing Strategy](#14-testing-strategy)
15. [Git Workflow](#15-git-workflow)
16. [Documentation](#16-documentation)
17. [Contribution Guidelines](#17-contribution-guidelines)
18. [Definition of Done](#18-definition-of-done)
19. [Quick Reference](#19-quick-reference)

---

## 1. Overview

StockPilot Backend is a Spring Boot application that powers the StockPilot retail management platform. It centralizes business logic, API access, tenant-aware authorization, persistence, and integrations with external providers.

### Key Objectives

- Provide a centralized backend for retail business operations.
- Support multiple businesses with server-enforced tenant isolation.
- Implement secure authentication and role-based access control.
- Maintain reliable inventory and financial transactions.
- Provide consistent REST API contracts for frontend applications.
- Support external integrations through adapter interfaces.
- Keep business modules independently organized within one deployable application.

### Architecture Approach

StockPilot uses a **layered modular monolith**. All backend modules run in one Spring Boot deployment while maintaining clear business responsibilities and package boundaries.

Microservices are not part of the current architecture strategy.

---

## 2. Core Capabilities

The overall product scope includes the following domains. Implementation status is listed separately in [Backend Modules](#12-backend-modules).

- **Authentication:** Registration, login, JWT, token refresh, logout, and password recovery.
- **Business Management:** Business profiles, branches, and employee management.
- **Access Control:** Role-based permissions and tenant isolation.
- **Product Management:** Products, categories, units, search, and barcode lookup.
- **Inventory:** Stock management, batches, stock movements, and adjustments.
- **Purchasing:** Suppliers, purchase orders, goods receiving, and purchase returns.
- **Sales and POS:** Sales transactions, billing, returns, and payments.
- **Customer Management:** Customer profiles, loyalty, and customer portals.
- **Financial Management:** Expenses, payment processing, and billing.
- **Subscriptions:** Subscription plans and recurring billing.
- **Tax Management:** GST and e-invoicing integrations.
- **Analytics:** Business reports and operational insights.
- **Notifications:** Business notifications and communication.
- **Audit:** Activity tracking and audit logs.
- **AI Assistant:** Tenant-scoped assistance with allow-listed tools.
- **Integrations:** Payment gateways, accounting, email, and currency providers.

---

## 3. Technology Stack

### Backend Technologies

- **Language:** Java 17
- **Framework:** Spring Boot 4.x
- **Security:** Spring Security and JWT
- **ORM:** Hibernate
- **Data Access:** Spring Data JPA
- **Database:** PostgreSQL 15+
- **Database Migrations:** Flyway
- **API Documentation:** OpenAPI and Swagger
- **Build Tool:** Maven 3.9+
- **Containerization:** Docker
- **Caching:** Redis (optional)
- **File Storage:** S3-compatible object storage
- **Testing:** JUnit 5, Mockito, Spring Boot Test, and Testcontainers

Exact dependency versions are maintained in `pom.xml` and documented in `TECH_STACK.md`.

### External Integrations

External providers must be accessed through adapter interfaces so provider-specific code remains separate from business logic.

- **Payments:** `PaymentGatewayAdapter` — Razorpay and Stripe.
- **Accounting:** `AccountingProviderAdapter` — provider to be determined.
- **GST / E-Invoicing:** `GstEInvoiceAdapter` — GSTN / IRP.
- **Currency Exchange:** `FxRateProvider` — provider to be determined.
- **AI Services:** `AiChatProvider` — provider to be determined.
- **Email:** `EmailProvider` — provider to be determined.

---

## 4. System Architecture

StockPilot follows a layered architecture with modular business domains.

### High-Level Architecture

The following diagram uses plain text so it remains readable in Markdown preview tools that do not support Mermaid.

```text
+--------------------------------------------------+
|             Frontend Applications                |
|                  React SPA                       |
+-------------------------+------------------------+
                          |
                          v
+--------------------------------------------------+
|              Spring Boot REST API                |
+--------------------------------------------------+
                          |
                          v
+--------------------------------------------------+
| Security Layer                                   |
| JWT | RBAC | Tenant Context | Portal Context     |
+--------------------------------------------------+
                          |
                          v
+--------------------------------------------------+
|             Business Domain Modules              |
| Auth | Business | Product | Inventory | Sales    |
| Purchase | Payment | Customer | Analytics | AI   |
+--------------------------------------------------+
             |                         |
             v                         v
+-------------------------+  +----------------------+
| Application Services   |  | Provider Adapters    |
+------------+------------+  +----------+-----------+
             |                          |
             v                          v
+-------------------------+  +----------------------+
| Repositories            |  | Payment / GST        |
+------------+------------+  | Accounting / AI      |
             |               | Email / FX           |
             v               +----------------------+
+-------------------------+
| PostgreSQL              |
+-------------------------+

Additional infrastructure:
- Redis (optional cache)
- S3-compatible object storage
- Scheduler / background workers
```

### Architectural Layers

- **Controller:** Handles HTTP requests, responses, and request mapping.
- **Security:** Handles authentication, authorization, and tenant or portal context.
- **Validation:** Validates request data and business inputs.
- **Application Service:** Orchestrates use cases and transaction boundaries.
- **Domain:** Contains business rules and state transitions.
- **Repository:** Encapsulates database access.
- **Adapter:** Integrates external providers through defined interfaces.
- **Database:** Stores persistent relational records and constraints.

### Module Dependency Rules

1. Purchase and Sales must use the Inventory module's public application services.
2. Purchase and Sales must not independently update inventory tables.
3. Sales must interact with Loyalty and Tax through their public application services.
4. Sales and Billing must access Payment through its public application service.
5. Payment must never depend on Sales or Billing.
6. External integrations must depend on adapter interfaces, not provider-specific implementations.
7. Shared security, audit, and error handling belong in common infrastructure.
8. Modules must not directly access repositories belonging to other modules.
9. Supplier and Customer Portal modules must call owning business modules through their public application services.

---

## 5. Project Structure

```text
stockpilot-backend/
|
+-- src/
|   +-- main/
|   |   +-- java/com/stockpilot/
|   |   |   +-- StockPilotApplication.java
|   |   |   +-- config/
|   |   |   +-- common/
|   |   |   |   +-- exception/
|   |   |   |   +-- response/
|   |   |   |   +-- pagination/
|   |   |   |   +-- security/
|   |   |   |   +-- controller/
|   |   |   +-- auth/
|   |   |   +-- user/
|   |   |   +-- business/
|   |   |   +-- branch/
|   |   |   +-- employee/
|   |   |   +-- product/
|   |   |   +-- category/
|   |   |   +-- unit/
|   |   |   +-- supplier/
|   |   |   +-- inventory/
|   |   |   +-- batch/
|   |   |   +-- purchase/
|   |   |   +-- sales/
|   |   |   +-- payment/
|   |   |   +-- customer/
|   |   |   +-- loyalty/
|   |   |   +-- expense/
|   |   |   +-- tax/
|   |   |   +-- currency/
|   |   |   +-- notification/
|   |   |   +-- analytics/
|   |   |   +-- audit/
|   |   |   +-- subscription/
|   |   |   +-- billing/
|   |   |   +-- accounting/
|   |   |   +-- ai/
|   |   |   +-- supplierportal/
|   |   |   +-- customerportal/
|   |   |
|   |   +-- resources/
|   |       +-- application.yml
|   |       +-- application-dev.yml
|   |       +-- application-prod.yml
|   |       +-- db/migration/
|   |
|   +-- test/
|
+-- pom.xml
+-- Dockerfile
+-- .gitignore
+-- .env.example
+-- README.md
```

### Standard Backend Feature Structure

Each feature should follow a consistent package structure.

```text
product/
+-- controller/
+-- service/
+-- repository/
+-- entity/
+-- dto/
|   +-- request/
|   +-- response/
+-- mapper/
+-- enums/
+-- exception/
```

### Development Standards

- Controllers handle HTTP concerns only.
- Services contain business logic and transaction boundaries.
- Repositories encapsulate database operations.
- DTOs remain separate from JPA entities.
- Use constructor-based dependency injection.
- Avoid cross-module repository access; call public application services instead.
- Flyway is the source of truth for schema changes.
- External providers are isolated behind adapter interfaces.

---

## 6. Prerequisites

Install the following tools before starting development.

- **Java JDK:** 17
- **Apache Maven:** 3.9 or later
- **PostgreSQL:** 15 or later
- **Git:** Latest stable version
- **Eclipse IDE:** Enterprise Java edition (or another compatible Java IDE)
- **Lombok:** Latest version compatible with the project and IDE

### Verify Installation

Run these commands in a terminal:

```bash
java -version
mvn -version
psql --version
git --version
```

---

## 7. Getting Started

Follow these steps to configure and run the backend locally.

### Step 1: Clone the Repository

```bash
git clone https://github.com/KL-Coders0103/stockpilot-backend.git
cd stockpilot-backend
```

### Step 2: Create the PostgreSQL Database

Using PostgreSQL:

```bash
psql -U postgres -c "CREATE DATABASE stockpilot_db;"
```

Alternatively, start PostgreSQL using Docker:

```bash
docker run --name sp-pg \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=stockpilot_db \
  -p 5432:5432 \
  -d postgres:16
```

### Step 3: Configure Application Properties

Open:

```text
src/main/resources/application.yml
```

Configure the local database connection and application settings. The following is an example based on the current configuration conventions:

```yaml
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
    secret: <your-long-random-development-secret>
    access-expiry: 900000
    refresh-expiry: 604800000
    portal-expiry: 86400000
    issuer: stockpilot
    business-audience: stockpilot-business
    portal-audience: stockpilot-portal
```

**Configuration notes:**

- Replace the database password with your local PostgreSQL password.
- Use a sufficiently long, randomly generated JWT secret.
- Never commit real credentials or secrets to Git.
- Each developer should use their own local configuration.
- Verify the actual Spring configuration and environment-variable mapping before relying on a `.env` file; Spring Boot does not automatically load every `.env` file by default.
- When Flyway owns schema changes, use a deliberate Hibernate schema-validation strategy. Review `ddl-auto` settings before production deployment.

### Step 4: Import the Project into Eclipse

1. Open Eclipse.
2. Navigate to **File > Import**.
3. Select **Maven > Existing Maven Projects**.
4. Choose the `stockpilot-backend` directory.
5. Click **Finish** and wait for Maven dependencies to download.
6. Right-click the project and select **Maven > Update Project**.
7. Select **Force Update of Snapshots/Releases** if required.
8. Click **OK**.

### Step 5: Configure Lombok in Eclipse

1. Download Lombok from https://projectlombok.org/download.
2. Run the downloaded JAR:

```bash
java -jar lombok.jar
```

3. Select your Eclipse installation or its `eclipse.ini` file.
4. Install or update Lombok.
5. Restart Eclipse.

### Step 6: Enable Annotation Processing

In Eclipse, navigate to:

```text
Window
  > Preferences
  > Java
  > Compiler
  > Annotation Processing
```

Enable the following options:

- Enable annotation processing.
- Obtain processors from project classpath.

Click **Apply and Close**.

---

## 8. Database Management

StockPilot uses PostgreSQL as its primary relational database. **Flyway is the source of truth for database schema changes.**

### Migration Directory

```text
src/main/resources/db/migration/
```

### Current Migration Plan

- **V1 — `V1__auth_and_rbac.sql`:** Users, businesses, business memberships, refresh tokens, and portal users.
- **V2 — `V2__password_reset_tokens.sql`:** Password reset tokens.
- **V3 — `V3__branches.sql`:** Branches.
- **V4 — `V4__employees.sql`:** Employee branch assignments.
- **V5 — `V5__products_categories_units.sql`:** Categories, units, and products.
- **V6 and later — Upcoming:** Inventory, batches, suppliers, purchases, sales, payments, and other domains.

### Migration Guidelines

1. Never modify an already-applied migration.
2. Create a new migration for every schema change.
3. Test migrations against an empty database and the previous release schema.
4. Include appropriate indexes, foreign keys, and constraints.
5. Enforce tenant-level data isolation through application and database-level checks where applicable.
6. Review and back up production databases before applying migrations.

Flyway is configured to execute migrations during application startup.

---

## 9. Running the Application

### Option A: Run Using Eclipse

1. Open `StockPilotApplication.java`.
2. Right-click the class.
3. Select **Run As > Spring Boot App** (or the appropriate Java application launch option).
4. Wait for Spring Boot initialization.

The console should show successful application startup and the configured server port. Flyway should also report the migrations it applies or validates.

### Option B: Run Using Maven

```bash
mvn clean spring-boot:run
```

### Verify the Application

Once the application starts, use these local addresses:

- **Backend:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

---

## 10. API Documentation

StockPilot uses OpenAPI and Swagger for API documentation and frontend/backend integration.

### API Documentation URLs

- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI Specification:** http://localhost:8080/v3/api-docs

The API specification is the contract between frontend and backend applications. Endpoint definitions, DTO validation rules, and actual API behavior must remain synchronized.

### Standard Success Response

```json
{
  "success": true,
  "message": "Product created successfully",
  "data": {
    "id": "product-uuid",
    "name": "Sample Product"
  }
}
```

### Standard Paginated Response

```json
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
```

### Standard Error Response

```json
{
  "success": false,
  "code": "VALIDATION_ERROR",
  "message": "Validation failed",
  "fieldErrors": {
    "email": "must be a well-formed email address"
  }
}
```

### HTTP Status Codes

- **200 — OK:** Request successful.
- **201 — Created:** Resource created.
- **204 — No Content:** Successful request without a response body.
- **400 — Bad Request:** Validation error.
- **401 — Unauthorized:** Authentication is required or invalid.
- **402 — Payment Required:** Payment-related requirement.
- **403 — Forbidden:** Authenticated user does not have permission.
- **404 — Not Found:** Resource not found.
- **409 — Conflict:** Business or resource conflict.
- **422 — Unprocessable Entity:** Invalid business operation.
- **429 — Too Many Requests:** Rate limit exceeded.
- **500 — Internal Server Error:** Unexpected server error.

### Idempotency

Retryable operations must support the `Idempotency-Key` request header. The header is required for the following operations:

- `POST /sales`
- `POST /sales/{id}/payments`
- `POST /payments/gateway/initiate`
- `POST /purchase-orders/{id}/receive`
- `POST /purchase-returns`
- `POST /subscriptions/{id}/charge`
- All accounting export endpoints.

### Webhook Handling

Provider callback endpoints include:

- `POST /payments/webhooks/{provider}`
- `POST /gst/e-invoice/webhook`
- `POST /accounting/webhook`

Webhook handlers must verify provider signatures, reject invalid signatures, handle duplicate events safely, support provider retry mechanisms, and prevent duplicate financial transactions.

Webhook responses follow provider-specific requirements and do not use the standard API response envelope.

---

## 11. Authentication and Authorization

StockPilot implements JWT-based authentication with role-based access control and multi-tenant authorization.

### Authentication Endpoints

- `POST /api/v1/auth/register` — Register a business owner.
- `POST /api/v1/auth/login` — Authenticate a user.
- `POST /api/v1/auth/refresh` — Refresh an access token.
- `POST /api/v1/auth/logout` — Revoke a refresh token.
- `POST /api/v1/auth/forgot-password` — Request password reset.
- `POST /api/v1/auth/reset-password` — Reset a password.

### JWT Token Structure

**Business Member Token**

```json
{
  "sub": "userId",
  "businessId": "business-uuid",
  "role": "OWNER",
  "type": "BUSINESS_MEMBER",
  "aud": "stockpilot-business"
}
```

**Portal Principal Token**

```json
{
  "sub": "portalUserId",
  "businessId": "business-uuid",
  "supplierId": "supplier-uuid",
  "type": "SUPPLIER_PORTAL",
  "aud": "stockpilot-portal"
}
```

For customer portal authentication, the supplier identity is replaced with the customer identity.

### Supported Roles

- **SUPER_ADMIN — Platform:** Platform businesses, plans, billing, and support.
- **OWNER — Business:** Full business operations.
- **MANAGER — Business:** Branch operations, purchasing, and reports.
- **INVENTORY_STAFF — Business:** Stock receiving, counts, and batches.
- **CASHIER — Business:** POS billing, sales history, and returns.
- **SUPPLIER_PORTAL — Portal:** Assigned purchase orders and invoice uploads.
- **CUSTOMER_PORTAL — Portal:** Own orders, invoices, and loyalty information.

### Security Rules

- Every protected endpoint must enforce backend permission checks. Never rely on UI visibility alone.
- Tenant context must be resolved server-side from authenticated membership.
- Never trust a browser-provided `business_id` as proof of access.
- Supplier portal access must be restricted to the assigned supplier and business.
- Customer portal access must be restricted to the authenticated customer and business.
- Portal tokens must not access business-member endpoints, and vice versa.
- Cashiers must not access owner-only employee administration or reports.
- Users must not be able to change their own roles through request manipulation.

### Development Test Users

The following development-only seed endpoints are documented for local testing:

```http
POST /api/v1/dev/seed-users
```

Example request body:

```json
{
  "businessId": "<businessId>"
}
```

```http
POST /api/v1/dev/seed-portal-users
```

Example request body:

```json
{
  "businessId": "<businessId>"
}
```

Default development password documented for seeded users:

```text
password123
```

> Seed endpoints and default credentials must never be exposed in production. Disable or protect development-only endpoints in production configurations.

---

## 12. Backend Modules

StockPilot backend functionality is organized into independent business modules.

### 12.1 Implemented Modules

The following modules are marked as completed in the current implementation plan:

- **Authentication — Completed:** Registration, login, refresh, logout, and password recovery.
- **Business — Completed:** Business profile management.
- **Branch — Completed:** Branch CRUD and status management.
- **Employee — Completed:** Employee CRUD, role management, and status management.
- **Portal Authentication — Completed:** Supplier and customer portal login.
- **Category — Completed:** Category CRUD.
- **Unit — Completed:** Unit management.
- **Product — Completed:** Product CRUD, search, and barcode lookup.

### 12.2 Upcoming Modules

The following modules are planned. Their status should be updated as implementation progresses.

- **Inventory and Stock Movement:** Migration V6 | Priority P0 | Release R1.
- **Batch:** Migration V6 | Priority P1 | Release R2.
- **Stock Count:** Migration V7 | Priority P1 | Release R2.
- **Damaged Stock:** Migration V7 | Priority P2 | Release R2.
- **Stock Transfer:** Migration V8 | Priority P2 | Release R2.
- **Supplier:** Migration V8 | Priority P1 | Release R1.
- **Purchase Order and Goods Receipt:** Migration V9 | Priority P1 | Release R1.
- **Purchase Return:** Migration V9 | Priority P2 | Release R2.
- **Sales and Sale Items:** Migration V10 | Priority P0 | Release R1.
- **Sales Return:** Migration V11 | Priority P2 | Release R2.
- **Customer:** Migration V12 | Priority P1 | Release R1.
- **Loyalty:** Migration V12 | Priority P2 | Release R2.
- **Payment Gateway:** Migration V13 | Priority P1 | Release R2.
- **Expense:** Migration V14 | Priority P1 | Release R1.
- **Notification:** Migration V14 | Priority P1 | Release R1.
- **Analytics:** Migration V15 | Priority P1 | Release R2.
- **Audit:** Migration V15 | Priority P1 | Release R1.
- **Subscription and Billing:** Migration V16 | Priority P2 | Release R3.
- **Tax / GST:** Migration V17 | Priority P2 | Release R3.
- **Currency:** Migration V17 | Priority P2 | Release R3.
- **Accounting:** Migration V18 | Priority P2 | Release R3.
- **AI Assistant:** Migration V18 | Priority P2 | Release R3.

### Priority Classification

- **P0:** Critical functionality.
- **P1:** High-priority functionality.
- **P2:** Secondary functionality.

### Complete API Catalogue

For the complete endpoint catalogue, request structures, response formats, idempotency requirements, and webhook specifications, refer to `API_SPECIFICATION.md`.

---

## 13. Environment Configuration

Environment-specific configuration must remain separate from source code.

### Environment File Template

The repository includes an `.env.example` template. Copy it when needed:

```bash
cp .env.example .env
```

Example variables:

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=stockpilot_db
DB_USER=postgres
DB_PASSWORD=your_password_here

JWT_SECRET=your_256_bit_secret_here
JWT_ACCESS_EXPIRY=900000
JWT_REFRESH_EXPIRY=604800000
JWT_PORTAL_EXPIRY=86400000
```

### Environment Configuration Rules

1. Never commit `.env` files.
2. Keep `.env.example` updated with placeholder values only.
3. Never store production credentials in repository files.
4. Store provider credentials in a secrets manager such as Vault, AWS Secrets Manager, or an equivalent service.
5. CI/CD pipelines must inject secrets through the CI platform's secure secret store.
6. Confirm that the application's configuration explicitly maps environment variables to Spring properties.

---

## 14. Testing Strategy

Testing is required for critical business operations, security boundaries, and financial transactions.

### Testing Tools

- **Unit Testing:** JUnit 5 and Mockito — business logic, calculations, and validation.
- **Integration Testing:** Spring Boot Test, Testcontainers, and WireMock — database behavior, transactions, and provider adapters.
- **Frontend Testing:** Vitest and React Testing Library — forms, routes, and role-aware UI.
- **End-to-End Testing:** Playwright — login, receiving, POS sales, payments, portals, and reports.
- **Security Testing:** Automated and manual checks — tenant isolation, RBAC, IDOR, and portal scope.
- **Contract Testing:** OpenAPI schema validation — API contract consistency.

### Run Tests

Run all verification checks:

```bash
mvn clean verify
```

Run tests:

```bash
mvn test
```

Build without running tests:

```bash
mvn clean install -DskipTests
```

### Mandatory Test Scenarios

- Product creation followed by stock receiving.
- Purchase order receiving updates inventory exactly once.
- Sales transactions deduct the correct product quantities.
- Failed transactions roll back both sales and stock changes.
- Concurrent cashiers cannot sell the same final unit.
- A user from Business A cannot read or modify Business B records.
- A cashier cannot access owner-only reports or employee administration.
- Invalid payment webhook signatures are rejected, and duplicate webhook events are ignored.
- Supplier and customer portal users cannot access other suppliers, other customers, or business-member endpoints.
- Revoked portal access fails immediately.
- Subscription billing is idempotent per business and billing period.
- GST IRN regeneration attempts are rejected.
- Currency mismatches between payment and sale are rejected.
- Accounting export retries do not duplicate journals.
- AI assistant tools cannot access another tenant's data or invoke non-allow-listed operations.

### Release Gates

A release must not proceed if:

- Any mandatory critical scenario fails.
- Cross-tenant access is possible.
- Portal principals can cross supplier/customer scope or call business-member endpoints.
- Sales or receipt operations can partially commit.
- Concurrent stock operations can cause overselling.
- Invalid payment webhooks are accepted or duplicate events are processed twice.
- Subscription billing creates duplicate invoices for the same period.
- GST IRN regeneration succeeds when it should be rejected.
- FX rate history can be mutated improperly.
- Accounting exports duplicate journals.
- The AI assistant can access another tenant's data or invoke unauthorized tools.
- Flyway migration fails against a clean database.
- Required build, lint, typecheck, or test commands fail.
- A critical or high-severity security defect remains unresolved.

---

## 15. Git Workflow

StockPilot follows a branch-based workflow to maintain code quality and integration stability.

### Branch Strategy

```text
main                 Production-ready, protected
 |
 +-- develop         Integration branch
      |
      +-- feature/*  New functionality
      +-- bugfix/*   Bug fixes
      +-- hotfix/*   Urgent production fixes
```

### Development Rules

1. Never push directly to `main`; use a Pull Request.
2. Merge changes into `develop` through Pull Requests.
3. Create feature branches from `develop`.
4. Merge completed feature branches back into `develop`.
5. Require at least one reviewer for Pull Requests.
6. CI checks must pass before merging.

### Daily Development Synchronization

```bash
git checkout develop
git pull origin develop
git checkout feature/your-branch
git merge develop
git push origin feature/your-branch
```

### Conflict Resolution

```bash
git status

# Resolve conflicts in the affected files.

git add <resolved-file>
git commit -m "resolve: merge conflict with develop"
git push origin feature/your-branch
```

### Commit Message Convention

Use the following prefixes:

- `feat:` — New feature.
- `fix:` — Bug fix.
- `chore:` — Maintenance.
- `docs:` — Documentation changes.
- `refactor:` — Code restructuring.
- `test:` — Test-related changes.

Example:

```bash
git commit -m "feat(product): add product management module"
```

---

## 16. Documentation

StockPilot maintains shared product documentation to keep frontend and backend implementation aligned.

### Product-Level Documentation

- `PROJECT_REQUIREMENTS.md` — Functional and non-functional requirements.
- `PRD.md` — Product goals, user journeys, use cases, and acceptance criteria.
- `SCOPE_AND_MILESTONES.md` — Release scope, priorities, and milestones.
- `USER_STORIES.md` — Actor-based stories and acceptance criteria.
- `SYSTEM_ARCHITECTURE.md` — System boundaries, layers, and transaction flows.
- `TECH_STACK.md` — Technology choices, version policy, and rationale.
- `DATABASE_SCHEMA.md` — Logical entities, relationships, constraints, and indexes.
- `API_SPECIFICATION.md` — REST contracts and endpoint catalogue.
- `PROJECT_STRUCTURE.md` — Repository and package structure.
- `UI_UX_GUIDELINES.md` — Design system, themes, and responsive patterns.
- `SECURITY_GUIDELINES.md` — Authentication, authorization, tenant isolation, and secure operations.
- `CODING_STANDARDS.md` — Frontend and backend conventions.
- `TESTING_STRATEGY.md` — Test levels, critical scenarios, and release gates.
- `AI_AGENT_INSTRUCTIONS.md` — AI coding agent rules and completion protocol.

The product-level README contains the overall product overview, releases, roles, business rules, design system, and provider integrations.

### Backend-Specific Documentation

- `README.md` — Backend setup, architecture, modules, API, and contribution workflow.
- `API_SPECIFICATION.md` — Backend API contract.
- `DATABASE_SCHEMA.md` — Backend database schema.

**Documentation rule:** Maintain product-level documents in one source of truth and link to them from both repositories. Avoid duplicate documents that can become inconsistent.

---

## 17. Contribution Guidelines

All contributors should follow a structured development process.

### Before Implementation

1. Inspect the repository and current Git branch.
2. Read relevant documentation and source files.
3. Identify the requirement IDs and user stories being implemented.
4. Identify affected frontend, backend, database, API, and test components.
5. Record assumptions and unresolved decisions.
6. Prepare a focused implementation plan.

### During Implementation

1. Make the smallest coherent change.
2. Reuse existing architectural patterns and conventions.
3. Keep domain boundaries intact.
4. Add or update Flyway migrations when persistence changes.
5. Update OpenAPI documentation and frontend API types together.
6. Add tests for normal, invalid, unauthorized, and failure paths.
7. Do not silently swallow exceptions or return fake success data.
8. Wrap third-party SDKs behind adapter interfaces.

### After Implementation

1. Run relevant backend tests.
2. Run frontend tests, typecheck, and lint where applicable.
3. Run migration checks and integration tests where applicable.
4. Review the Git diff for secrets, debug code, dead code, and unrelated changes.
5. Update documentation.
6. Report the exact commands executed and their results.
7. List remaining risks or decisions. Never claim a check passed if it was not run.

---

## 18. Definition of Done

A feature is complete only when all applicable requirements are satisfied.

- [ ] Requirements and role permissions are understood.
- [ ] UI and API contracts are implemented.
- [ ] Backend validation and business rules are enforced.
- [ ] Tenant scope is enforced.
- [ ] Database migrations and constraints are included when required.
- [ ] Loading, empty, error, and success states are supported where applicable.
- [ ] Unit and integration tests cover normal and failure paths.
- [ ] Relevant E2E and security tests pass.
- [ ] Swagger and supporting documentation are updated.
- [ ] Required build, lint, typecheck, and test commands pass.
- [ ] No secrets or debug code remain.
- [ ] The reviewer can reproduce the behavior.
- [ ] Financial features implement and test idempotency and webhook signature verification.
- [ ] Portal features enforce tenant scope and authorization.
- [ ] AI integrations follow documented data-minimization and tool-authorization rules.

---

## 19. Quick Reference

### Application

- **Application:** StockPilot Backend
- **Architecture:** Layered Modular Monolith
- **Language:** Java 17
- **Framework:** Spring Boot 4.x
- **Database:** PostgreSQL 15+
- **Build Tool:** Maven 3.9+
- **Default Port:** 8080

### Local URLs

- **Backend:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

### Important Paths

- **Configuration:** `src/main/resources/application.yml`
- **Environment Template:** `.env.example`
- **Migrations:** `src/main/resources/db/migration/`
- **Tests:** `src/test/`
- **Maven Configuration:** `pom.xml`

### Frequently Used Commands

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Run tests
mvn test

# Run complete verification
mvn clean verify

# Build without running tests
mvn clean install -DskipTests

# Check Java version
java -version

# Check Maven version
mvn -version
```

---

## Project Information

- **Project:** StockPilot
- **Repository:** StockPilot Backend
- **Architecture:** Layered Modular Monolith
- **Backend:** Java 17 and Spring Boot
- **Database:** PostgreSQL
- **API Style:** REST
- **API Documentation:** OpenAPI / Swagger

---

*StockPilot — Simplifying Retail Operations Through Technology.*

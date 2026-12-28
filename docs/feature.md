# OmniMart — Feature & Implementation Checklist

**Tagline:** Everything. One Marketplace.

OmniMart is a multi-vendor e-commerce marketplace built as a hands-on Java 21, Spring Boot and Angular project. The goal is to build a coherent, realistic application while gaining practical experience with backend engineering, microservices, databases, integrations, testing, DevOps and cloud deployment.

> **Project principle:** Prioritize working business flows and sound backend engineering. Avoid adding infrastructure or patterns only to collect technology names. The frontend should be polished and usable, but AI-assisted UI development is acceptable; backend business logic is the main learning focus.

---

## 0. Project conventions and architecture decisions

### Architecture Overview
- [ ] Single Angular application (`frontend/`) with lazy-loaded portals:
  - Customer portal (`/`) — shopping, checkout, orders and account management.
  - Seller portal (`/seller`) — store, catalogue, inventory, discounts, orders and earnings.
  - Admin portal (`/admin`) — platform operations, moderation, support and financial oversight.
- [ ] Three peer Spring Boot microservices (`backend/`):
  - `auth-service` — authentication (JWT, refresh tokens, Google OAuth 2.0), RBAC/permissions, users, customer addresses, seller onboarding/stores, audit logs, and email notifications.
  - `product-service` — categories, products, variants, seller discounts, inventory & stock reservations, search (Elasticsearch dev / MySQL FULLTEXT prod), reviews, and media BLOB storage (isolated `media` module and `media_files` table).
  - `order-service` — cart, wishlist, checkout, orders, Razorpay payments & webhooks, commission/seller ledger, minimal returns & refunds, and delivery tracking (polling/SSE).

### Agreed technology stack

| Area | Decision |
|---|---|
| Frontend | Angular, TypeScript, Angular Material, Tailwind CSS, Angular Signals, RxJS where appropriate |
| Backend | Java 21, Spring Boot, Spring Security, Spring Data JPA, Hibernate |
| Database | MySQL 8.4 |
| Database migrations | Flyway Community Edition (free, open-source; versioned forward SQL migrations) |
| Batch & scheduling | Spring Scheduler; Spring Batch (one focused CSV import job) |
| Cache | Redis |
| Messaging | Apache Kafka |
| Synchronous service calls | Spring `RestClient` |
| Fault tolerance | Resilience4j |
| Authentication | JWT, OAuth 2.0, Spring Security |
| Authorization | Role-based and permission-based access control |
| Search | Elasticsearch in development; MySQL FULLTEXT in production, behind a common search interface |
| File storage | MySQL BLOB inside `product-service` (isolated `media` module and `media_files` table; extractable to a standalone Media Service later if needed) |
| Payments | Razorpay test mode initially |
| Maps | Leaflet + OpenStreetMap-based services; own delivery and tracking business logic |
| API documentation | Springdoc OpenAPI / Swagger UI |
| Testing | JUnit 5, Mockito, Spring Boot Test, Testcontainers |
| Monitoring | Spring Boot Actuator, Micrometer; add a metrics backend/dashboard when useful |
| Containerization | Docker, Docker Compose |
| CI/CD | GitHub Actions, GitHub Container Registry |
| Orchestration / cloud | Kubernetes and AWS, introduced after local workflows work |
| Real-time updates | HTTP polling and SSE where appropriate; no WebSocket implementation planned |
| AI | LLM API integration, RAG and selected AI-assisted workflows |

### Architecture rules
- [ ] Use microservices with clear business ownership; avoid splitting every small feature into its own service.
- [ ] Each service owns its data and exposes APIs/events rather than allowing other services to write directly to its tables.
- [ ] Use `RestClient` for synchronous service-to-service HTTP calls.
- [ ] Use Kafka for asynchronous domain events and background processing where it adds value.
- [ ] Use Resilience4j for appropriate downstream failure handling (timeouts, circuit breakers, retries and bulkheads).
- [ ] Use Kubernetes service DNS for internal service discovery after deployment to Kubernetes.
- [ ] Use AWS Application Load Balancer for external ingress/routing; do not add Eureka or Spring Cloud Gateway to the initial design.
- [ ] Keep MySQL as the source of truth. Redis and Elasticsearch are derived/auxiliary data stores, not replacements for transactional records.
- [ ] Use environment-specific configuration and secrets; never commit production credentials.
- [ ] Define API contracts and error-response conventions consistently across services.

---

# Phase 1 — Foundation and project setup

## 1.1 Repository and development setup
- [ ] Create the OmniMart repository structure and document how to run each application/service.
- [ ] Establish branch, commit and pull-request conventions.
- [ ] Configure Java 21 and Maven for backend services.
- [ ] Configure the single Angular workspace (`frontend/`) with lazy-loaded Customer, Seller and Admin route modules.
- [ ] Configure formatting, linting and consistent code conventions.
- [ ] Create a shared API error-response format and validation-error format.
- [ ] Configure environment-specific application properties.
- [ ] Add health-check endpoints and basic structured logging.

## 1.2 Common backend foundations
- [ ] Create common patterns for DTOs, validation, exception handling and pagination.
- [ ] Implement global exception handling with `@RestControllerAdvice`.
- [ ] Use Bean Validation for request validation.
- [ ] Define entity auditing fields (`createdAt`, `updatedAt`, and where useful `createdBy`).
- [ ] Use Flyway Community Edition (free, open-source) for versioned forward-only SQL migrations rather than relying on automatic schema creation in deployed environments. (Avoid relying on paid Flyway Teams/Enterprise features such as undo migrations.)
- [ ] Define API versioning and consistent HTTP status-code conventions.
- [ ] Add correlation/request IDs to logs for tracing requests across services.

---

# Phase 2 — Identity, authentication and authorization

## 2.1 User identity and accounts
- [ ] Customer registration and login.
- [ ] Seller registration and login.
- [ ] Admin account provisioning (admin accounts must not be publicly self-registered).
- [ ] Email verification.
- [ ] Forgot-password and reset-password flow.
- [ ] Secure password hashing using BCrypt or Argon2.
- [ ] Account activation, deactivation and suspension.
- [ ] Refresh-token lifecycle, expiry, revocation and logout handling.

## 2.2 Authentication
- [ ] Implement Spring Security authentication.
- [ ] Issue and validate JWT access tokens.
- [ ] Implement refresh-token handling securely.
- [ ] Understand stateless authentication and the trade-offs of token storage.
- [ ] Implement Google OAuth 2.0 login as an additional sign-in option.
- [ ] Map OAuth identities to existing platform accounts safely.
- [ ] Protect service endpoints and validate token claims.

## 2.3 Roles and permissions
- [ ] Define platform roles: `SUPER_ADMIN`, `ADMIN`, `SUPPORT_ADMIN`, `PRODUCT_ADMIN`, `ORDER_ADMIN`, `FINANCE_ADMIN`, `SELLER_ADMIN`, `SELLER`, `CUSTOMER`.
- [ ] Implement permission-based checks for sensitive operations, not just broad role checks.
- [ ] Enforce seller ownership: sellers can manage only their own stores, products and orders.
- [ ] Enforce customer ownership: customers can access only their own addresses, carts, orders and profile data.
- [ ] Restrict finance, refund and payout operations to authorized staff.
- [ ] Add audit records for sensitive administrative actions.
- [ ] Test authorization boundaries, including attempts to access another user's resources.

---

# Phase 3 — Marketplace catalogue and seller operations

## 3.1 Seller onboarding and store management
- [ ] Seller application and onboarding details.
- [ ] Seller profile and store creation.
- [ ] Store name, description, contact information, logo and status.
- [ ] Seller approval, rejection, suspension and reactivation by authorized admins.
- [ ] Seller document upload and private document access controls.
- [ ] Seller agreement/commission configuration.
- [ ] Seller dashboard with catalogue, orders, sales and payout summaries.

## 3.2 Product catalogue
- [ ] Product categories and subcategories.
- [ ] Product creation, editing, publishing, unpublishing and deletion/archival.
- [ ] Product name, description, brand, SKU and category.
- [ ] Product variants (for example, size, colour or storage capacity).
- [ ] Product images and media references.
- [ ] Product attributes/specifications.
- [ ] Product price and sale price where applicable.
- [ ] Product status: draft, pending moderation, active, rejected, suspended and archived as appropriate.
- [ ] Product moderation by authorized admin; use rules/flags rather than requiring manual approval for every normal listing.
- [ ] Prevent duplicate or conflicting seller SKUs where required.
- [ ] Customer-facing product details and seller/store information.

## 3.3 Inventory
- [ ] Track stock by product variant/SKU.
- [ ] Seller can update available stock subject to validation.
- [ ] Prevent negative inventory.
- [ ] Reserve stock during checkout/order placement using a clearly defined reservation/confirmation strategy.
- [ ] Release or restore reserved stock when an order fails or is cancelled, according to order state.
- [ ] Prevent overselling under concurrent checkout requests using database transactions and appropriate locking/conditional updates.
- [ ] Low-stock indicators for sellers and admins.
- [ ] Inventory adjustment history/audit trail.

## 3.4 Seller-created discounts and promotions
- [ ] Allow sellers to create discounts for their own eligible products.
- [ ] Support percentage and fixed-amount discounts.
- [ ] Configure start and end dates.
- [ ] Configure usage limits and per-customer limits where applicable.
- [ ] Configure minimum cart/order value where applicable.
- [ ] Validate that a seller can discount only their own products.
- [ ] Prevent invalid prices and discounts greater than permitted limits.
- [ ] Define how seller discounts interact with platform-wide promotions (if platform promotions are added later).
- [ ] Display effective price and discount information to customers.
- [ ] Record the applied discount and price snapshot on the order so later product/discount changes do not alter historical orders.

---

# Phase 4 — Customer shopping experience

## 4.1 Customer profile and addresses
- [ ] View and update customer profile.
- [ ] Add, edit and delete delivery addresses.
- [ ] Support multiple saved addresses.
- [ ] Set a default address.
- [ ] Validate required address fields and postal code format.
- [ ] Snapshot the selected delivery address into the order at checkout so later address edits do not change old orders.

## 4.2 Product discovery and search
- [ ] Product listing with pagination.
- [ ] Search products by keyword.
- [ ] Filter by category, brand, price range, seller and availability.
- [ ] Sort by price, rating and newest products.
- [ ] Product detail page with variants, images, stock availability and seller details.
- [ ] MySQL FULLTEXT search implementation for production configuration.
- [ ] Elasticsearch search implementation for development configuration.
- [ ] Keep both search implementations behind the same service contract and return the same response DTO.
- [ ] Document that search relevance and matching behaviour can differ between MySQL and Elasticsearch.
- [ ] Do not make checkout rely on search-index stock or price; revalidate with authoritative services.

## 4.3 Cart and wishlist
- [ ] Add product/variant to cart.
- [ ] Update cart item quantity.
- [ ] Remove cart item and clear cart.
- [ ] Validate current product status, price and stock before checkout.
- [ ] Handle products from multiple sellers in one cart.
- [ ] Define how a multi-seller cart is split into seller-specific fulfilment/order groups.
- [ ] Persist cart for logged-in customers.
- [ ] Add/remove wishlist items.
- [ ] Display unavailable or changed-price cart items clearly.

## 4.4 Checkout and order placement
- [ ] Select delivery address.
- [ ] Show order summary, item prices, seller discounts, delivery charges and final total.
- [ ] Recalculate prices and validate stock on the backend; never trust totals sent by Angular.
- [ ] Create an order using an idempotent checkout operation to prevent duplicate orders.
- [ ] Store order-item price, product name/SKU and discount snapshots.
- [ ] Handle multi-seller orders and seller-specific fulfilment groups.
- [ ] Define order/payment state transitions and reject invalid transitions.
- [ ] Return a clear checkout result to the customer.

---

# Phase 5 — Payments and financial operations

## 5.1 Razorpay integration
- [ ] Integrate Razorpay in test mode first.
- [ ] Create payment orders from trusted backend-calculated totals.
- [ ] Return the necessary checkout information to Angular.
- [ ] Verify payment signatures on the backend.
- [ ] Implement payment success and failure handling.
- [ ] Implement webhook endpoint and verify webhook signatures.
- [ ] Make webhook processing idempotent because providers can retry webhook delivery.
- [ ] Store payment attempts, provider references and transaction status.
- [ ] Handle delayed, duplicate and out-of-order payment notifications safely.
- [ ] Ensure order state changes only after verified payment/business events.
- [ ] Never store raw card details or sensitive payment credentials.

## 5.2 Commission and seller earnings
- [ ] Configure platform commission rules (percentage and/or fixed fee as appropriate).
- [ ] Calculate commission per seller order/line item using an explicit rule.
- [ ] Store commission and seller-earning snapshots at the appropriate transaction point.
- [ ] Show seller sales, commission deductions and net earnings.
- [ ] Maintain a financial ledger/transaction history rather than relying only on mutable totals.
- [ ] Track pending, eligible and paid seller balances.
- [ ] Implement admin views for commission configuration and financial reconciliation.
- [ ] Define a manual or simulated payout workflow for the learning project; do not claim actual automated bank payouts unless a provider integration is implemented.

## 5.3 Seller subscription (optional extension)
- [ ] Decide whether OmniMart uses commission-only, subscription plans, or both.
- [ ] If subscription is included, define plans, billing period, renewal, expiry and entitlements.
- [ ] Restrict plan changes and subscription administration to authorized roles.
- [ ] Track subscription payment state and failed renewal handling.

---

# Phase 6 — Orders, fulfilment and delivery

## 6.1 Order management
- [ ] Customer order history and order details.
- [ ] Seller order list limited to that seller's items/fulfilment groups.
- [ ] Seller accepts or rejects orders where the business flow requires acceptance.
- [ ] Admin order search and operational view.
- [ ] Define valid order state transitions (for example: placed, confirmed, processing, shipped, delivered, cancelled).
- [ ] Store state-change history with actor, timestamp and reason.
- [ ] Implement cancellation rules based on order/payment/fulfilment state.
- [ ] Handle partial fulfilment or partial cancellation only if required by the multi-seller model.
- [ ] Use idempotency and transaction boundaries for critical order operations.

## 6.2 Delivery and tracking
- [ ] Define delivery assignment and delivery status model.
- [ ] Start with simulated delivery-agent assignment/location updates if a real delivery app is out of scope.
- [ ] Collect or simulate delivery-agent coordinates.
- [ ] Store latest delivery location and relevant tracking history.
- [ ] Calculate straight-line distance with Haversine when useful; distinguish it from road distance/ETA.
- [ ] Use a routing provider for road routes/ETA rather than pretending straight-line distance is road distance.
- [ ] Display delivery status and location on the customer UI.
- [ ] Use polling for periodic updates initially.
- [ ] Evaluate SSE for one-way server-to-client status/location updates if polling becomes inefficient.
- [ ] Add proof-of-delivery metadata or attachment if useful.

## 6.3 Minimal returns and refunds (practical; replacements excluded)
- [ ] Allow a customer to request a return for an eligible delivered order item within a configurable return window.
- [ ] Capture a return reason and optional customer description.
- [ ] Enforce customer ownership and return eligibility on the backend; reject duplicate or out-of-window requests.
- [ ] Allow an authorized admin/support user to approve or reject the request with a recorded reason.
- [ ] Implement a small return state machine: `REQUESTED`, `APPROVED`, `REJECTED`, `RECEIVED`, `REFUND_PENDING`, `REFUNDED` (adapt only if the chosen flow requires fewer states).
- [ ] For the learning project, let an authorized admin manually mark an approved item as received/inspected; no courier pickup integration is required.
- [ ] Initiate a Razorpay test-mode refund only after the return is accepted/received according to the defined policy.
- [ ] Verify and process refund webhooks safely; make refund initiation and webhook handling idempotent.
- [ ] Track refund status separately from the original payment status and retain provider refund references.
- [ ] Restore inventory only after the returned item is received and confirmed resellable; record the inventory adjustment.
- [ ] Keep return history, actor, timestamps and reasons for auditability.
- [ ] **Theory only:** Understand replacement/exchange workflows, reverse logistics, pickup scheduling and partial returns across multi-item orders.

> Keep this deliberately small: one customer return request, an admin decision, a manual received/inspection step and a test-mode refund. This is enough to practise state machines, authorization, payment reversal, idempotency and inventory consistency without building a full reverse-logistics system.

---

# Phase 7 — Reviews, ratings and customer support

## 7.1 Product reviews and ratings
- [ ] Allow eligible customers to review products they purchased.
- [ ] Decide whether a review is allowed only after delivery.
- [ ] Enforce one review per customer per product/order according to the chosen policy.
- [ ] Store rating, review text, timestamps and moderation status.
- [ ] Calculate/display average rating and review count.
- [ ] Support review editing/deletion according to policy.
- [ ] Allow admins to hide or moderate abusive/spam reviews.
- [ ] Prevent sellers from editing customer reviews.

## 7.2 Customer support
- [ ] Customer can create a support ticket linked to an order when relevant.
- [ ] Ticket category, subject, description, priority and status.
- [ ] Support staff can assign, respond to and update tickets.
- [ ] Customer can view ticket history and status.
- [ ] Restrict ticket access to the customer and authorized support staff.
- [ ] Maintain an audit/history trail for ticket status changes.
- [ ] Optional AI assistance for ticket classification or suggested responses, with human review.

---

# Phase 8 — Notifications and scheduled processing

## 8.1 Email notifications only
- [ ] Configure an email provider/SMTP integration for development and deployment.
- [ ] Email verification and password-reset emails.
- [ ] Order placed/confirmed/cancelled emails.
- [ ] Payment success/failure emails where appropriate.
- [ ] Shipment and delivery status emails.
- [ ] Seller new-order notifications.
- [ ] Support-ticket update emails.
- [ ] Use reusable email templates.
- [ ] Send emails asynchronously where appropriate (Kafka/background worker).
- [ ] Implement retry and failure handling without sending duplicate emails.
- [ ] Store notification delivery status where useful; do not log secrets or sensitive content.

## 8.2 Spring Scheduler
- [ ] Learn `@Scheduled` and cron expressions.
- [ ] Implement one practical scheduled task, such as expiring old seller discounts or marking overdue operational records.
- [ ] Understand time zones, scheduling configuration and overlapping executions.
- [ ] Make scheduled tasks idempotent.
- [ ] Understand that multiple service replicas can run the same scheduled task; use a coordination/locking strategy if duplicate execution would be harmful.

## 8.3 Spring Batch — one focused practical implementation
- [ ] Understand what batch processing is and when it is preferable to processing a request synchronously.
- [ ] Learn the core Spring Batch concepts: `Job`, `Step`, `ItemReader`, `ItemProcessor`, `ItemWriter`, `JobParameters` and execution metadata.
- [ ] Build one practical job: import products from a CSV file into the catalogue, or generate a seller sales statement. Prefer the CSV import as the first exercise.
- [ ] Process records in chunks rather than loading the entire file into memory.
- [ ] Validate records and capture rejected/invalid rows with useful error information.
- [ ] Understand job restartability and prevent accidental duplicate imports when a job is retried.
- [ ] Trigger the job manually through a protected admin endpoint initially; optionally trigger it using Spring Scheduler later.
- [ ] Do not use Spring Batch for ordinary CRUD requests or introduce it into every service.

> **Is it easy?** A small Spring Batch job is manageable, but it has more concepts than a basic `@Scheduled` method. It is useful for enterprise backend work involving large imports, exports and periodic reports, so one focused implementation is worthwhile. Spring Scheduler triggers work at a time/interval; Spring Batch manages the actual multi-step, chunk-oriented and restartable processing. They can be used together, but neither requires the other.

---

# Phase 9 — Media and file management

## 9.1 Media module inside `product-service` with MySQL BLOB storage
- [ ] Build media handling in an isolated package (`com.omnimart.product.media`) with its own `media_files` table (never store BLOB columns directly on the `products` table). Keep it decoupled so it can be extracted into a standalone Media Service later if needed.
- [ ] Store file bytes using an appropriate BLOB type; choose `MEDIUMBLOB` or `LONGBLOB` based on enforced upload limits.
- [ ] Store metadata such as media ID, original filename, content type, size, owner, visibility and creation time.
- [ ] Implement upload, download and delete APIs.
- [ ] Return media IDs to Product/User/Seller services; other services should store references, not duplicate file bytes.
- [ ] Implement public access for public product images and authorization for private seller/customer documents.
- [ ] Validate file size, extension and actual content type; do not trust the supplied filename or MIME type.
- [ ] Generate server-side identifiers and safe filenames.
- [ ] Configure upload limits in Spring Boot and review MySQL `max_allowed_packet`.
- [ ] Stream larger downloads rather than loading arbitrarily large files into application memory.
- [ ] Configure persistent database storage and automated backups; a Docker volume alone is not a backup.
- [ ] Document that MySQL BLOB storage is acceptable for this project's controlled scale but increases database size, backup time and database I/O.
- [ ] Keep large video storage out of the initial scope or enforce strict limits.

---

# Phase 10 — Microservices communication and distributed systems

## 10.1 Synchronous communication
- [ ] Implement service-to-service calls using Spring `RestClient`.
- [ ] Configure service base URLs externally.
- [ ] Apply connection/read timeouts.
- [ ] Handle downstream 4xx/5xx responses and network failures.
- [ ] Avoid long synchronous chains across many services.
- [ ] Use Resilience4j circuit breaker, retry and bulkhead selectively.
- [ ] Understand retry safety and idempotency; do not blindly retry non-idempotent operations.

## 10.2 Kafka and event-driven communication
- [ ] Understand topics, partitions, producers, consumers, consumer groups and offsets.
- [ ] Publish domain events for meaningful state changes.
- [ ] Consume events asynchronously in the services that need them.
- [ ] Design event payloads with IDs, event type, timestamp and schema/version considerations.
- [ ] Make consumers idempotent.
- [ ] Handle retries and dead-letter topics/queues.
- [ ] Understand at-least-once delivery and why duplicate event handling matters.
- [ ] Understand ordering guarantees and partition keys.
- [ ] Implement one reliable data-publishing flow using the Transactional Outbox Pattern.
- [ ] Implement eventual consistency and explain it with a real OmniMart flow.
- [ ] Understand saga orchestration/choreography conceptually; implement only if a real multi-service transaction needs it.

## 10.3 Redis
- [ ] Connect Spring Boot to Redis.
- [ ] Cache frequently accessed catalogue/category data where beneficial.
- [ ] Configure TTL and cache invalidation/update strategy.
- [ ] Understand cache-aside pattern.
- [ ] Avoid treating cached price/stock as authoritative during checkout.
- [ ] Use Redis for a suitable short-lived use case if needed (for example, rate limiting or temporary state).
- [ ] Understand Redis failure behaviour and graceful fallback to the primary database.

## 10.4 Elasticsearch (development only)
- [ ] Understand index, document, mapping, analyzer, inverted index and relevance score.
- [ ] Run Elasticsearch locally using Docker only when working on search.
- [ ] Implement a basic product-search adapter for development.
- [ ] Keep the same Search API/DTO contract for Elasticsearch and MySQL FULLTEXT.
- [ ] Configure the selected implementation through an explicit application property/profile.
- [ ] Do not require Elasticsearch in production deployment.
- [ ] Understand that matching and relevance can differ between the two implementations.

---

# Phase 11 — Backend testing and quality

> Backend testing is in scope. Frontend unit testing is intentionally not required for this project.

## 11.1 Unit testing
- [ ] Learn JUnit 5 test structure, assertions, lifecycle and parameterized tests.
- [ ] Unit-test service business logic.
- [ ] Use Mockito to mock external dependencies/repositories where appropriate.
- [ ] Test success, validation, failure and boundary cases.
- [ ] Test authorization/business rules at service boundaries where practical.

## 11.2 Integration testing
- [ ] Use `@SpringBootTest` for selected application integration tests.
- [ ] Test REST endpoints with MockMvc or the suitable Spring test client.
- [ ] Use Testcontainers for MySQL integration tests.
- [ ] Test database constraints, transactions and repository queries against a real MySQL container.
- [ ] Add Kafka/Redis Testcontainers tests only for important integration flows that use those systems.
- [ ] Test payment webhook signature validation and duplicate webhook handling.
- [ ] Test critical order, inventory and payment state transitions.
- [ ] Keep tests deterministic; avoid depending on real third-party services.

## 11.3 Quality and security checks
- [ ] Validate request payloads and reject invalid input.
- [ ] Test object-level authorization and cross-user access attempts.
- [ ] Protect against mass assignment and unsafe data binding.
- [ ] Avoid exposing internal exception details or secrets in API responses/logs.
- [ ] Review SQL query performance and indexes for important endpoints.
- [ ] Test concurrency-sensitive inventory and checkout operations.

---

# Phase 12 — API documentation and observability

## 12.1 API documentation
- [ ] Add OpenAPI/Swagger documentation to each backend service.
- [ ] Document request/response DTOs, validation rules and error responses.
- [ ] Document authentication requirements and role/permission requirements.
- [ ] Document important event payloads separately from HTTP APIs.
- [ ] Keep examples useful and current.

## 12.2 Actuator and metrics
- [ ] Add Spring Boot Actuator.
- [ ] Configure health, readiness and liveness endpoints appropriately.
- [ ] Restrict sensitive management endpoints.
- [ ] Add Micrometer metrics for HTTP requests, JVM, database and application-specific operations.
- [ ] Understand counters, gauges, timers and percentiles.
- [ ] Monitor error rates, latency, resource use and message-consumer health.
- [ ] Add a metrics backend/dashboard later if needed; understand the role of Prometheus/Grafana.
- [ ] Add centralized log collection as a deployment-stage learning item.
- [ ] Use correlation IDs to follow requests across services.

---

# Phase 13 — Admin and platform operations

## 13.1 Admin dashboard and operations
- [ ] Dashboard with useful marketplace KPIs: orders, revenue, sellers, customers and product activity.
- [ ] Customer search, profile/status view and account suspension/reactivation.
- [ ] Seller application review, approval, rejection and suspension.
- [ ] Product moderation and flagged-listing review.
- [ ] Order search and operational order details.
- [ ] Payment and refund-status visibility.
- [ ] Commission and seller-earning visibility.
- [ ] Support-ticket queue and assignment.
- [ ] Manage categories and selected platform configuration.
- [ ] Audit log for sensitive admin actions.
- [ ] Enforce admin permissions by task; avoid giving every admin role unrestricted access.

## 13.2 Reporting and analytics
- [ ] Seller sales summary by date range.
- [ ] Admin order/revenue summary by date range.
- [ ] Product performance and inventory summary.
- [ ] Commission and seller payable summary.
- [ ] Use database aggregation or reporting queries appropriate to the dataset.
- [ ] Consider Spring Batch for large periodic reports rather than expensive synchronous requests.

---

# Phase 14 — Frontend implementation (AI-assisted)

> The frontend should have a polished, responsive, consistent UI. Use AI coding tools to accelerate layout and component work. Focus personal learning time on API integration, state flow, debugging and performance rather than building a complex frontend architecture.

## 14.1 Shared frontend foundations
- [ ] Establish consistent design tokens, typography, spacing, colours and reusable UI patterns.
- [ ] Build responsive layouts for desktop, tablet and mobile.
- [ ] Add loading, empty, error, success and permission-denied states.
- [ ] Implement route guards and role-aware navigation; backend remains the security authority.
- [ ] Centralize API clients/interceptors and handle authentication expiry.
- [ ] Use typed API models and consistent error handling.
- [ ] Use Angular Signals for local/component state and derived UI state.
- [ ] Use RxJS where appropriate for HTTP streams, async composition and event streams.
- [ ] Apply lazy loading and sensible change-detection/performance practices.
- [ ] Do not introduce NgRx.
- [ ] No frontend unit-testing requirement for this project.

## 14.2 Customer UI
- [ ] Home page and category navigation.
- [ ] Product listing, search, filters and sorting.
- [ ] Product details, variants, reviews and ratings.
- [ ] Cart and wishlist.
- [ ] Address book and checkout.
- [ ] Razorpay checkout experience.
- [ ] Order history, order details and delivery tracking.
- [ ] Profile and account settings.
- [ ] Responsive layouts and accessible interaction states.

## 14.3 Seller UI
- [ ] Seller onboarding and store profile.
- [ ] Product and variant management.
- [ ] Image/document upload.
- [ ] Inventory management.
- [ ] Seller-created discount management.
- [ ] Order processing and status updates.
- [ ] Sales, commission and earnings dashboard.
- [ ] Support and account settings.

## 14.4 Admin UI
- [ ] Admin dashboard and KPI views.
- [ ] Customer and seller management.
- [ ] Product moderation.
- [ ] Order and payment operations.
- [ ] Commission and seller financial views.
- [ ] Support-ticket management.
- [ ] Audit-log and platform-configuration views.

---

# Phase 15 — DevOps, containers and cloud deployment

## 15.1 Docker and local development
- [ ] Write a multi-stage Dockerfile for each backend service.
- [ ] Build and run Angular applications in containers where appropriate.
- [ ] Understand image layers, caching, tagging and registries.
- [ ] Create Docker Compose for local infrastructure and selected services.
- [ ] Use named volumes for persistent local MySQL/Redis/Kafka data where appropriate.
- [ ] Configure service networking and environment variables.
- [ ] Add health checks and sensible startup dependencies.
- [ ] Keep local development profiles separate from production configuration.
- [ ] Understand that persistent volumes are not a backup and plan database backups separately.

## 15.2 GitHub Actions and GHCR
- [ ] Create CI workflows for backend build and tests.
- [ ] Create frontend build/lint workflow (no frontend unit-test requirement).
- [ ] Build Docker images in CI.
- [ ] Push versioned images to GitHub Container Registry.
- [ ] Use GitHub Actions secrets/variables safely.
- [ ] Understand workflow permissions and least privilege.
- [ ] Add pull-request validation and branch protection where available.
- [ ] Add deployment workflow after the target environment is ready.

## 15.3 Kubernetes — practical fundamentals
- [ ] Understand Pods, Deployments, Services and namespaces.
- [ ] Deploy a backend service and expose it internally using a Kubernetes Service.
- [ ] Configure ConfigMaps and Secrets.
- [ ] Configure readiness and liveness probes.
- [ ] Configure resource requests and limits.
- [ ] Understand replicas, rolling updates and rollbacks.
- [ ] Understand persistent volumes and storage classes conceptually.
- [ ] Understand ingress/load-balancer integration.
- [ ] Deploy only the components needed for a credible learning environment; avoid unnecessary cluster complexity.

## 15.4 AWS and deployment
- [ ] Understand VPC, public/private subnets, security groups and routing at a practical level.
- [ ] Understand EC2 and managed container/Kubernetes hosting options.
- [ ] Understand AWS Application Load Balancer and external traffic routing.
- [ ] Deploy the application using a realistic, cost-conscious environment.
- [ ] Configure DNS and HTTPS/TLS.
- [ ] Configure database persistence and automated backups.
- [ ] Store secrets outside source control.
- [ ] Understand scaling, health checks, deployment rollback and basic cost monitoring.
- [ ] Avoid leaving paid resources running unnecessarily.

---

# Phase 16 — AI and LLM integration

## 16.1 LLM API integration
- [ ] Integrate an LLM API from a backend service.
- [ ] Keep API keys on the backend and protect them as secrets.
- [ ] Design prompts and structured outputs for a real business use case.
- [ ] Handle timeouts, rate limits, failures and token/cost constraints.
- [ ] Validate model output before using it in business workflows.

## 16.2 Practical AI features
- [ ] Product discovery/shopping assistant using catalogue data.
- [ ] AI-assisted customer support ticket classification or response suggestions.
- [ ] Human approval for consequential support/admin actions.
- [ ] Do not let an LLM independently authorize refunds, payments, seller approvals or other sensitive operations.

## 16.3 RAG fundamentals
- [ ] Understand embeddings, chunking, vector similarity and retrieval.
- [ ] Build a small RAG demo over product/help/policy documentation.
- [ ] Understand vector database options and retrieval evaluation.
- [ ] Keep retrieved content and model output untrusted; enforce application authorization independently.

---

# Phase 17 — Optional extensions (only after core flows work)

- [ ] Platform-wide coupons/promotions in addition to seller-created discounts.
- [ ] Advanced product recommendations.
- [ ] Product comparison.
- [ ] Multi-language support.
- [ ] More advanced fraud/risk signals.
- [ ] Advanced search relevance, typo tolerance and autocomplete.
- [ ] More sophisticated delivery partner integration.
- [ ] Full return/replacement workflow (not currently planned).
- [ ] Distributed tracing with OpenTelemetry.
- [ ] Advanced performance/load testing.

---

# Suggested implementation order

The phases above describe scope, not a requirement to finish every item in numerical order. Build vertical slices that work end-to-end.

1. [ ] Foundation, database migrations and common API conventions.
2. [ ] Identity, JWT, OAuth2 and authorization.
3. [ ] Seller onboarding, stores, catalogue and inventory.
4. [ ] Customer catalogue, product details, search, cart and wishlist.
5. [ ] Address management, checkout, orders and Razorpay test integration.
6. [ ] Seller order management, commission calculation and admin operations.
7. [ ] Email notifications, reviews, support tickets and the minimal return/refund workflow.
8. [ ] Media module (`media_files` BLOB storage) inside `product-service`.
9. [ ] Kafka events, Redis caching, Resilience4j and outbox reliability.
10. [ ] Delivery tracking with polling/SSE and map integration.
11. [ ] Spring Batch CSV import exercise, backend tests, API documentation, Actuator and metrics.
12. [ ] Docker, GitHub Actions, GHCR, Kubernetes and AWS deployment.
13. [ ] AI/LLM and RAG features.
14. [ ] Optional extensions only if time and project needs justify them.

---

# Definition of done

A feature is not complete merely because its UI or endpoint exists. For each important business feature, verify:

- [ ] The business rules are implemented on the backend.
- [ ] Request validation and authorization are enforced server-side.
- [ ] Database constraints and transaction boundaries are appropriate.
- [ ] Failure and duplicate-request scenarios are handled.
- [ ] Important business logic has backend tests.
- [ ] API contract and error responses are documented.
- [ ] Logs/metrics are sufficient to troubleshoot the flow.
- [ ] The UI integrates with the real API and has loading/error/empty states.

**Scope guard:** Keep the core marketplace shippable. Treat optional extensions and advanced infrastructure as learning opportunities, not blockers for completing the main product.

---

**OmniMart — Everything. One Marketplace.**

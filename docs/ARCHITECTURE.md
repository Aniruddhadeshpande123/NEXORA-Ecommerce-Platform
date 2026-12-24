# NEXORA — System Architecture

## 1. Overview

NEXORA is an electronics e-commerce portfolio application that evolved from a layered monolith into a set of Spring Boot microservices. The React storefront supports guest browsing, authenticated customer checkout and administrative operations. Docker Compose provides a repeatable local runtime.

## 2. System architecture

```mermaid
flowchart TD
    B[Browser] --> F[React / Nginx :80]
    F --> G[API Gateway :8085]
    G --> A[Auth Service :8081]
    G --> P[Product Service :8082]
    G --> O[Order Service :8083]
    G --> Y[Payment Service :8084]
    P --> A
    O --> A
    Y --> A
    O --> P
    Y --> O
    Y --> R[Razorpay Test API]
    A --> AD[(Auth schema)]
    P --> PD[(Product schema)]
    O --> OD[(Order schema)]
    Y --> YD[(Payment schema)]
```

The four schemas run on one MySQL 8.4 container in the local environment. They are logically separated, not four independent database servers. The gateway is a custom Spring Boot HTTP routing application rather than Spring Cloud Gateway.

## 3. Service responsibilities

| Component | Responsibility |
|---|---|
| React / Nginx | Storefront, cart, customer pages, admin dashboard and reverse proxy |
| API Gateway | Route public API requests to the appropriate service |
| Auth Service | Registration, login, JWT validation, identity and admin customer queries |
| Product Service | Catalog, product CRUD, stock reservations and inventory consistency |
| Order Service | Server-side pricing, checkout, order lifecycle and compensation |
| Payment Service | Razorpay test orders, payment verification and order synchronization |
| MySQL | Persistent storage for the four service schemas |

## 4. Database ownership

| Schema | Main tables |
|---|---|
| `nexora_auth_db` | `users` |
| `nexora_product_db` | `products`, `stock_reservations` |
| `nexora_order_db` | `orders`, `order_items` |
| `nexora_payment_db` | `payments` |

Services own their data and communicate through HTTP APIs. Cross-service references such as product IDs and order IDs are logical references rather than shared ORM relationships. Order items retain product and pricing snapshots. Separate database users restrict each service to its own schema.

## 5. Authentication and authorization

```mermaid
sequenceDiagram
    participant C as Client
    participant G as Gateway
    participant A as Auth Service
    participant S as Protected Service
    C->>G: POST /api/auth/login
    G->>A: Login request
    A->>A: Verify BCrypt password hash
    A-->>C: JWT and account details via gateway
    C->>G: Request with Bearer JWT
    G->>S: Forward authorization header
    S->>A: Validate identity via /api/auth/me
    A-->>S: Current identity and role
    S->>S: Enforce role and ownership
    S-->>C: Response via gateway
```

Guests can browse the catalog without an account. Customer operations require the USER role; administrative operations require ADMIN. Frontend route guards improve navigation but backend authorization is the security boundary. Internal inventory and payment-confirmation calls use a separate shared service secret. Secrets are supplied through environment variables and must not be committed.

## 6. Order and inventory workflow

```mermaid
flowchart TD
    A[Customer checkout] --> B[Validate request and calculate prices]
    B --> C[Persist order and item snapshots]
    C --> D[Reserve stock through Product Service]
    D --> E{Reservations successful?}
    E -->|No| F[Compensate reservations and recover failed order]
    E -->|Yes| G{Payment method}
    G -->|COD| H[Confirmed order]
    G -->|Razorpay| I[Pending payment]
    I -->|Verified payment synchronized| H
    H --> J[Processing]
    J --> K[Shipped]
    K --> L[Delivered]
    H -->|Eligible COD cancellation| M[Release stock and cancel]
```

The Order Service calculates prices and shipping from server-side data. A customer-scoped request ID protects against duplicate order creation. The Product Service uses transactional locking and order/product reservation records to prevent repeated stock deductions. Reservations are confirmed during fulfillment before shipping; eligible cancellation releases reserved inventory.

The order workflow uses Saga-style compensating operations instead of a distributed database transaction. Scheduled recovery retries supported incomplete compensation and cancellation operations. This is a local, single-instance implementation, not a general-purpose distributed Saga framework.

## 7. Online payment workflow

```mermaid
sequenceDiagram
    participant C as Customer
    participant O as Order Service
    participant P as Payment Service
    participant R as Razorpay Test API
    C->>O: Place online order
    O-->>C: Pending order with reserved stock
    C->>P: Create payment order
    P->>O: Validate ownership and amount
    P->>R: Create provider order
    R-->>P: Provider order ID
    P-->>C: Checkout configuration
    C->>R: Complete simulated payment
    C->>P: Submit payment verification details
    P->>P: Verify signature and stored references
    P->>R: Verify captured payment details
    P->>P: Persist verified PAID record
    P->>O: Confirm payment internally
    O-->>P: Confirmed order
    P-->>C: Payment synchronization result
```

Client requests in this diagram travel through the API Gateway. Payment verification checks the signature, ownership, provider identifiers, amount, currency and captured status. Unique provider identifiers and idempotent verification protect against repeated processing. If a verified payment is saved but the Order Service is unavailable, scheduled synchronization retries the confirmation. A successful payment and a synchronized order are distinct states.

Razorpay is restricted to Test Mode. Automated refunds, provider webhooks and complete recovery of abandoned checkout sessions are not implemented.

## 8. Public API routing

| Prefix | Destination |
|---|---|
| `/api/auth`, `/api/admin/customers` | Auth Service |
| `/api/products`, `/api/categories` | Product Service |
| `/api/orders`, `/api/admin/orders` | Order Service |
| `/api/payments`, `/api/admin/payments` | Payment Service |

Internal service endpoints are not exposed by the public gateway routing rules. The gateway forwards selected headers and applies request size, routing and timeout constraints. Admin order status updates use a JSON request body. Admin payment filtering and summary calculations are performed by the frontend using the admin payment list.

## 9. Docker runtime

| Container | Internal port |
|---|---:|
| frontend | 80 |
| api-gateway | 8085 |
| auth-service | 8081 |
| product-service | 8082 |
| order-service | 8083 |
| payment-service | 8084 |
| mysql | 3306 |

Only the frontend is published to the host at `127.0.0.1:3000`. Nginx proxies `/api/` requests to the gateway. Docker service names provide internal DNS resolution. MySQL data persists in a named volume. Multi-stage Docker builds package the frontend and Java applications separately.

After configuring a private `.env` using `.env.example`, start the application from the repository root:

```bash
docker compose up -d --build
docker compose ps
```

Open `http://localhost:3000` once services are ready. Initial startup may take time. A fresh database does not contain the developer's private catalog, accounts or order history. Use the README setup guidance to configure demonstration data. Stop services with `docker compose down`; do not remove the database volume unless intentional data deletion is required.

## 10. Design trade-offs and limitations

- Service separation makes responsibilities clearer but introduces network failures and cross-service consistency challenges.
- A single MySQL instance simplifies local development but is a shared infrastructure dependency.
- Transactional locking and compensation address selected inventory and order failure cases; multi-instance coordination and comprehensive distributed recovery require further work.
- The custom gateway is suitable for this demonstration, not a substitute for a hardened production gateway.
- JWT sessions and shared internal secrets require additional lifecycle management and deployment hardening for public use.
- Product archiving, automated refunds, webhook reconciliation, CI/CD, observability and load testing are future improvements.
- Product images without verified redistribution rights and private database backups are excluded from public publication.

## 11. Validation

The developer reported ten successful manual Docker functional checks on December 23, 2026: catalog/images, search/filtering, product details, cart quantities, customer login, COD checkout, Razorpay test checkout, order tracking, personal admin login and administrative order management. These results describe the tested local environment, not comprehensive automated regression, security or production-readiness certification.

See the [project README](../README.md) for the feature overview and installation instructions.

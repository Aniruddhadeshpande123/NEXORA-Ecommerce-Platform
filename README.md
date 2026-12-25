# NEXORA — Microservices-Based E-Commerce Platform

A Java-based electronics e-commerce portfolio application with a React storefront, independently structured Spring Boot services, secure checkout, inventory reservations and Docker Compose orchestration.


![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Razorpay](https://img.shields.io/badge/Razorpay-072654?style=for-the-badge&logo=razorpay&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)


## Overview

NEXORA demonstrates the evolution of a layered monolithic application into a microservices-based system. Guests can browse products; authenticated customers can place and track orders; administrators can manage products, customers, orders and payment records.


## Project Demonstration

Watch the complete walkthrough of NEXORA, covering customer and admin functionality, secure checkout, microservices architecture, and Docker-based deployment.

[![NEXORA Project Demonstration](https://img.youtube.com/vi/MhH5Z85QyuM/maxresdefault.jpg)](https://youtu.be/MhH5Z85QyuM)

[Watch the full demonstration on YouTube](https://youtu.be/MhH5Z85QyuM)


## Features

- Product browsing, search, categories, details and shopping cart
- JWT authentication, BCrypt password hashing and role-based authorization
- Cash on Delivery and Razorpay Test Mode checkout
- Server-side pricing, inventory reservations and duplicate-request safeguards
- Order history, tracking and eligible COD cancellation
- Admin dashboard, product management, customer search and payment monitoring
- Saga-style compensation and retry of eligible failed inter-service operations

## Architecture

```mermaid
flowchart TD
    B[Browser] --> F[React / Nginx :3000]
    F --> G[API Gateway :8085]
    G --> A[Auth :8081]
    G --> P[Product :8082]
    G --> O[Order :8083]
    G --> Y[Payment :8084]
    A --> AD[(Auth schema)]
    P --> PD[(Product schema)]
    O --> OD[(Order schema)]
    Y --> YD[(Payment schema)]
    O --> P
    Y --> O
    Y --> R[Razorpay Test API]
```

The four business services own separate schemas within one MySQL container. The gateway is a custom Spring Boot HTTP routing application, not Spring Cloud Gateway. Services use synchronous REST communication; protected internal operations use a shared service secret. The diagram omits some authentication calls for readability.

## Technology stack

| Layer | Technology |
|---|---|
| Frontend | React, JavaScript, Vite, Axios, React Router |
| Backend | Java 21, Spring Boot 3.5.16, Maven |
| Security | Spring Security, JWT, BCrypt |
| Persistence | MySQL 8.4 (Docker), Spring Data JPA, Hibernate |
| Payments | Razorpay Test Mode |
| Infrastructure | Docker, Docker Compose, Nginx |
| Development | Git, GitHub, Postman |

## Services and data ownership

| Service | Internal port | Schema / responsibility |
|---|---:|---|
| Auth | 8081 | `nexora_auth_db` — users and roles |
| Product | 8082 | `nexora_product_db` — products and stock reservations |
| Order | 8083 | `nexora_order_db` — orders and order items |
| Payment | 8084 | `nexora_payment_db` — payment records |
| API Gateway | 8085 | Routing and CORS |
| Frontend | 80 | React static assets and reverse proxy; host port 3000 |
| MySQL | 3306 | Four schemas, persistent named volume |

## Run locally with Docker

Prerequisites: Git, Docker Desktop or Docker Engine with Compose, and Razorpay Test Mode credentials. Allocate sufficient memory for five JVM applications and MySQL.

```bash
git clone https://github.com/Aniruddhadeshpande123/NEXORA-Ecommerce-Platform.git
cd NEXORA-Ecommerce-Platform
```

Copy `.env.example` to `.env` (PowerShell: `Copy-Item .env.example .env`). Fill in all required values privately:

| Variables | Purpose |
|---|---|
| `MYSQL_ROOT_PASSWORD` | MySQL root password |
| `AUTH_DB_PASSWORD`, `PRODUCT_DB_PASSWORD`, `ORDER_DB_PASSWORD`, `PAYMENT_DB_PASSWORD` | Separate database credentials |
| `AUTH_JWT_SECRET` | Base64-encoded signing key containing at least 32 random bytes |
| `INTERNAL_SERVICE_SECRET` | Strong random inter-service secret |
| `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET` | Test Mode credentials only |

Use strong alphanumeric database passwords compatible with the initialization script. Never commit `.env`, private database dumps or credentials.

```bash
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Open **http://localhost:3000** after services have initialized. A transient gateway error can occur during startup; allow services to become ready and retry.

A fresh installation starts with empty application data. Register a customer through the UI. For local administration, promote a deliberately created account to ADMIN in the auth schema using authorized database access, then log in again. Add products through the admin dashboard. No default public admin password or private development database is distributed. Product images without verified redistribution rights are excluded; use licensed assets or placeholders.

```bash
docker compose logs --tail=100
docker compose stop
docker compose up -d
```

The named MySQL volume preserves data across ordinary stops and restarts. Do not use `docker compose down -v` unless intentionally deleting local data. The frontend is bound to localhost; this is not a public deployment.

## API overview

All paths below are relative to the local frontend origin. Administrative endpoints require ADMIN; customer order and payment operations require USER.

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register |
| POST | `/api/auth/login` | Authenticate |
| GET | `/api/auth/me` | Current identity |
| GET | `/api/products` | Browse/search/filter |
| GET | `/api/products/{id}` | Product details |
| GET | `/api/categories` | Categories |
| POST | `/api/products` | Admin create |
| PUT / DELETE | `/api/products/{id}` | Admin update/delete |
| POST / GET | `/api/orders` | Place/list customer orders |
| GET | `/api/orders/{id}` | Owned order details |
| POST | `/api/orders/{id}/cancel` | Eligible cancellation |
| POST | `/api/payments/create-order` | Create/reuse payment order |
| POST | `/api/payments/verify` | Verify payment |
| GET | `/api/admin/customers` | Customer list |
| GET | `/api/admin/customers/count` | Customer count |
| GET | `/api/admin/customers/search?keyword=...` | Customer search |
| GET | `/api/admin/orders` | Admin order list |
| PUT | `/api/admin/orders/{id}/status` | Update status with JSON body `{"status":"PROCESSING"}` |
| GET | `/api/admin/payments` | Payment list |

Admin payment filtering and summary calculations are performed in the frontend using the payment list.

## Order and payment workflow

The Order Service calculates prices on the server, stores item snapshots and reserves stock through the Product Service. Customer-scoped request IDs prevent duplicate order creation for the same request. Eligible COD orders are confirmed after reservations succeed. Failed reservation workflows use compensating releases and scheduled recovery.

Online orders remain pending until payment verification succeeds. The Payment Service verifies the signature and provider payment details, including amount and currency, persists the paid record and requests order confirmation. A scheduled retry handles eligible paid records whose order synchronization failed. Inventory is confirmed before shipping. These safeguards are not a distributed ACID transaction or a guarantee of exactly-once execution under all failures.

## Testing

Manual Docker functional testing reported by the developer on December 23, 2026: 10/10 checks passed.

| Check | Result |
|---|---|
| Catalog and images | Pass |
| Search and category filtering | Pass |
| Product details | Pass |
| Cart and quantity changes | Pass |
| Customer login | Pass |
| COD checkout | Pass |
| Razorpay test payment | Pass |
| Order history and tracking | Pass |
| Personal admin login | Pass |
| Admin dashboard and order management | Pass |

Additional development checks covered authorization, inventory reservation concurrency, duplicate payment verification and service recovery. These are development validation results, not a comprehensive automated regression suite or security audit.

## Project structure

```text
NEXORA-Ecommerce-Platform/
  frontend/
  backend/                     # Earlier monolithic implementation
  microservices/
    auth-service/
    product-service/
    order-service/
    payment-service/
    api-gateway/
  docker/mysql/
  docker-compose.yml
  .env.example
  README.md
```

## Current limitations and future work

- Educational local portfolio application; not production-ready.
- Razorpay Test Mode only; automated refunds and payment webhooks are not implemented.
- Interrupted browser sessions and uncertain provider operations require additional reconciliation.
- Single-instance service assumptions and one MySQL server; no high-availability guarantee.
- Cloud deployment, TLS hardening, observability, CI/CD and broader automated testing remain future work.
- Demonstration product data and private test records are not distributed as a database dump.
- Product archiving and licensed demo catalog assets are future improvements.


## Developer

**Aniruddha Deshpande** — 2026 engineering graduate, Java-focused software developer portfolio.

[GitHub profile](https://github.com/Aniruddhadeshpande123)

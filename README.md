# NEXORA - Full Stack E-Commerce Platform

A modern Java-based full-stack e-commerce platform featuring secure authentication, product management, inventory control, order processing, Razorpay payment integration and an administrative dashboard.

## Project Overview

NEXORA is a full-stack electronics e-commerce application developed using React.js, Java, Spring Boot and MySQL.

The platform integrates a responsive frontend with RESTful backend services, role-based authorization, transactional database operations and a payment gateway operating in Razorpay Test Mode.

The project demonstrates practical software engineering concepts through real-world e-commerce workflows.

## Key Features

### Customer Module

- User registration and login
- JWT-based authentication
- Product browsing, searching and category filtering
- Product details and shopping cart
- Product quantity management
- Cash on Delivery checkout
- Razorpay online payment integration in Test Mode
- Server-side payment signature verification
- Order history and status tracking
- Order cancellation with payment-related safeguards
- Automatic inventory restoration for eligible cancelled orders
- Responsive interface with 3D-inspired animations

### Admin Module

- Role-based administrative authentication
- Centralized administrative dashboard
- Product creation, modification and deletion
- Product inventory management
- Customer listing and searching
- Customer count and dashboard statistics
- Customer order management
- Order status updates
- Payment transaction monitoring
- Payment status filtering
- Payment summary and transaction statistics
- Protection against confirmation of unpaid online orders

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js 18.3.1, JavaScript, HTML5, CSS3 |
| Routing | React Router DOM 7.18.8 |
| Backend | Java, Spring Boot 3.5.16 |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL 8.0 |
| ORM | Spring Data JPA, Hibernate |
| API Integration | REST APIs, Axios |
| Payment Gateway | Razorpay Java SDK 1.4.10 |
| Frontend Build Tool | Vite 8.4.4 |
| Backend Build Tool | Maven |
| API Testing | Postman |
| Development Tools | IntelliJ IDEA, VS Code |
| Version Control | Git, GitHub |

## System Architecture

```text
React Frontend
      |
      | REST APIs / JSON / JWT
      |
Spring Boot Controllers
      |
   Service Layer -------- Razorpay Test API
      |
 Repository Layer
      |
 MySQL Database
```

NEXORA follows a layered, modular monolithic architecture with separation of presentation, business logic, security and data access responsibilities.

### Backend Modules

- Authentication and authorization
- Product management
- Customer management
- Order and inventory management
- Payment processing
- Administrative services
- Global exception handling

## Payment Integration

NEXORA supports two checkout options:

- Cash on Delivery (COD)
- Razorpay Online Payment (Test Mode)

### Online Payment Workflow

1. The customer adds products to the shopping cart.
2. The customer selects online payment during checkout.
3. The backend creates a pending order and calculates the payable amount.
4. The backend creates or reuses a Razorpay payment order.
5. The frontend opens the Razorpay Checkout interface.
6. The customer completes a simulated payment.
7. The backend verifies the payment signature and provider payment details.
8. The payment record is marked as PAID after successful verification.
9. The customer order is marked as CONFIRMED.
10. The customer receives an order confirmation.

### Payment Security

- Server-side payment amount calculation
- Server-side signature verification
- Payment ownership validation
- Razorpay payment status verification
- Payment amount and currency validation
- Duplicate payment verification safeguards
- Protection against payment ID reuse
- Protection against unauthorized payment operations
- Prevention of unpaid online order confirmation
- Cancellation restrictions for online orders with payment records
- Environment-based Razorpay credential configuration

**Note:** Razorpay operates exclusively in Test Mode. No real payment processing or financial settlement is supported.

## Database Design

The primary database tables include:

| Table | Purpose |
|---|---|
| users | Customer and administrator information |
| products | Product details, pricing and inventory |
| orders | Customer orders and order status |
| order_items | Individual products associated with orders |
| payments | Payment records and provider transaction references |

The application uses relational mappings, transactional order processing, database locking and inventory management.

### Payment Statuses

- PENDING
- PAID
- FAILED
- REFUND_PENDING
- REFUNDED

Refund-related statuses are defined for future extension. Automated refund processing is not currently implemented.

## REST API Endpoints

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/auth/register | Register customer |
| POST | /api/auth/login | Authenticate user |

### Products and Categories

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/products | Retrieve products |
| GET | /api/products/{id} | Retrieve product details |
| GET | /api/categories | Retrieve categories |
| POST | /api/products | Create product |
| PUT | /api/products/{id} | Update product |
| DELETE | /api/products/{id} | Delete product |

### Customer Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/orders | Place order |
| GET | /api/orders | Retrieve customer orders |
| GET | /api/orders/{id} | Retrieve customer order details |
| PUT | /api/orders/{id}/cancel | Cancel eligible order |

### Payment APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/payments/create-order | Create or reuse Razorpay payment order |
| POST | /api/payments/verify | Verify payment and confirm order |

### Admin APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/admin/customers | Retrieve customers |
| GET | /api/admin/customers/count | Retrieve customer count |
| GET | /api/admin/customers/search?keyword= | Search customers |
| GET | /api/admin/orders | Retrieve all orders |
| PUT | /api/admin/orders/{id}/status?status= | Update order status |
| GET | /api/admin/payments | Retrieve payment transactions |
| GET | /api/admin/payments?status=PAID | Filter payment transactions |
| GET | /api/admin/payments/summary | Retrieve payment statistics |

Administrative operations require the ADMIN role. Customer payment operations require the USER role.

## Security Implementation

- JWT-based authentication
- BCrypt password hashing
- Role-based access control
- Protected frontend routes
- Backend authorization
- Environment-based credential configuration
- Request validation
- Global exception handling
- Transactional inventory management
- Payment signature verification
- Payment ownership validation
- Sensitive file exclusion through Git ignore rules

## Project Structure

```text
NEXORA-Ecommerce-Platform/
|-- frontend/
|   |-- public/
|   |-- src/
|   |   |-- api/
|   |   |-- components/
|   |   |-- context/
|   |   |-- pages/
|   |-- index.html
|   |-- package.json
|   |-- package-lock.json
|-- backend/
|   |-- src/main/java/com/nexora/backend/
|   |   |-- config/
|   |   |-- controller/
|   |   |-- dto/
|   |   |-- entity/
|   |   |-- exception/
|   |   |-- repository/
|   |   |-- service/
|   |-- src/main/resources/
|   |   |-- application.properties
|   |-- pom.xml
|-- .gitignore
|-- README.md
```

## Installation and Setup

### Prerequisites

- Java 17 or later (Java 21 LTS recommended)
- Node.js 22.12 or later (supported LTS release recommended)
- npm
- MySQL 8.0
- Maven
- Git
- Razorpay Test Mode credentials

### Clone the Repository

```bash
git clone https://github.com/Aniruddhadeshpande123/NEXORA-Ecommerce-Platform.git
cd NEXORA-Ecommerce-Platform
```

### Backend Setup

1. Open the backend folder in IntelliJ IDEA.
2. Configure your local MySQL server.
3. Configure the following environment variables in the application run configuration.

| Environment Variable | Purpose |
|---|---|
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| JWT_SECRET | Base64-encoded JWT signing secret |
| ADMIN_EMAIL | Initial administrator email |
| ADMIN_PASSWORD | Initial administrator password |
| RAZORPAY_KEY_ID | Razorpay Test Mode Key ID |
| RAZORPAY_KEY_SECRET | Razorpay Test Mode Key Secret |

Use a securely generated Base64-encoded JWT signing key containing at least 32 random bytes.

Admin credentials are optional unless an administrator needs to be seeded.

Razorpay Test Mode credentials are required by the current backend configuration.

Never commit actual credentials, signing secrets or private configuration files to GitHub.

4. Run the Spring Boot application using IntelliJ IDEA or Maven.

```bash
cd backend
mvn spring-boot:run
```

Backend URL: http://localhost:8080

### Frontend Setup

From the repository root:

```bash
cd frontend
npm ci
npm run dev -- --port 5173 --strictPort
```

Frontend URL: http://localhost:5173

The backend must be running for API-dependent functionality.

### Production Build

Frontend:

```bash
cd frontend
npm run build
```

Backend, from the repository root:

```bash
cd backend
mvn clean package
```

Configure the required environment variables before running backend builds and tests.

## Product Categories

- Smartphones
- Laptops
- Audio
- Wearables
- Cameras
- Home & Living

## Testing and Validation

The application has undergone manual functional testing and API validation using Postman.

| Test Area | Result |
|---|---|
| Authentication and authorization | Passed |
| Product and inventory management | Passed |
| Customer management | Passed |
| COD checkout | Passed |
| Razorpay Test Mode checkout | Passed |
| Payment administration | Passed |
| Invalid payment signature rejection | Passed |
| Unauthorized payment access rejection | Passed |
| Unpaid order confirmation protection | Passed |
| Paid order cancellation protection | Passed |
| Payment security test suite | 9 of 10 checks passed |
| Duplicate verification replay test | Deferred |
| Post-upgrade application checks | 19 of 19 passed |
| Frontend production build | Passed |

### Frontend Dependency Security

The frontend dependencies were upgraded to address reported npm vulnerabilities.

```bash
npm audit
npm audit --omit=dev
```

Both commands reported zero known vulnerabilities during the dependency review on December 17, 2026.

These results reflect the npm advisory database at the time of testing and do not constitute a comprehensive application security audit.

## Current Limitations

- Razorpay integration supports Test Mode only.
- Automated refunds are not implemented.
- Webhook-based payment reconciliation is not implemented.
- Recovery of interrupted or abandoned payment sessions requires further development.
- Duplicate payment verification replay testing remains pending.
- The online payment selection currently uses a generic internal payment method representation.
- Product information, prices and ratings are demonstration data.
- Product images without verified redistribution permissions are excluded from the repository and may require local configuration.
- The application currently follows a modular monolithic architecture.
- The project is intended for local development and educational demonstration, not production payment processing.

## Future Enhancements

- Microservices architecture
- Docker containerization
- Cloud deployment
- Razorpay webhook integration
- Automated refund processing
- Payment reconciliation and recovery
- Advanced payment analytics
- AI-powered product recommendations
- Email and notification services
- Automated integration and regression testing
- CI/CD pipeline integration

## Developer

**Aniruddha Deshpande**

Computer Science and Engineering Graduate - 2026

Aspiring Software Developer | Java | Spring Boot | React.js | SQL

GitHub: https://github.com/Aniruddhadeshpande123

## Project Purpose

NEXORA demonstrates practical knowledge of full-stack software development, object-oriented programming, REST API design, secure authentication, relational database integration, transactional business logic, payment gateway integration and real-world e-commerce workflows.

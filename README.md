# NEXORA – Full Stack E-Commerce Platform

A modern, Java-based full-stack e-commerce application designed to deliver an interactive shopping experience with secure authentication, product management, inventory control and order tracking.

## Project Overview

NEXORA is a full-stack electronics e-commerce platform developed using React.js, Java, Spring Boot and MySQL. It integrates a modern frontend with RESTful backend services and a relational database.

## Key Features

### Customer Module

- User registration and login
- JWT-based authentication
- Product browsing, searching and filtering
- Product details and category management
- Shopping cart and quantity management
- Cash on Delivery checkout
- Order history and status tracking
- Order cancellation
- Automatic inventory restoration after cancellation
- Responsive interface with 3D-inspired animations

### Admin Module

- Role-based admin authentication
- Administrative dashboard
- Add, update and delete products
- Product inventory management
- Customer order management
- Order status updates
- Product and order statistics

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js, JavaScript, HTML5, CSS3 |
| Backend | Java, Spring Boot |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| API Integration | REST APIs, Axios |
| Build Tools | Maven, Vite |
| Development Tools | IntelliJ IDEA, VS Code, Postman |
| Version Control | Git, GitHub |

## System Architecture

```text
React Frontend
      |
   REST APIs
      |
Spring Boot Controllers
      |
   Service Layer
      |
 Repository Layer
      |
 MySQL Database
```

The application follows a layered, modular monolithic architecture with separation of presentation, business logic and data access responsibilities.

## Database Design

The primary database tables include:

- users
- products
- orders
- order_items

The application uses relational mappings, transactional order processing and inventory management.

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/auth/register | Register customer |
| POST | /api/auth/login | Authenticate user |
| GET | /api/products | Retrieve products |
| GET | /api/products/{id} | Retrieve product details |
| GET | /api/categories | Retrieve categories |
| POST | /api/products | Create product |
| PUT | /api/products/{id} | Update product |
| DELETE | /api/products/{id} | Delete product |
| POST | /api/orders | Place order |
| GET | /api/orders | Retrieve customer orders |
| PUT | /api/orders/{id}/cancel | Cancel order |
| GET | /api/admin/orders | Retrieve all orders |
| PUT | /api/admin/orders/{id}/status | Update order status |

Administrative operations require the appropriate admin role.

## Security Implementation

- JWT-based authentication
- BCrypt password hashing
- Role-based access control
- Protected frontend routes
- Backend authorization
- Environment-based credential configuration
- Request validation
- Transactional inventory management

## Project Structure

```text
NEXORA-Ecommerce-Platform/
├── frontend/
│   ├── public/
│   ├── src/
│   └── package.json
├── backend/
│   ├── src/
│   └── pom.xml
├── .gitignore
└── README.md
```

## Installation and Setup

### Prerequisites

- Java 17 or later
- Node.js 18 or later
- MySQL 8.0
- Maven
- Git

### Backend Setup

1. Open the backend folder in IntelliJ IDEA.
2. Configure your local MySQL server.
3. Configure the following environment variables in your application run configuration:

```text
DB_USERNAME
DB_PASSWORD
JWT_SECRET
ADMIN_EMAIL
ADMIN_PASSWORD
```

Use a securely generated Base64-encoded JWT signing key of at least 32 random bytes. Admin credentials are optional unless an administrator needs to be seeded.

4. Run the Spring Boot application.

Backend URL: http://localhost:8080

### Frontend Setup

Open a terminal inside the frontend folder:

```bash
npm install
npm run dev
```

Frontend URL: http://localhost:5173

### Production Build

Frontend:

```bash
npm run build
```

Backend:

```bash
mvn clean package
```

Configure the required environment variables before running backend tests and builds.

## Product Categories

- Smartphones
- Laptops
- Audio
- Wearables
- Cameras
- Home & Living

## Current Limitations

- Cash on Delivery is the currently supported payment method.
- Product information, prices and ratings are demonstration data.
- Product images without verified redistribution permissions are excluded from the repository.
- The application is intended for local development and educational demonstration.

## Future Enhancements

- Online payment gateway integration
- Microservices architecture
- Docker containerization
- Cloud deployment
- AI-powered product recommendations
- Email and notification services
- Advanced analytics
- CI/CD pipeline integration

## Developer

**Aniruddha Deshpande**

Computer Science and Engineering Graduate – 2026

Aspiring Software Developer | Java | Spring Boot | React.js | SQL

## Project Purpose

This project demonstrates practical knowledge of full-stack software development, REST API design, authentication, database integration, object-oriented programming and real-world e-commerce workflows.
# Product Service

## How to Run the Application

This application can be run either **using Docker (recommended)** or **locally with PostgreSQL**.

---

### Option 1: Run Using Docker (Recommended)

This is the easiest and fastest way to run the application. No local database setup is required.

#### Prerequisites

* Docker
* Docker Compose

#### Steps

Clone the repository:

```bash
git clone <repository-url>
```

Build the application image:

```bash
docker build -t product-service .
```

Start the application using Docker Compose:

```bash
docker compose up -d
```

Verify that containers are running:

```bash
docker ps
```

Access the application:

http://localhost:8080/product-api/v1.0

Access Swagger UI:

http://localhost:8080/product-api/v1.0/swagger-ui/index.html

To stop and clean up (including database data):

```bash
docker compose down -v
```

---

### Option 2: Run Locally (Without Docker)

#### Prerequisites

* Java 21
* PostgreSQL
* Maven

#### Steps

Add your database configuration in application.yml:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: <your_password>
```

Run the application with the local profile:

```bash
SPRING_PROFILES_ACTIVE=local ./mvnw spring-boot:run
```

Access the application:

```text
http://localhost:8080/product-api/v1.0
```

---

### Default Ports & Context Path

* Server Port: `8080`
* Context Path: `/product-api/v1.0`

---

## Overview

Product Service is a Spring Boot–based backend application that provides secure product management APIs with authentication, authorization, auditing, pagination, and database migration support.
The application follows clean architecture, object-oriented design principles, and production-ready practices.

The system supports:

* User registration and authentication
* JWT-based authorization with refresh token mechanism
* Role-based access control
* Product CRUD operations with pagination and sorting
* Database auditing
* Dockerized deployment
* Unit and integration testing
* API documentation using Swagger

---

## Tech Stack

* Java 21
* Spring Boot
* Spring Security
* JWT (Access Token + Refresh Token)
* Hibernate / JPA
* Hibernate Envers (Auditing)
* Liquibase (Database migrations)
* PostgreSQL
* Docker & Docker Compose
* Swagger / OpenAPI
* JUnit & Mockito

---

## Architecture & Design

This project follows:

* Object-Oriented Programming (OOP) principles
* Separation of concerns (Controller, Service, Repository layers)
* Clean exception handling using global exception handlers
* DTO-based request/response modeling
* Stateless authentication using JWT

Each layer has a single responsibility:

* Controllers handle HTTP concerns
* Services handle business logic
* Repositories handle persistence
* Security layer handles authentication and authorization

---

## Authentication & Authorization Flow

### User Registration

1. Register a user using the register API.
2. Request contains:

    * username
    * password
    * role (`ROLE_ADMIN` or `ROLE_USER`)
3. Password is encoded using **BCryptPasswordEncoder**.
4. User is stored securely in the `users` table.

### User Login

1. Login using the same username and password.
2. On success, the system returns:

    * JWT access token
    * Refresh token

### Token Usage

* JWT token is required for protected APIs.
* In Swagger UI, paste the token directly into Authorization (no `Bearer` prefix needed).
* Token validation is done using a custom JWT authentication filter.

### Refresh Token

* When the JWT token expires:

    1. Call the refresh token API.
    2. Provide the refresh token.
    3. A new JWT token is generated.

---

## Role-Based Access

* Supports `ROLE_ADMIN` and `ROLE_USER`
* Enforced using Spring Security
* Only authorized users can access protected endpoints

---

## Product APIs

### Create Product

* Creates a new product
* Returns standardized API response

### Get Product by ID

* Fetches a product by ID
* Returns a proper error if not found

### Get All Products (Paginated)

* Supports pagination and sorting
* Query parameters:

    * `page` (default: 0)
    * `size` (default: 10)
    * `sort` (optional)

Sorting options:

* `id`
* `productName`

---

## API Response Structure

### Success Response

* success
* message
* data
* timestamp

### Error Response

* success
* message
* timestamp

Ensures consistent API responses across the application.

---

## Global Exception Handling

* Centralized exception handling
* HTTP status codes:

    * 400 – Validation errors
    * 401 – Authentication errors
    * 403 – Authorization errors
    * 404 – Resource not found
    * 500 – Internal server errors
* No stack traces exposed to clients

---

## Database Management (Liquibase)

* Liquibase manages SQL schema migrations
* Changes are versioned using changelogs
* Applied automatically at startup
* Ensures schema consistency across environments

Liquibase tables:

* `databasechangelog`
* `databasechangeloglock`

---

## Auditing (Hibernate Envers)

* Hibernate Envers tracks entity changes
* Audits:

    * Create
    * Update
    * Delete
* Maintains historical records for traceability

---

## Swagger API Documentation

Swagger is enabled for API exploration and testing.

Swagger URL:

```text
http://localhost:8080/product-api/v1.0/swagger-ui/index.html
```

Features:

* Complete API documentation
* Request and response schemas
* JWT authorization support

---

## Testing

### Unit Testing

* Controller and service layer tests
* Mockito for mocking
* Covers business logic and edge cases

### Integration Testing

* Full application context tests
* Covers:

    * API endpoints
    * Database integration
    * Security configuration

---

## Security Summary

* BCrypt password hashing
* Stateless JWT authentication
* Refresh token mechanism
* Role-based authorization
* Secure API access via Spring Security

---

## How to Use the Application (End-to-End)

1. Start the application
2. Register a user with username, password, and role
3. Login to receive JWT and refresh token
4. Use JWT token to access APIs
5. Refresh token when JWT expires
6. Access product APIs with pagination and sorting

---

## Conclusion

This project demonstrates a secure, scalable, production-ready backend service built with modern Spring Boot practices.
It emphasizes clean architecture, strong security, maintainability, and real-world deployment readiness.

---


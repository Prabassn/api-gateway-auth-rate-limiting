# API Gateway Authentication & Rate Limiting System

A microservices-based backend system built around **Spring Cloud Gateway** that acts as a single entry point for multiple backend services. The gateway handles authentication, request filtering, routing, and traffic control before forwarding requests to internal services.

## Architecture

```
                    Client
                      |
                      |
              Spring Cloud Gateway
                      |
        +-------------+-------------+
        |                           |
        |                           |
   User Service              Order Service
   Spring Boot              Spring Boot

                      |
                    Redis
             (Rate Limit Storage)
```

## Overview

The system consists of three independent Spring Boot applications:

* **Gateway** - Handles routing, authentication, filters, and rate limiting.
* **User Service** - Backend service responsible for user-related APIs.
* **Order Service** - Backend service responsible for order-related APIs.

The gateway hides internal services from clients and provides a centralized place for security and request management.

---

# Gateway Service

The gateway is implemented using Spring Cloud Gateway and Spring WebFlux.

Responsibilities:

* Route incoming requests to backend services
* Validate JWT tokens before accessing protected APIs
* Apply Redis-based rate limiting
* Log incoming requests
* Perform request filtering

Example flow:

```
GET /users

Client
  |
  v
Gateway
  |
  |-- Validate JWT
  |
  |-- Check Redis Rate Limit
  |
  v
User Service
```

---

# Authentication

JWT-based stateless authentication is implemented at the gateway level.

Request flow:

1. Client sends request with JWT token.
2. Gateway extracts and validates the token.
3. Authenticated requests are forwarded to backend services.
4. Invalid requests are rejected at the gateway.

This keeps authentication logic centralized instead of duplicating it across every service.

---

# Rate Limiting

Redis is used as the storage layer for request counters.

The gateway tracks requests per client and returns:

```
HTTP 429 Too Many Requests
```

when the configured limit is exceeded.

Using Redis allows the rate limiter to work consistently even when multiple gateway instances are deployed.

---

# Services

## User Service

A standalone Spring Boot REST service exposing user-related APIs.

Example:

```
GET /users
```

---

## Order Service

A standalone Spring Boot REST service exposing order-related APIs.

Example:

```
GET /orders
```

---

# Tech Stack

### Backend

* Java 17
* Spring Boot
* Spring Cloud Gateway
* Spring WebFlux
* Spring Security
* JWT

### Infrastructure

* Redis
* Docker
* Docker Compose

### Build

* Maven

---

# Project Structure

```
api-gateway-auth-rate-limiting

├── gateway
│   ├── authentication
│   ├── filters
│   ├── rate limiting
│   └── routing configuration
│
├── user-service
│   └── user APIs
│
├── order-service
│   └── order APIs
│
└── docker-compose.yml
```

---

# Running the Project

### Start all services

From the root directory:

```bash
docker compose up --build
```

Services:

| Service       | Port |
| ------------- | ---- |
| Gateway       | 8080 |
| User Service  | 8081 |
| Order Service | 8082 |
| Redis         | 6379 |

---

# API Testing

All requests go through the gateway.

Example:

```
GET http://localhost:8080/users
```

with:

```
Authorization: Bearer <JWT_TOKEN>
```

The gateway validates the request and forwards it to the appropriate backend service.

---

# Key Concepts Implemented

* API Gateway Pattern
* Microservices Architecture
* JWT Authentication
* Redis-backed Rate Limiting
* Custom Gateway Filters
* Service Routing
* Docker Compose based deployment

---

# Future Improvements

* Service discovery
* Centralized configuration
* Database persistence
* Distributed tracing
* Kubernetes deployment

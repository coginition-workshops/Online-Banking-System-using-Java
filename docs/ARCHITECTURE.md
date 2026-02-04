# Online Banking System - Architecture Documentation

## Overview

The Online Banking System has been migrated from a legacy Java Servlet/JSP monolithic application to a modern microservices architecture using Spring Boot 3.2+, Spring Cloud, and Java 21. This document describes the system architecture, service discovery, API gateway configuration, and deployment instructions.

## Architecture Diagram

```
                                    +------------------+
                                    |   Eureka Server  |
                                    |    (Port 8761)   |
                                    +--------+---------+
                                             |
                    +------------------------+------------------------+
                    |                        |                        |
                    v                        v                        v
           +----------------+       +----------------+       +------------------+
           | Account Service|       | Banking Service|       |Transaction Service|
           |  (Port 8081)   |       |  (Port 8082)   |       |   (Port 8083)    |
           +----------------+       +----------------+       +------------------+
                    ^                        ^                        ^
                    |                        |                        |
                    +------------------------+------------------------+
                                             |
                                    +--------+---------+
                                    |   API Gateway    |
                                    |   (Port 8080)    |
                                    +--------+---------+
                                             |
                                    +--------+---------+
                                    |      Redis       |
                                    |   (Port 6379)    |
                                    +------------------+
                                             |
                                    +--------+---------+
                                    |    PostgreSQL    |
                                    |   (Port 5432)    |
                                    +------------------+
```

## Components

### 1. Eureka Server (Service Discovery)

The Eureka Server provides service discovery capabilities, allowing microservices to register themselves and discover other services dynamically.

**Port:** 8761

**Features:**
- Service registration and discovery
- Health monitoring of registered services
- Self-preservation mode (disabled for development)
- Dashboard available at http://localhost:8761

### 2. API Gateway (Spring Cloud Gateway)

The API Gateway serves as the single entry point for all client requests, providing routing, rate limiting, circuit breaker patterns, and centralized authentication.

**Port:** 8080

**Routing Configuration:**
| Path Pattern | Target Service | Description |
|--------------|----------------|-------------|
| `/auth/**` | account-service | Authentication endpoints (login, register) |
| `/accounts/**` | banking-service | Account management operations |
| `/transactions/**` | transaction-service | Transaction operations |

**Features:**
- Dynamic service discovery via Eureka
- JWT-based authentication filter
- Rate limiting with Redis (configurable per route)
- Circuit breaker pattern with Resilience4j
- Correlation ID propagation for distributed tracing
- CORS configuration
- Swagger UI aggregation

### 3. Account Service

Handles user authentication, registration, and profile management.

**Port:** 8081

**Endpoints:**
- `POST /api/v1/auth/register` - User registration
- `POST /api/v1/auth/login` - User authentication
- `PUT /api/v1/users/password` - Change password
- `GET /api/v1/users/validate` - Validate JWT token

### 4. Banking Service

Manages checking and savings account operations.

**Port:** 8082

**Endpoints:**
- `POST /api/v1/accounts/checking` - Open checking account
- `POST /api/v1/accounts/savings` - Open savings account
- `GET /api/v1/accounts/{userId}` - Get account overview
- `POST /api/v1/accounts/deposit` - Deposit funds
- `POST /api/v1/accounts/withdraw` - Withdraw funds
- `POST /api/v1/accounts/transfer` - Transfer between accounts

### 5. Transaction Service

Records and queries transaction history.

**Port:** 8083

**Endpoints:**
- `POST /api/v1/transactions` - Record transaction
- `GET /api/v1/transactions` - Search transactions by date range
- `GET /api/v1/transactions/{id}` - Get transaction details

## Rate Limiting Configuration

Rate limiting is implemented using Redis and Spring Cloud Gateway's RequestRateLimiter filter.

| Route | Replenish Rate | Burst Capacity | Description |
|-------|----------------|----------------|-------------|
| `/auth/**` | 10 req/s | 20 requests | Authentication endpoints |
| `/accounts/**` | 20 req/s | 40 requests | Account operations |
| `/transactions/**` | 15 req/s | 30 requests | Transaction operations |

**Key Resolution:** Rate limits are applied per user (from JWT) or per IP address for unauthenticated requests.

## Circuit Breaker Configuration

Circuit breakers are configured using Resilience4j to prevent cascade failures.

**Default Configuration:**
- Sliding window size: 10 calls
- Minimum number of calls: 5
- Failure rate threshold: 50%
- Wait duration in open state: 10 seconds
- Permitted calls in half-open state: 3
- Timeout duration: 5 seconds

**Fallback Responses:** When a circuit is open, the gateway returns a 503 Service Unavailable response with a descriptive message.

## Centralized Logging

All services use a consistent logging pattern that includes correlation IDs for distributed tracing:

```
%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{correlationId}] %-5level %logger{36} - %msg%n
```

**Correlation ID Flow:**
1. API Gateway generates a correlation ID for each request (or uses existing X-Correlation-ID header)
2. Correlation ID is propagated to downstream services via X-Correlation-ID header
3. All services include the correlation ID in their log entries

## Security

### JWT Authentication

- JWT tokens are issued by the Account Service upon successful login
- API Gateway validates JWT tokens for protected endpoints
- User information is extracted from the token and passed to downstream services via X-User-Name header

### Open Endpoints (No Authentication Required)

- `/api/v1/auth/register`
- `/api/v1/auth/login`
- `/api/v1/users/validate`
- `/actuator/**`
- `/swagger-ui/**`
- `/api-docs/**`

## Deployment

### Prerequisites

- Docker and Docker Compose
- Java 21 (for local development)
- Maven 3.9+ (for building)

### Local Development with Docker Compose

1. **Build all services:**
   ```bash
   mvn clean package -DskipTests
   ```

2. **Start all services:**
   ```bash
   docker-compose up -d
   ```

3. **Verify services are running:**
   ```bash
   docker-compose ps
   ```

4. **Check Eureka dashboard:**
   Open http://localhost:8761 in your browser to see registered services.

5. **Access API Gateway:**
   All API requests should go through http://localhost:8080

### Service URLs

| Service | Local URL | Docker URL |
|---------|-----------|------------|
| Eureka Server | http://localhost:8761 | http://eureka-server:8761 |
| API Gateway | http://localhost:8080 | http://api-gateway:8080 |
| Account Service | http://localhost:8081 | http://account-service:8081 |
| Banking Service | http://localhost:8082 | http://banking-service:8082 |
| Transaction Service | http://localhost:8083 | http://transaction-service:8083 |
| PostgreSQL | localhost:5432 | postgres:5432 |
| Redis | localhost:6379 | redis:6379 |

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `EUREKA_SERVER_URL` | Eureka server URL | http://localhost:8761/eureka/ |
| `REDIS_HOST` | Redis host | localhost |
| `REDIS_PORT` | Redis port | 6379 |
| `DB_HOST` | PostgreSQL host | localhost |
| `DB_PORT` | PostgreSQL port | 5432 |
| `DB_NAME` | Database name | online_banking |
| `DB_USERNAME` | Database username | postgres |
| `DB_PASSWORD` | Database password | postgres |
| `JWT_SECRET` | JWT signing secret | (default provided) |
| `JWT_EXPIRATION` | JWT token expiration (ms) | 86400000 |

### Stopping Services

```bash
docker-compose down
```

To also remove volumes (database data):
```bash
docker-compose down -v
```

## API Documentation

Swagger UI is available at the API Gateway for all services:
- http://localhost:8080/swagger-ui.html

Individual service documentation:
- Account Service: http://localhost:8080/account-service/api-docs
- Banking Service: http://localhost:8080/banking-service/api-docs
- Transaction Service: http://localhost:8080/transaction-service/api-docs

## Monitoring

### Health Endpoints

Each service exposes health endpoints via Spring Boot Actuator:
- `/actuator/health` - Service health status
- `/actuator/info` - Service information
- `/actuator/metrics` - Service metrics

### API Gateway Specific Endpoints

- `/actuator/gateway/routes` - List all configured routes
- `/actuator/circuitbreakers` - Circuit breaker status
- `/actuator/circuitbreakerevents` - Circuit breaker events

## Troubleshooting

### Service Not Registering with Eureka

1. Check if Eureka server is running: http://localhost:8761
2. Verify `EUREKA_SERVER_URL` environment variable
3. Check service logs for connection errors

### Rate Limiting Not Working

1. Verify Redis is running: `redis-cli ping`
2. Check `REDIS_HOST` and `REDIS_PORT` configuration
3. Review API Gateway logs for rate limiter errors

### Circuit Breaker Always Open

1. Check downstream service health
2. Review circuit breaker events: `/actuator/circuitbreakerevents`
3. Verify timeout configuration matches service response times

### Correlation ID Not Propagating

1. Ensure `X-Correlation-ID` header is being passed
2. Check MDC configuration in logging pattern
3. Verify CorrelationIdFilter is registered in API Gateway

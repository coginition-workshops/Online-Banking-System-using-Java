# Online Banking System - Microservices Architecture

This document describes the microservices architecture for the Online Banking System.

## Architecture Overview

The monolithic Java application has been decomposed into three stateless microservices:

1. **Auth Service** - Handles user authentication and authorization
2. **Account Service** - Manages checking and savings accounts
3. **Transaction Service** - Records and queries transactions

All services use Redis for state persistence, making them completely stateless and horizontally scalable.

## Microservices

### Auth Service (Port 8081)

Handles user authentication, registration, and token management.

**Endpoints:**
- `POST /api/auth/signup` - Register a new user
- `POST /api/auth/login` - Authenticate user and get JWT token
- `POST /api/auth/change-password` - Change user password
- `GET /api/auth/validate` - Validate JWT token
- `GET /api/auth/health` - Health check

### Account Service (Port 8082)

Manages bank accounts (checking and savings).

**Endpoints:**
- `POST /api/accounts/open` - Open a new account
- `GET /api/accounts/overview/{customerId}` - Get account overview
- `GET /api/accounts/balance/{accountNumber}` - Get account balance
- `GET /api/accounts/balance/{customerId}/{accountType}` - Get balance by type
- `POST /api/accounts/deposit/{accountNumber}?amount=X` - Deposit funds
- `POST /api/accounts/withdraw/{accountNumber}?amount=X` - Withdraw funds
- `POST /api/accounts/transfer?fromAccount=X&toAccount=Y&amount=Z` - Transfer funds
- `GET /api/accounts/health` - Health check

### Transaction Service (Port 8083)

Records and queries transaction history.

**Endpoints:**
- `POST /api/transactions/record` - Record a new transaction
- `POST /api/transactions/search` - Search transactions by date range
- `GET /api/transactions/customer/{customerId}` - Get all transactions for customer
- `GET /api/transactions/{transactionNumber}` - Get transaction details
- `GET /api/transactions/health` - Health check

## Technology Stack

- **Java 21** with Spring Boot 3.2
- **Redis** for state persistence
- **Docker** for containerization
- **Kubernetes** for orchestration

## Local Development

### Using Docker Compose

```bash
# Build and start all services
docker-compose up --build

# Stop all services
docker-compose down
```

### Service URLs (Local)
- Auth Service: http://localhost:8081
- Account Service: http://localhost:8082
- Transaction Service: http://localhost:8083
- Redis: localhost:6379

## Kubernetes Deployment

### Prerequisites
- Kubernetes cluster (minikube, kind, or cloud provider)
- kubectl configured
- Docker images built and pushed to registry

### Build Docker Images

```bash
# Build auth-service
docker build -t banking/auth-service:latest ./microservices/auth-service

# Build account-service
docker build -t banking/account-service:latest ./microservices/account-service

# Build transaction-service
docker build -t banking/transaction-service:latest ./microservices/transaction-service
```

### Deploy to Kubernetes

```bash
# Apply all resources using kustomize
kubectl apply -k k8s/

# Or apply individually
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/redis-deployment.yaml
kubectl apply -f k8s/auth-service-deployment.yaml
kubectl apply -f k8s/account-service-deployment.yaml
kubectl apply -f k8s/transaction-service-deployment.yaml
kubectl apply -f k8s/auth-service-hpa.yaml
kubectl apply -f k8s/account-service-hpa.yaml
kubectl apply -f k8s/transaction-service-hpa.yaml
kubectl apply -f k8s/ingress.yaml
```

### Verify Deployment

```bash
# Check pods
kubectl get pods -n banking-system

# Check services
kubectl get svc -n banking-system

# Check HPA status
kubectl get hpa -n banking-system

# View logs
kubectl logs -f deployment/auth-service -n banking-system
```

## Kubernetes Configuration

### Deployments
- All microservices have a minimum of **2 replicas** for high availability
- Resource limits and requests are configured for proper scheduling
- Health checks (readiness and liveness probes) are configured

### Horizontal Pod Autoscaler (HPA)
- **Min replicas:** 2
- **Max replicas:** 10
- **CPU target:** 70% utilization
- **Memory target:** 80% utilization
- Scale-up: Aggressive (up to 100% increase or 4 pods per 15 seconds)
- Scale-down: Conservative (10% decrease per 60 seconds with 5-minute stabilization)

### Services
- All services use ClusterIP for internal communication
- Ingress configured for external access

## API Examples

### Sign Up
```bash
curl -X POST http://localhost:8081/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"pass123","confirmPassword":"pass123","name":"John Doe"}'
```

### Login
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"pass123"}'
```

### Open Account
```bash
curl -X POST http://localhost:8082/api/accounts/open \
  -H "Content-Type: application/json" \
  -d '{"customerId":"john","customerName":"John Doe","accountType":"CHECKING","initialDeposit":1000}'
```

### Deposit
```bash
curl -X POST "http://localhost:8082/api/accounts/deposit/ACCOUNT_NUMBER?amount=500"
```

### Record Transaction
```bash
curl -X POST http://localhost:8083/api/transactions/record \
  -H "Content-Type: application/json" \
  -d '{"customerId":"john","transactionType":"DEPOSIT","amount":500,"toAccount":"CHECKING"}'
```

### Search Transactions
```bash
curl -X POST http://localhost:8083/api/transactions/search \
  -H "Content-Type: application/json" \
  -d '{"customerId":"john","startDate":"2024-01-01","endDate":"2024-12-31"}'
```

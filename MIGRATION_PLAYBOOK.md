# Online Banking System Migration Playbook

This playbook provides detailed step-by-step instructions for migrating the legacy Online Banking System to a modern architecture using Spring Boot, Next.js, and PostgreSQL.

## Table of Contents

1. [Pre-Migration Checklist](#pre-migration-checklist)
2. [Phase 1: Foundation Setup](#phase-1-foundation-setup)
3. [Phase 2: Backend Microservices](#phase-2-backend-microservices)
4. [Phase 3: Data Migration](#phase-3-data-migration)
5. [Phase 4: Frontend Development](#phase-4-frontend-development)
6. [Phase 5: Security Implementation](#phase-5-security-implementation)
7. [Phase 6: Testing](#phase-6-testing)
8. [Phase 7: Deployment](#phase-7-deployment)
9. [Phase 8: Cutover and Go-Live](#phase-8-cutover-and-go-live)
10. [Rollback Procedures](#rollback-procedures)

---

## Pre-Migration Checklist

### Environment Requirements

| Component | Version | Purpose |
|-----------|---------|---------|
| Java | 17+ | Backend runtime |
| Node.js | 20+ | Frontend runtime |
| PostgreSQL | 16+ | Database |
| Docker | 24+ | Containerization |
| pnpm | 9+ | Frontend package manager |
| Gradle | 8.5+ | Backend build tool |

### Pre-Migration Tasks

- [ ] Backup existing SQL Server database
- [ ] Document all existing business rules
- [ ] Identify all integration points
- [ ] Create rollback plan
- [ ] Set up staging environment
- [ ] Notify stakeholders of migration timeline

---

## Phase 1: Foundation Setup

**Duration:** Weeks 1-2  
**Status:** Completed (PR #7)

### Step 1.1: Create Monorepo Structure

```bash
# Create directory structure
mkdir -p backend/src/main/java/com/banking
mkdir -p backend/src/main/resources/db/migration
mkdir -p frontend
mkdir -p infrastructure
```

### Step 1.2: Initialize Spring Boot Backend

```bash
cd backend

# Create build.gradle with dependencies:
# - Spring Boot 3.2.2
# - Spring Data JPA
# - Spring Security
# - Spring OAuth2 Client
# - PostgreSQL Driver
# - Flyway Core
# - JWT (jjwt-api)
# - OpenAPI/Swagger

# Initialize Gradle wrapper
gradle wrapper --gradle-version 8.5

# Verify build
./gradlew build -x test
```

### Step 1.3: Initialize Next.js Frontend

```bash
cd frontend

# Create Next.js 15 project with TypeScript
pnpm create next-app@latest . --typescript --tailwind --eslint --app --src-dir

# Configure standalone output for Docker
# Edit next.config.ts:
# output: "standalone"

# Verify build
pnpm build
```

### Step 1.4: Set Up Docker Infrastructure

```bash
# Create docker-compose.yml with:
# - PostgreSQL 16 (port 5432)
# - pgAdmin (port 5050)

# Start local development environment
docker-compose up -d

# Verify PostgreSQL is running
docker-compose ps
```

### Step 1.5: Configure CI/CD Pipeline

Create `.github/workflows/ci.yml` with:
- Backend build and test job
- Frontend lint and build job
- Docker build verification job

### Step 1.6: Create Initial Database Schema

Create `backend/src/main/resources/db/migration/V1__initial_schema.sql`:
- Users table (UUID, email, password_hash, Google OAuth support)
- Accounts table (checking/savings with balance tracking)
- Transactions table (deposits, withdrawals, transfers)
- Audit logs table
- App configuration table
- UI content table

### Verification Checklist - Phase 1

- [ ] `./gradlew build` passes without errors
- [ ] `pnpm build` completes successfully
- [ ] `docker-compose up` starts PostgreSQL
- [ ] CI pipeline passes all checks
- [ ] Flyway migrations run successfully

---

## Phase 2: Backend Microservices

**Duration:** Weeks 3-8

### Step 2.1: Auth Service Implementation

```bash
# Create package structure
mkdir -p backend/src/main/java/com/banking/auth/{controller,service,repository,dto,config}
```

**Components to implement:**

1. **User Entity** (`entity/User.java`)
   - UUID primary key
   - Email, password hash, name
   - Google OAuth ID
   - Role (USER/ADMIN)
   - Timestamps

2. **JWT Configuration** (`config/JwtConfig.java`)
   - Token generation
   - Token validation
   - Refresh token handling

3. **OAuth2 Configuration** (`config/OAuth2Config.java`)
   - Google OAuth2 client setup
   - Success/failure handlers

4. **Auth Controller** (`controller/AuthController.java`)
   ```
   POST /api/auth/register - User registration
   POST /api/auth/login - Email/password login
   POST /api/auth/refresh - Refresh access token
   GET /api/auth/oauth2/google - Google OAuth initiation
   POST /api/auth/logout - Logout and invalidate tokens
   ```

5. **Auth Service** (`service/AuthService.java`)
   - Password hashing with BCrypt
   - JWT token generation
   - User validation

### Step 2.2: Account Service Implementation

```bash
mkdir -p backend/src/main/java/com/banking/account/{controller,service,repository,dto,entity}
```

**Components to implement:**

1. **Account Entity** (`entity/Account.java`)
   - UUID primary key
   - Account number (unique)
   - Account type (CHECKING/SAVINGS)
   - Balance with precision
   - Interest rate
   - Status (ACTIVE/CLOSED/FROZEN)

2. **Account Controller** (`controller/AccountController.java`)
   ```
   GET /api/accounts - List user's accounts
   GET /api/accounts/{id} - Get account details
   POST /api/accounts - Open new account
   PUT /api/accounts/{id}/status - Update account status
   GET /api/accounts/{id}/balance - Get current balance
   ```

3. **Account Service** (`service/AccountService.java`)
   - Account creation with validation
   - Balance calculations
   - Interest rate management

### Step 2.3: Transaction Service Implementation

```bash
mkdir -p backend/src/main/java/com/banking/transaction/{controller,service,repository,dto,entity}
```

**Components to implement:**

1. **Transaction Entity** (`entity/Transaction.java`)
   - UUID primary key
   - Transaction number (unique)
   - Type (DEPOSIT/WITHDRAWAL/TRANSFER)
   - Amount with precision
   - From/To account references
   - Status (PENDING/COMPLETED/FAILED/REVERSED)

2. **Transaction Controller** (`controller/TransactionController.java`)
   ```
   POST /api/transactions/deposit - Deposit funds
   POST /api/transactions/withdraw - Withdraw funds
   POST /api/transactions/transfer - Transfer between accounts
   GET /api/transactions - List transactions with filters
   GET /api/transactions/{id} - Get transaction details
   ```

3. **Transaction Service** (`service/TransactionService.java`)
   - ACID-compliant fund transfers
   - Balance validation
   - Transaction logging

### Step 2.4: Admin Service Implementation

```bash
mkdir -p backend/src/main/java/com/banking/admin/{controller,service,repository,dto,entity}
```

**Components to implement:**

1. **Admin Controller** (`controller/AdminController.java`)
   ```
   GET /api/admin/users - List all users
   PUT /api/admin/users/{id}/status - Enable/disable user
   GET /api/admin/config - Get app configuration
   PUT /api/admin/config - Update configuration
   GET /api/admin/content - Get editable UI content
   PUT /api/admin/content - Update UI content
   GET /api/admin/audit-logs - View audit logs
   ```

2. **Configuration Service** (`service/ConfigService.java`)
   - App settings management
   - Feature flags

3. **Content Service** (`service/ContentService.java`)
   - Editable UI content management
   - Content versioning

### Verification Checklist - Phase 2

- [ ] All API endpoints respond correctly
- [ ] JWT authentication works
- [ ] Google OAuth login succeeds
- [ ] Account operations maintain data integrity
- [ ] Transactions are ACID-compliant
- [ ] Admin functions require proper authorization
- [ ] Unit tests pass (>80% coverage)

---

## Phase 3: Data Migration

**Duration:** Weeks 8-10

### Step 3.1: Create Migration Scripts

```bash
mkdir -p scripts/migration
```

**Create migration tool:**

1. **Extract from SQL Server**
   ```sql
   -- Export users
   SELECT * FROM Users INTO OUTFILE 'users_export.csv';
   
   -- Export accounts
   SELECT * FROM Accounts INTO OUTFILE 'accounts_export.csv';
   
   -- Export transactions
   SELECT * FROM Transactions INTO OUTFILE 'transactions_export.csv';
   ```

2. **Transform Data**
   - Convert data types (SQL Server to PostgreSQL)
   - Generate UUIDs for primary keys
   - Hash plaintext passwords with BCrypt
   - Normalize account numbers

3. **Load into PostgreSQL**
   ```sql
   -- Import users
   COPY users FROM 'users_transformed.csv' WITH CSV HEADER;
   
   -- Import accounts
   COPY accounts FROM 'accounts_transformed.csv' WITH CSV HEADER;
   
   -- Import transactions
   COPY transactions FROM 'transactions_transformed.csv' WITH CSV HEADER;
   ```

### Step 3.2: Data Validation

```bash
# Create validation script
cat > scripts/migration/validate.sql << 'EOF'
-- Verify user count
SELECT COUNT(*) FROM users;

-- Verify account balances match
SELECT SUM(balance) FROM accounts;

-- Verify transaction integrity
SELECT COUNT(*) FROM transactions WHERE status = 'COMPLETED';

-- Check for orphaned records
SELECT * FROM accounts WHERE user_id NOT IN (SELECT id FROM users);
EOF
```

### Step 3.3: Run Migration

```bash
# 1. Stop legacy application
# 2. Take final backup
pg_dump -h localhost -U banking banking > pre_migration_backup.sql

# 3. Run migration scripts
psql -h localhost -U banking -d banking -f scripts/migration/migrate.sql

# 4. Validate data
psql -h localhost -U banking -d banking -f scripts/migration/validate.sql

# 5. If validation fails, rollback
psql -h localhost -U banking -d banking -f pre_migration_backup.sql
```

### Verification Checklist - Phase 3

- [ ] All users migrated with hashed passwords
- [ ] Account balances match source system
- [ ] Transaction history preserved
- [ ] Foreign key relationships intact
- [ ] No orphaned records
- [ ] Audit trail maintained

---

## Phase 4: Frontend Development

**Duration:** Weeks 9-14

### Step 4.1: Set Up Project Structure

```bash
cd frontend/src

# Create directory structure
mkdir -p components/{auth,accounts,transactions,admin,common}
mkdir -p lib/{api,hooks,utils}
mkdir -p app/{login,dashboard,accounts,transactions,admin}
mkdir -p types
```

### Step 4.2: Implement Authentication UI

**Components:**

1. **Login Page** (`app/login/page.tsx`)
   - Email/password form
   - Google OAuth button
   - Remember me option
   - Forgot password link

2. **Auth Context** (`lib/hooks/useAuth.tsx`)
   - JWT token management
   - User state
   - Login/logout functions

3. **Protected Route** (`components/common/ProtectedRoute.tsx`)
   - Route guard for authenticated pages
   - Redirect to login if not authenticated

### Step 4.3: Implement Dashboard

**Components:**

1. **Dashboard Page** (`app/dashboard/page.tsx`)
   - Account summary cards
   - Recent transactions list
   - Quick actions (deposit, withdraw, transfer)

2. **Account Card** (`components/accounts/AccountCard.tsx`)
   - Account type icon
   - Balance display
   - Quick action buttons

3. **Transaction List** (`components/transactions/TransactionList.tsx`)
   - Sortable/filterable table
   - Transaction type badges
   - Amount formatting

### Step 4.4: Implement Account Management

**Components:**

1. **Accounts Page** (`app/accounts/page.tsx`)
   - List all accounts
   - Open new account button
   - Account details modal

2. **Open Account Form** (`components/accounts/OpenAccountForm.tsx`)
   - Account type selection
   - Initial deposit amount
   - Terms acceptance

### Step 4.5: Implement Transaction Features

**Components:**

1. **Deposit Form** (`components/transactions/DepositForm.tsx`)
   - Account selection
   - Amount input
   - Confirmation step

2. **Withdraw Form** (`components/transactions/WithdrawForm.tsx`)
   - Account selection
   - Amount input (with balance check)
   - Confirmation step

3. **Transfer Form** (`components/transactions/TransferForm.tsx`)
   - From/To account selection
   - Amount input
   - Confirmation step

### Step 4.6: Implement Admin Module

**Components:**

1. **Admin Dashboard** (`app/admin/page.tsx`)
   - User management
   - System configuration
   - Audit logs viewer

2. **Content Editor** (`components/admin/ContentEditor.tsx`)
   - WYSIWYG editor for UI content
   - Preview mode
   - Publish/draft states

### Verification Checklist - Phase 4

- [ ] Login with email/password works
- [ ] Google OAuth login works
- [ ] Dashboard displays account summary
- [ ] Account operations function correctly
- [ ] Transaction forms validate input
- [ ] Admin module accessible only to admins
- [ ] Responsive design on mobile/tablet
- [ ] Accessibility standards met (WCAG 2.1)

---

## Phase 5: Security Implementation

**Duration:** Weeks 13-16

### Step 5.1: Backend Security

```java
// SecurityConfig.java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // Configure CORS
    // Configure CSRF protection
    // Configure session management
    // Configure OAuth2 login
    // Configure JWT filter
}
```

**Security measures:**

1. **Password Policy**
   - Minimum 12 characters
   - Uppercase, lowercase, number, special character
   - BCrypt hashing with cost factor 12

2. **JWT Configuration**
   - Short-lived access tokens (15 minutes)
   - Refresh tokens (7 days)
   - Token blacklisting on logout

3. **Rate Limiting**
   - Login attempts: 5 per minute
   - API calls: 100 per minute per user

4. **Input Validation**
   - SQL injection prevention
   - XSS prevention
   - Request size limits

### Step 5.2: Database Security

```sql
-- Row-level security
ALTER TABLE accounts ENABLE ROW LEVEL SECURITY;

CREATE POLICY account_owner_policy ON accounts
    FOR ALL
    USING (user_id = current_setting('app.current_user_id')::uuid);

-- Audit triggers
CREATE OR REPLACE FUNCTION audit_trigger()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO audit_logs (table_name, operation, old_data, new_data, user_id)
    VALUES (TG_TABLE_NAME, TG_OP, row_to_json(OLD), row_to_json(NEW), 
            current_setting('app.current_user_id')::uuid);
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
```

### Step 5.3: Frontend Security

1. **HTTPS Only**
   - Strict Transport Security headers
   - Secure cookie flags

2. **Content Security Policy**
   ```
   Content-Security-Policy: default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline';
   ```

3. **Token Storage**
   - Access token in memory only
   - Refresh token in httpOnly cookie

### Step 5.4: Security Testing

```bash
# Run OWASP ZAP scan
docker run -t owasp/zap2docker-stable zap-baseline.py -t https://staging.example.com

# Run dependency vulnerability scan
./gradlew dependencyCheckAnalyze
pnpm audit
```

### Verification Checklist - Phase 5

- [ ] All passwords hashed with BCrypt
- [ ] JWT tokens expire correctly
- [ ] Rate limiting prevents brute force
- [ ] SQL injection tests pass
- [ ] XSS tests pass
- [ ] OWASP ZAP scan shows no critical issues
- [ ] Dependency vulnerabilities addressed
- [ ] Audit logs capture all sensitive operations

---

## Phase 6: Testing

**Duration:** Weeks 14-17

### Step 6.1: Unit Tests

```bash
# Backend unit tests
cd backend
./gradlew test

# Frontend unit tests
cd frontend
pnpm test
```

**Coverage targets:**
- Backend: >80% line coverage
- Frontend: >70% line coverage

### Step 6.2: Integration Tests

```bash
# Run integration tests with test database
./gradlew integrationTest -Dspring.profiles.active=test
```

**Test scenarios:**
- User registration and login flow
- Account creation and management
- Transaction processing
- Admin operations

### Step 6.3: End-to-End Tests

```bash
# Install Cypress
cd frontend
pnpm add -D cypress

# Run E2E tests
pnpm cypress run
```

**E2E test scenarios:**
- Complete user journey from registration to transaction
- Admin content management flow
- Error handling and edge cases

### Step 6.4: Performance Tests

```bash
# Install k6
brew install k6

# Run load test
k6 run scripts/load-test.js
```

**Performance targets:**
- API response time: <200ms (p95)
- Concurrent users: 1000
- Transactions per second: 100

### Verification Checklist - Phase 6

- [ ] Unit test coverage meets targets
- [ ] Integration tests pass
- [ ] E2E tests pass
- [ ] Performance targets met
- [ ] No memory leaks detected
- [ ] Database queries optimized

---

## Phase 7: Deployment

**Duration:** Weeks 17-18

### Step 7.1: Build Docker Images

```bash
# Build backend image
docker build -t banking-backend:latest ./backend

# Build frontend image
docker build -t banking-frontend:latest ./frontend

# Push to registry
docker push registry.example.com/banking-backend:latest
docker push registry.example.com/banking-frontend:latest
```

### Step 7.2: Set Up Kubernetes

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: banking-backend
spec:
  replicas: 3
  selector:
    matchLabels:
      app: banking-backend
  template:
    spec:
      containers:
      - name: backend
        image: registry.example.com/banking-backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: DB_HOST
          valueFrom:
            secretKeyRef:
              name: db-credentials
              key: host
```

### Step 7.3: Configure Production Database

```bash
# Set up PostgreSQL with replication
# Primary: db-primary.example.com
# Replica: db-replica.example.com

# Run Flyway migrations
flyway -url=jdbc:postgresql://db-primary.example.com:5432/banking migrate
```

### Step 7.4: Set Up Monitoring

1. **Application Monitoring**
   - Prometheus metrics endpoint
   - Grafana dashboards

2. **Log Aggregation**
   - ELK Stack or CloudWatch

3. **Alerting**
   - PagerDuty integration
   - Slack notifications

### Verification Checklist - Phase 7

- [ ] Docker images build successfully
- [ ] Kubernetes deployments healthy
- [ ] Database replication working
- [ ] SSL certificates installed
- [ ] Monitoring dashboards active
- [ ] Alerts configured and tested

---

## Phase 8: Cutover and Go-Live

**Duration:** Weeks 18-20

### Step 8.1: Pre-Cutover Checklist

- [ ] Final data migration completed
- [ ] All tests passing in staging
- [ ] Rollback plan tested
- [ ] Support team briefed
- [ ] Customer communication sent

### Step 8.2: Cutover Steps

```bash
# 1. Enable maintenance mode on legacy system
# 2. Take final database backup
# 3. Run final data sync
# 4. Verify data integrity
# 5. Switch DNS to new system
# 6. Monitor for errors
# 7. Disable legacy system
```

### Step 8.3: Post-Cutover Monitoring

**First 24 hours:**
- Monitor error rates
- Check transaction success rates
- Verify user login success
- Monitor system resources

**First week:**
- Daily review of metrics
- Address any reported issues
- Collect user feedback

### Step 8.4: Legacy System Decommission

```bash
# After 30 days of stable operation:
# 1. Archive legacy database
# 2. Shut down legacy servers
# 3. Update documentation
# 4. Close legacy support tickets
```

### Verification Checklist - Phase 8

- [ ] All users can log in
- [ ] Transactions processing correctly
- [ ] No critical errors in logs
- [ ] Performance within targets
- [ ] Customer support tickets manageable
- [ ] Legacy system archived

---

## Rollback Procedures

### Scenario 1: Backend Service Failure

```bash
# Roll back to previous version
kubectl rollout undo deployment/banking-backend

# Verify rollback
kubectl rollout status deployment/banking-backend
```

### Scenario 2: Database Migration Failure

```bash
# Restore from backup
pg_restore -h localhost -U banking -d banking backup.dump

# Verify data integrity
psql -h localhost -U banking -d banking -f scripts/migration/validate.sql
```

### Scenario 3: Complete System Rollback

```bash
# 1. Switch DNS back to legacy system
# 2. Restore legacy database from backup
# 3. Enable legacy application
# 4. Notify users of rollback
# 5. Investigate root cause
```

---

## Appendix

### A. Environment Variables

| Variable | Description | Example |
|----------|-------------|---------|
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Database name | `banking` |
| `DB_USER` | Database user | `banking` |
| `DB_PASSWORD` | Database password | `***` |
| `JWT_SECRET` | JWT signing key | `***` |
| `GOOGLE_CLIENT_ID` | OAuth client ID | `***` |
| `GOOGLE_CLIENT_SECRET` | OAuth client secret | `***` |

### B. Useful Commands

```bash
# Start local development
docker-compose up -d
cd backend && ./gradlew bootRun
cd frontend && pnpm dev

# Run all tests
./gradlew test
pnpm test

# Build for production
./gradlew build
pnpm build

# View logs
docker-compose logs -f
kubectl logs -f deployment/banking-backend
```

### C. Contact Information

| Role | Contact |
|------|---------|
| Project Lead | project-lead@example.com |
| Tech Lead | tech-lead@example.com |
| DBA | dba@example.com |
| DevOps | devops@example.com |

---

*Last updated: January 2026*

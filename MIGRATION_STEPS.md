# Step-by-Step Migration Guide: Target State Architecture

This document provides detailed, actionable steps for migrating the Java Online Banking System to the target state architecture. Each step includes specific commands, verification criteria, and rollback procedures.

---

## Table of Contents

1. [Pre-Migration Preparation](#pre-migration-preparation)
2. [Phase 1: Environment Setup](#phase-1-environment-setup)
3. [Phase 2: Database Migration](#phase-2-database-migration)
4. [Phase 3: Auth Service Migration](#phase-3-auth-service-migration)
5. [Phase 4: Account Service Migration](#phase-4-account-service-migration)
6. [Phase 5: Transaction Service Migration](#phase-5-transaction-service-migration)
7. [Phase 6: API Gateway Setup](#phase-6-api-gateway-setup)
8. [Phase 7: React Frontend Migration](#phase-7-react-frontend-migration)
9. [Phase 8: Integration and Testing](#phase-8-integration-and-testing)
10. [Phase 9: Deployment and Cutover](#phase-9-deployment-and-cutover)

---

## Pre-Migration Preparation

### Step 1: Assess Current System

**Duration:** 2-3 days

**Actions:**

1.1. Document all existing functionality:
```bash
# Create inventory of all Java files
find . -name "*.java" -type f > java_inventory.txt

# Create inventory of all JSP files
find . -name "*.jsp" -type f > jsp_inventory.txt

# Create inventory of all HTML files
find . -name "*.html" -type f > html_inventory.txt
```

1.2. Map existing database schema:
```sql
-- Connect to SQL Server and export schema
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_CATALOG = 'JavaClass'
ORDER BY TABLE_NAME, ORDINAL_POSITION;
```

1.3. Document all API endpoints (current servlet mappings):
| Endpoint | Servlet | Method | Description |
|----------|---------|--------|-------------|
| `/OnlineLoginServlet` | LoginServlet | POST | User authentication |
| `/SignUpServlet` | SignUpServlet | POST | User registration |

1.4. Create backup of existing system:
```bash
# Backup all source code
tar -czvf online-banking-backup-$(date +%Y%m%d).tar.gz /path/to/source

# Backup SQL Server database
sqlcmd -S 127.0.0.1 -U sa -Q "BACKUP DATABASE JavaClass TO DISK='JavaClass_backup.bak'"
```

**Verification:**
- [ ] All Java files documented
- [ ] All JSP/HTML files documented
- [ ] Database schema exported
- [ ] Full backup created and verified

---

### Step 2: Set Up Version Control

**Duration:** 1 day

**Actions:**

2.1. Initialize Git repository (if not exists):
```bash
cd /path/to/project
git init
git add .
git commit -m "Initial commit: Legacy system baseline"
```

2.2. Create migration branch:
```bash
git checkout -b feature/modernization-migration
```

2.3. Set up branch protection rules on main/master

**Verification:**
- [ ] Git repository initialized
- [ ] Migration branch created
- [ ] All team members have access

---

## Phase 1: Environment Setup

### Step 3: Install Java 21

**Duration:** 2-4 hours

**Actions:**

3.1. Download and install Java 21 JDK:
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install -y openjdk-21-jdk

# RHEL/CentOS
sudo yum install -y java-21-openjdk-devel

# macOS (using Homebrew)
brew install openjdk@21
```

3.2. Configure JAVA_HOME:
```bash
# Add to ~/.bashrc or ~/.zshrc
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH

# Reload shell configuration
source ~/.bashrc
```

3.3. Verify installation:
```bash
java -version
# Expected output: openjdk version "21.x.x"

javac -version
# Expected output: javac 21.x.x
```

**Verification:**
- [ ] Java 21 installed
- [ ] JAVA_HOME configured
- [ ] `java -version` shows Java 21

**Rollback:**
```bash
# If issues occur, revert to previous Java version
sudo update-alternatives --config java
```

---

### Step 4: Install PostgreSQL 16

**Duration:** 2-4 hours

**Actions:**

4.1. Install PostgreSQL:
```bash
# Ubuntu/Debian
sudo sh -c 'echo "deb http://apt.postgresql.org/pub/repos/apt $(lsb_release -cs)-pgdg main" > /etc/apt/sources.list.d/pgdg.list'
wget --quiet -O - https://www.postgresql.org/media/keys/ACCC4CF8.asc | sudo apt-key add -
sudo apt update
sudo apt install -y postgresql-16 postgresql-contrib-16

# Start and enable service
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

4.2. Configure PostgreSQL:
```bash
# Switch to postgres user
sudo -u postgres psql

# Create database and user
CREATE DATABASE online_banking;
CREATE USER banking_app WITH ENCRYPTED PASSWORD 'your_secure_password';
GRANT ALL PRIVILEGES ON DATABASE online_banking TO banking_app;
\c online_banking
GRANT ALL ON SCHEMA public TO banking_app;
\q
```

4.3. Configure connection settings:
```bash
# Edit pg_hba.conf to allow local connections
sudo nano /etc/postgresql/16/main/pg_hba.conf

# Add line:
# host    online_banking    banking_app    127.0.0.1/32    scram-sha-256

# Restart PostgreSQL
sudo systemctl restart postgresql
```

4.4. Test connection:
```bash
psql -h localhost -U banking_app -d online_banking -c "SELECT version();"
```

**Verification:**
- [ ] PostgreSQL 16 installed and running
- [ ] Database `online_banking` created
- [ ] User `banking_app` created with proper permissions
- [ ] Connection test successful

**Rollback:**
```bash
sudo systemctl stop postgresql
sudo apt remove postgresql-16
```

---

### Step 5: Install Node.js and npm

**Duration:** 1-2 hours

**Actions:**

5.1. Install Node.js 20 LTS:
```bash
# Using NodeSource
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install -y nodejs

# Or using nvm (recommended for development)
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.39.0/install.sh | bash
source ~/.bashrc
nvm install 20
nvm use 20
nvm alias default 20
```

5.2. Verify installation:
```bash
node -v
# Expected: v20.x.x

npm -v
# Expected: 10.x.x
```

5.3. Install global tools:
```bash
npm install -g pnpm typescript
```

**Verification:**
- [ ] Node.js 20 installed
- [ ] npm working correctly
- [ ] Global tools installed

---

### Step 6: Install Docker and Docker Compose

**Duration:** 1-2 hours

**Actions:**

6.1. Install Docker:
```bash
# Ubuntu
sudo apt update
sudo apt install -y docker.io docker-compose-plugin

# Add user to docker group
sudo usermod -aG docker $USER

# Log out and back in, then verify
docker --version
docker compose version
```

6.2. Start Docker service:
```bash
sudo systemctl start docker
sudo systemctl enable docker
```

6.3. Test Docker:
```bash
docker run hello-world
```

**Verification:**
- [ ] Docker installed and running
- [ ] Docker Compose installed
- [ ] User can run Docker without sudo

---

### Step 7: Install Maven

**Duration:** 30 minutes

**Actions:**

7.1. Install Maven:
```bash
sudo apt install -y maven

# Or download specific version
wget https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.tar.gz
tar -xzf apache-maven-3.9.6-bin.tar.gz
sudo mv apache-maven-3.9.6 /opt/maven
```

7.2. Configure Maven:
```bash
# Add to ~/.bashrc
export M2_HOME=/opt/maven
export PATH=$M2_HOME/bin:$PATH

source ~/.bashrc
```

7.3. Verify:
```bash
mvn -version
```

**Verification:**
- [ ] Maven 3.9+ installed
- [ ] `mvn -version` shows correct version

---

## Phase 2: Database Migration

### Step 8: Create PostgreSQL Schema

**Duration:** 1 day

**Actions:**

8.1. Create schema migration script:
```bash
mkdir -p db/migrations
touch db/migrations/V1__initial_schema.sql
```

8.2. Add schema to migration file:
```sql
-- db/migrations/V1__initial_schema.sql

-- Users table (replaces legacy Account table)
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING_VERIFICATION')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP WITH TIME ZONE,
    failed_login_attempts INTEGER DEFAULT 0,
    locked_until TIMESTAMP WITH TIME ZONE
);

-- Checking accounts table
CREATE TABLE checking_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number VARCHAR(20) UNIQUE NOT NULL,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    balance DECIMAL(15, 2) DEFAULT 0.00 CHECK (balance >= 0),
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'FROZEN', 'CLOSED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Savings accounts table
CREATE TABLE savings_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number VARCHAR(20) UNIQUE NOT NULL,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    balance DECIMAL(15, 2) DEFAULT 0.00 CHECK (balance >= 0),
    interest_rate DECIMAL(5, 4) DEFAULT 0.0200,
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'FROZEN', 'CLOSED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Transactions table
CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_number VARCHAR(50) UNIQUE NOT NULL,
    transaction_type VARCHAR(20) NOT NULL CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),
    amount DECIMAL(15, 2) NOT NULL CHECK (amount > 0),
    from_account_id UUID,
    to_account_id UUID,
    from_account_type VARCHAR(20),
    to_account_type VARCHAR(20),
    user_id UUID NOT NULL REFERENCES users(id),
    description TEXT,
    status VARCHAR(20) DEFAULT 'COMPLETED' CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REVERSED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Refresh tokens for JWT
CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Audit log table
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id UUID,
    old_values JSONB,
    new_values JSONB,
    ip_address INET,
    user_agent TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_checking_accounts_user_id ON checking_accounts(user_id);
CREATE INDEX idx_checking_accounts_account_number ON checking_accounts(account_number);
CREATE INDEX idx_savings_accounts_user_id ON savings_accounts(user_id);
CREATE INDEX idx_savings_accounts_account_number ON savings_accounts(account_number);
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_created_at ON transactions(created_at);
CREATE INDEX idx_transactions_type ON transactions(transaction_type);
CREATE INDEX idx_transactions_from_account ON transactions(from_account_id);
CREATE INDEX idx_transactions_to_account ON transactions(to_account_id);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);

-- Create updated_at trigger function
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply trigger to tables
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_checking_accounts_updated_at BEFORE UPDATE ON checking_accounts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_savings_accounts_updated_at BEFORE UPDATE ON savings_accounts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

8.3. Execute migration:
```bash
psql -h localhost -U banking_app -d online_banking -f db/migrations/V1__initial_schema.sql
```

8.4. Verify schema:
```bash
psql -h localhost -U banking_app -d online_banking -c "\dt"
```

**Verification:**
- [ ] All tables created
- [ ] Indexes created
- [ ] Triggers working
- [ ] Constraints in place

---

### Step 9: Migrate Data from SQL Server to PostgreSQL

**Duration:** 2-3 days

**Actions:**

9.1. Export data from SQL Server:
```sql
-- Export Account table
SELECT Username, Password, Name 
INTO OUTFILE '/tmp/accounts.csv'
FIELDS TERMINATED BY ',' 
ENCLOSED BY '"'
LINES TERMINATED BY '\n'
FROM Account;

-- Export CheckingAccount table
SELECT CheckingAccountNumber, CustomerName, Balance, CustomerID
INTO OUTFILE '/tmp/checking_accounts.csv'
FIELDS TERMINATED BY ',' 
ENCLOSED BY '"'
LINES TERMINATED BY '\n'
FROM CheckingAccount;

-- Export SavingsAccount table
SELECT SavingsAccountNumber, CustomerName, Balance, InterestRate, CustomerID
INTO OUTFILE '/tmp/savings_accounts.csv'
FIELDS TERMINATED BY ',' 
ENCLOSED BY '"'
LINES TERMINATED BY '\n'
FROM SavingsAccount;

-- Export Transactions table
SELECT TransactionNumber, TransactionAmount, TransactionType, 
       TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID
INTO OUTFILE '/tmp/transactions.csv'
FIELDS TERMINATED BY ',' 
ENCLOSED BY '"'
LINES TERMINATED BY '\n'
FROM Transactions;
```

9.2. Create data migration script:
```bash
touch db/migrations/V2__migrate_legacy_data.sql
```

```sql
-- db/migrations/V2__migrate_legacy_data.sql

-- Create temporary staging tables
CREATE TEMP TABLE legacy_accounts (
    username VARCHAR(50),
    password VARCHAR(50),
    name VARCHAR(50)
);

CREATE TEMP TABLE legacy_checking (
    account_number VARCHAR(50),
    customer_name VARCHAR(50),
    balance FLOAT,
    customer_id VARCHAR(50)
);

CREATE TEMP TABLE legacy_savings (
    account_number VARCHAR(50),
    customer_name VARCHAR(50),
    balance FLOAT,
    interest_rate FLOAT,
    customer_id VARCHAR(50)
);

CREATE TEMP TABLE legacy_transactions (
    transaction_number VARCHAR(50),
    amount FLOAT,
    transaction_type VARCHAR(50),
    transaction_time VARCHAR(50),
    transaction_date VARCHAR(50),
    from_account VARCHAR(50),
    to_account VARCHAR(50),
    customer_id VARCHAR(50)
);

-- Load CSV data (adjust paths as needed)
\copy legacy_accounts FROM '/tmp/accounts.csv' WITH CSV;
\copy legacy_checking FROM '/tmp/checking_accounts.csv' WITH CSV;
\copy legacy_savings FROM '/tmp/savings_accounts.csv' WITH CSV;
\copy legacy_transactions FROM '/tmp/transactions.csv' WITH CSV;

-- Migrate users (passwords will need to be reset)
INSERT INTO users (username, email, password_hash, full_name, status)
SELECT 
    username,
    CONCAT(username, '@migrated.local'),
    '$2a$10$PLACEHOLDER_REQUIRES_PASSWORD_RESET',
    COALESCE(name, username),
    'PENDING_VERIFICATION'
FROM legacy_accounts;

-- Migrate checking accounts
INSERT INTO checking_accounts (account_number, user_id, balance, status)
SELECT 
    lc.account_number,
    u.id,
    COALESCE(lc.balance, 0)::DECIMAL(15,2),
    'ACTIVE'
FROM legacy_checking lc
JOIN users u ON u.username = lc.customer_id;

-- Migrate savings accounts
INSERT INTO savings_accounts (account_number, user_id, balance, interest_rate, status)
SELECT 
    ls.account_number,
    u.id,
    COALESCE(ls.balance, 0)::DECIMAL(15,2),
    COALESCE(ls.interest_rate, 0.02)::DECIMAL(5,4),
    'ACTIVE'
FROM legacy_savings ls
JOIN users u ON u.username = ls.customer_id;

-- Migrate transactions
INSERT INTO transactions (
    transaction_number, 
    transaction_type, 
    amount, 
    from_account_type,
    to_account_type,
    user_id, 
    status,
    created_at
)
SELECT 
    lt.transaction_number,
    UPPER(COALESCE(lt.transaction_type, 'DEPOSIT')),
    COALESCE(lt.amount, 0)::DECIMAL(15,2),
    lt.from_account,
    lt.to_account,
    u.id,
    'COMPLETED',
    TO_TIMESTAMP(
        CONCAT(lt.transaction_date, ' ', COALESCE(lt.transaction_time, '00:00:00')), 
        'YYYY-MM-DD HH24:MI:SS'
    )
FROM legacy_transactions lt
JOIN users u ON u.username = lt.customer_id;

-- Clean up staging tables
DROP TABLE legacy_accounts;
DROP TABLE legacy_checking;
DROP TABLE legacy_savings;
DROP TABLE legacy_transactions;
```

9.3. Run migration:
```bash
psql -h localhost -U banking_app -d online_banking -f db/migrations/V2__migrate_legacy_data.sql
```

9.4. Verify data migration:
```sql
-- Check record counts
SELECT 'users' as table_name, COUNT(*) as count FROM users
UNION ALL
SELECT 'checking_accounts', COUNT(*) FROM checking_accounts
UNION ALL
SELECT 'savings_accounts', COUNT(*) FROM savings_accounts
UNION ALL
SELECT 'transactions', COUNT(*) FROM transactions;
```

**Verification:**
- [ ] All users migrated
- [ ] All checking accounts migrated
- [ ] All savings accounts migrated
- [ ] All transactions migrated
- [ ] Data integrity verified

---

## Phase 3: Auth Service Migration

### Step 10: Create Auth Service Project

**Duration:** 1 day

**Actions:**

10.1. Create project structure:
```bash
mkdir -p auth-service/src/main/java/com/bank/auth/{controller,service,repository,entity,dto,security,config}
mkdir -p auth-service/src/main/resources
mkdir -p auth-service/src/test/java/com/bank/auth
```

10.2. Create pom.xml:
```bash
cat > auth-service/pom.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <groupId>com.bank</groupId>
    <artifactId>auth-service</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <name>Auth Service</name>

    <properties>
        <java.version>21</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.3</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.3.0</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
EOF
```

10.3. Create application.yml:
```bash
cat > auth-service/src/main/resources/application.yml << 'EOF'
server:
  port: 8081

spring:
  application:
    name: auth-service
  datasource:
    url: jdbc:postgresql://localhost:5432/online_banking
    username: banking_app
    password: ${DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true

jwt:
  secret: ${JWT_SECRET}
  access-token-expiration: 3600000
  refresh-token-expiration: 604800000

logging:
  level:
    com.bank.auth: DEBUG
    org.springframework.security: DEBUG
EOF
```

**Verification:**
- [ ] Project structure created
- [ ] pom.xml configured
- [ ] application.yml configured

---

### Step 11: Implement Auth Service Components

**Duration:** 3-4 days

**Actions:**

11.1. Create User entity:
```bash
cat > auth-service/src/main/java/com/bank/auth/entity/User.java << 'EOF'
package com.bank.auth.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(unique = true, nullable = false, length = 100)
    private String username;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private UserStatus status = UserStatus.ACTIVE;
    
    @Column(name = "created_at")
    private Instant createdAt;
    
    @Column(name = "updated_at")
    private Instant updatedAt;
    
    @Column(name = "last_login_at")
    private Instant lastLoginAt;
    
    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts = 0;
    
    @Column(name = "locked_until")
    private Instant lockedUntil;
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
    
    public enum UserStatus {
        ACTIVE, INACTIVE, SUSPENDED, PENDING_VERIFICATION
    }
}
EOF
```

11.2. Create DTOs using Java 21 records:
```bash
cat > auth-service/src/main/java/com/bank/auth/dto/AuthDTOs.java << 'EOF'
package com.bank.auth.dto;

import jakarta.validation.constraints.*;

public sealed interface AuthDTOs permits 
    AuthDTOs.RegisterRequest, 
    AuthDTOs.LoginRequest, 
    AuthDTOs.AuthResponse,
    AuthDTOs.UserInfo,
    AuthDTOs.ChangePasswordRequest,
    AuthDTOs.RefreshTokenRequest {

    record RegisterRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        String username,
        
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,
        
        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
                 message = "Password must contain uppercase, lowercase, number, and special character")
        String password,
        
        @NotBlank(message = "Full name is required")
        String fullName,
        
        String phoneNumber
    ) implements AuthDTOs {}

    record LoginRequest(
        @NotBlank(message = "Username is required")
        String username,
        
        @NotBlank(message = "Password is required")
        String password
    ) implements AuthDTOs {}

    record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserInfo user
    ) implements AuthDTOs {
        public AuthResponse(String accessToken, String refreshToken, long expiresIn, UserInfo user) {
            this(accessToken, refreshToken, "Bearer", expiresIn, user);
        }
    }

    record UserInfo(
        String id,
        String username,
        String email,
        String fullName
    ) implements AuthDTOs {}

    record ChangePasswordRequest(
        @NotBlank(message = "Current password is required")
        String currentPassword,
        
        @NotBlank(message = "New password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String newPassword
    ) implements AuthDTOs {}

    record RefreshTokenRequest(
        @NotBlank(message = "Refresh token is required")
        String refreshToken
    ) implements AuthDTOs {}
}
EOF
```

11.3. Create Repository:
```bash
cat > auth-service/src/main/java/com/bank/auth/repository/UserRepository.java << 'EOF'
package com.bank.auth.repository;

import com.bank.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
EOF
```

11.4. Create AuthService:
```bash
cat > auth-service/src/main/java/com/bank/auth/service/AuthService.java << 'EOF'
package com.bank.auth.service;

import com.bank.auth.dto.AuthDTOs.*;
import com.bank.auth.entity.User;
import com.bank.auth.repository.UserRepository;
import com.bank.auth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        var user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setPhoneNumber(request.phoneNumber());
        
        user = userRepository.save(user);
        
        return generateAuthResponse(user);
    }
    
    @Transactional
    public AuthResponse login(LoginRequest request) {
        var user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            throw new IllegalArgumentException("Account is locked. Try again later.");
        }
        
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= 5) {
                user.setLockedUntil(Instant.now().plusSeconds(900)); // 15 minutes
            }
            userRepository.save(user);
            throw new IllegalArgumentException("Invalid credentials");
        }
        
        if (user.getStatus() != User.UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not active");
        }
        
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        
        return generateAuthResponse(user);
    }
    
    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        var user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
    
    private AuthResponse generateAuthResponse(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);
        
        var userInfo = new UserInfo(
            user.getId().toString(),
            user.getUsername(),
            user.getEmail(),
            user.getFullName()
        );
        
        return new AuthResponse(accessToken, refreshToken, 3600, userInfo);
    }
}
EOF
```

11.5. Create AuthController:
```bash
cat > auth-service/src/main/java/com/bank/auth/controller/AuthController.java << 'EOF'
package com.bank.auth.controller;

import com.bank.auth.dto.AuthDTOs.*;
import com.bank.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication and user management endpoints")
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(authService.register(request));
    }
    
    @PostMapping("/login")
    @Operation(summary = "Authenticate user and get tokens")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
    
    @GetMapping("/health")
    @Operation(summary = "Health check endpoint")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Auth Service is running");
    }
}
EOF
```

11.6. Build and test:
```bash
cd auth-service
mvn clean compile
mvn test
```

**Verification:**
- [ ] All entities created
- [ ] All DTOs created
- [ ] Repository working
- [ ] Service logic implemented
- [ ] Controller endpoints working
- [ ] Unit tests passing

---

### Step 12: Map Legacy Account.java to Auth Service

**Duration:** 1 day

**Actions:**

12.1. Create mapping documentation:

| Legacy Method | New Method | Changes |
|--------------|------------|---------|
| `Account.signUp()` | `AuthService.register()` | Added email, password hashing with BCrypt, validation |
| `Account.signIn()` | `AuthService.login()` | Added JWT tokens, account lockout, audit logging |
| `Account.changePassword()` | `AuthService.changePassword()` | Added current password verification |

12.2. Verify all legacy functionality is covered:
```bash
# Create test cases for each legacy method
cat > auth-service/src/test/java/com/bank/auth/LegacyMigrationTest.java << 'EOF'
package com.bank.auth;

import com.bank.auth.dto.AuthDTOs.*;
import com.bank.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class LegacyMigrationTest {
    
    @Autowired
    private AuthService authService;
    
    @Test
    void testSignUpMigration() {
        // Legacy: Account.signUp() with Username, Password, Password1, Name
        // New: AuthService.register() with username, email, password, fullName
        var request = new RegisterRequest(
            "testuser",
            "test@example.com",
            "Password123!",
            "Test User",
            null
        );
        
        var response = authService.register(request);
        
        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.user().username()).isEqualTo("testuser");
    }
    
    @Test
    void testSignInMigration() {
        // Legacy: Account.signIn() returns CustomerName or empty string
        // New: AuthService.login() returns AuthResponse with JWT tokens
        var request = new LoginRequest("testuser", "Password123!");
        
        var response = authService.login(request);
        
        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isNotBlank();
    }
}
EOF
```

**Verification:**
- [ ] All legacy methods mapped
- [ ] Migration tests passing
- [ ] No functionality lost

---

## Phase 4: Account Service Migration

### Step 13: Create Account Service Project

**Duration:** 1 day

**Actions:**

13.1. Create project structure:
```bash
mkdir -p account-service/src/main/java/com/bank/account/{controller,service,repository,entity,dto,config}
mkdir -p account-service/src/main/resources
mkdir -p account-service/src/test/java/com/bank/account
```

13.2. Create pom.xml (similar to auth-service, adjust artifactId)

13.3. Create application.yml:
```yaml
server:
  port: 8082

spring:
  application:
    name: account-service
  datasource:
    url: jdbc:postgresql://localhost:5432/online_banking
    username: banking_app
    password: ${DB_PASSWORD}
```

**Verification:**
- [ ] Project structure created
- [ ] Configuration files in place

---

### Step 14: Implement Account Service Components

**Duration:** 3-4 days

**Actions:**

14.1. Create CheckingAccount entity:
```java
@Entity
@Table(name = "checking_accounts")
public class CheckingAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "account_number", unique = true, nullable = false)
    private String accountNumber;
    
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    private AccountStatus status = AccountStatus.ACTIVE;
    
    // ... timestamps and lifecycle methods
}
```

14.2. Create SavingsAccount entity (similar structure with interestRate)

14.3. Create AccountService with methods:
- `openCheckingAccount(UUID userId, OpenAccountRequest request)`
- `openSavingsAccount(UUID userId, OpenAccountRequest request)`
- `deposit(UUID userId, DepositRequest request)`
- `withdraw(UUID userId, WithdrawRequest request)`
- `transfer(UUID userId, TransferRequest request)`
- `getAccountOverview(UUID userId)`

14.4. Create AccountController with REST endpoints

14.5. Build and test:
```bash
cd account-service
mvn clean compile
mvn test
```

**Verification:**
- [ ] Entities created
- [ ] Service methods implemented
- [ ] Controller endpoints working
- [ ] Unit tests passing

---

### Step 15: Map Legacy CheckingAccount.java and SavingAccount.java

**Duration:** 1 day

**Actions:**

15.1. Create mapping documentation:

| Legacy Method | New Method | Changes |
|--------------|------------|---------|
| `CheckingAccount.openAcct()` | `AccountService.openCheckingAccount()` | UUID-based, proper validation |
| `CheckingAccount.getAccno()` | `AccountRepository.findByUserId()` | JPA query |
| `CheckingAccount.getBalance()` | `AccountService.getAccountOverview()` | Returns both accounts |
| `CheckingAccount.deposit()` | `AccountService.deposit()` | Transaction recording |
| `CheckingAccount.Withdraw()` | `AccountService.withdraw()` | Balance validation |
| `SavingAccount.*` | Similar mappings | Same patterns |

**Verification:**
- [ ] All legacy methods mapped
- [ ] Migration tests passing

---

## Phase 5: Transaction Service Migration

### Step 16: Create Transaction Service Project

**Duration:** 1 day

**Actions:**

16.1. Create project structure (similar to other services)

16.2. Configure for port 8083

**Verification:**
- [ ] Project structure created

---

### Step 17: Implement Transaction Service Components

**Duration:** 2-3 days

**Actions:**

17.1. Create Transaction entity

17.2. Create TransactionService with methods:
- `recordTransaction(CreateTransactionRequest request)`
- `searchTransactions(UUID userId, LocalDate startDate, LocalDate endDate, Pageable pageable)`
- `getTransaction(UUID transactionId, UUID userId)`

17.3. Create TransactionController

17.4. Build and test

**Verification:**
- [ ] Entity created
- [ ] Service methods implemented
- [ ] Controller endpoints working
- [ ] Unit tests passing

---

### Step 18: Map Legacy Transaction.java

**Duration:** 1 day

**Actions:**

18.1. Create mapping documentation:

| Legacy Method | New Method | Changes |
|--------------|------------|---------|
| `Transaction.recordTransaction()` | `TransactionService.recordTransaction()` | UUID references, proper timestamps |
| `Transaction.searchTransaction()` | `TransactionService.searchTransactions()` | Pagination support, proper date handling |

**Verification:**
- [ ] All legacy methods mapped
- [ ] Migration tests passing

---

## Phase 6: API Gateway Setup

### Step 19: Create API Gateway

**Duration:** 2 days

**Actions:**

19.1. Create api-gateway project with Spring Cloud Gateway

19.2. Configure routes:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: http://localhost:8081
          predicates:
            - Path=/api/v1/auth/**
        - id: account-service
          uri: http://localhost:8082
          predicates:
            - Path=/api/v1/accounts/**
        - id: transaction-service
          uri: http://localhost:8083
          predicates:
            - Path=/api/v1/transactions/**
```

19.3. Add JWT authentication filter

19.4. Add rate limiting

19.5. Test all routes

**Verification:**
- [ ] Gateway routing working
- [ ] Authentication filter working
- [ ] Rate limiting configured

---

## Phase 7: React Frontend Migration

### Step 20: Create Next.js Project

**Duration:** 1 day

**Actions:**

20.1. Initialize project:
```bash
npx create-next-app@latest frontend --typescript --tailwind --eslint --app --src-dir
cd frontend
npm install axios @tanstack/react-query zustand react-hook-form @hookform/resolvers zod
npm install lucide-react class-variance-authority clsx tailwind-merge
```

20.2. Configure project structure

**Verification:**
- [ ] Project created
- [ ] Dependencies installed

---

### Step 21: Implement React Components

**Duration:** 5-7 days

**Actions:**

21.1. Create API service layer

21.2. Create auth store (Zustand)

21.3. Create components:
- LoginForm (replaces login.html)
- RegisterForm (replaces SignUp.html)
- DashboardLayout (replaces afterlogin.jsp)
- AccountOverview (replaces AccountOverview.jsp)
- DepositForm (replaces Deposit.jsp)
- WithdrawForm (replaces Withdraw.jsp)
- TransferForm (replaces Transfer.jsp)
- TransactionHistory (replaces InquireTransactions.jsp)

21.4. Implement routing

21.5. Add form validation

21.6. Test all components

**Verification:**
- [ ] All components created
- [ ] Routing working
- [ ] Forms validating
- [ ] API integration working

---

### Step 22: Map Legacy JSP Pages to React Components

**Duration:** 1 day

**Actions:**

22.1. Create mapping documentation:

| Legacy Page | React Component | Route |
|-------------|-----------------|-------|
| login.html | LoginForm | /login |
| SignUp.html | RegisterForm | /register |
| afterlogin.jsp | DashboardLayout | /dashboard |
| AccountOverview.jsp | AccountOverview | /dashboard/overview |
| Deposit.jsp | DepositForm | /dashboard/deposit |
| Withdraw.jsp | WithdrawForm | /dashboard/withdraw |
| Transfer.jsp | TransferForm | /dashboard/transfer |
| InquireTransactions.jsp | TransactionHistory | /dashboard/transactions |

**Verification:**
- [ ] All pages mapped
- [ ] Functionality preserved

---

## Phase 8: Integration and Testing

### Step 23: Integration Testing

**Duration:** 3-4 days

**Actions:**

23.1. Create integration test suite:
```bash
mkdir -p integration-tests/src/test/java/com/bank/integration
```

23.2. Test end-to-end flows:
- User registration flow
- User login flow
- Account creation flow
- Deposit flow
- Withdrawal flow
- Transfer flow
- Transaction search flow

23.3. Run tests:
```bash
mvn verify -Pintegration-tests
```

**Verification:**
- [ ] All integration tests passing
- [ ] End-to-end flows working

---

### Step 24: Performance Testing

**Duration:** 2 days

**Actions:**

24.1. Set up load testing with k6 or JMeter

24.2. Test scenarios:
- 100 concurrent users
- 1000 requests per minute
- Database connection pool limits

24.3. Optimize based on results

**Verification:**
- [ ] Performance benchmarks met
- [ ] No bottlenecks identified

---

### Step 25: Security Testing

**Duration:** 2 days

**Actions:**

25.1. Run OWASP ZAP scan

25.2. Verify:
- SQL injection protection
- XSS protection
- CSRF protection
- JWT security
- Password hashing

25.3. Fix any vulnerabilities found

**Verification:**
- [ ] No critical vulnerabilities
- [ ] Security best practices followed

---

## Phase 9: Deployment and Cutover

### Step 26: Create Docker Images

**Duration:** 1 day

**Actions:**

26.1. Create Dockerfile for each service

26.2. Build images:
```bash
docker build -t bank/auth-service:1.0.0 ./auth-service
docker build -t bank/account-service:1.0.0 ./account-service
docker build -t bank/transaction-service:1.0.0 ./transaction-service
docker build -t bank/api-gateway:1.0.0 ./api-gateway
docker build -t bank/frontend:1.0.0 ./frontend
```

26.3. Test images locally

**Verification:**
- [ ] All images built
- [ ] Images running correctly

---

### Step 27: Set Up CI/CD Pipeline

**Duration:** 2 days

**Actions:**

27.1. Create GitHub Actions workflow

27.2. Configure:
- Build on PR
- Run tests
- Build Docker images
- Push to registry
- Deploy to staging

**Verification:**
- [ ] Pipeline running
- [ ] Automated deployments working

---

### Step 28: Production Deployment

**Duration:** 1 day

**Actions:**

28.1. Deploy to production environment

28.2. Run smoke tests

28.3. Monitor for issues

28.4. Enable traffic routing

**Verification:**
- [ ] Services deployed
- [ ] Health checks passing
- [ ] Traffic flowing correctly

---

### Step 29: Post-Migration Tasks

**Duration:** 1 week

**Actions:**

29.1. Monitor system performance

29.2. Address any issues

29.3. Send password reset emails to migrated users

29.4. Decommission legacy system (after validation period)

29.5. Update documentation

**Verification:**
- [ ] System stable
- [ ] Users migrated
- [ ] Legacy system decommissioned
- [ ] Documentation updated

---

## Rollback Procedures

### Service Rollback

If issues occur with any microservice:

```bash
# Stop the problematic service
docker stop bank-auth-service

# Start previous version
docker run -d --name bank-auth-service bank/auth-service:0.9.0

# Or revert Kubernetes deployment
kubectl rollout undo deployment/auth-service
```

### Database Rollback

If data migration issues occur:

```bash
# Restore from backup
pg_restore -h localhost -U banking_app -d online_banking backup.dump

# Or run rollback migration
psql -h localhost -U banking_app -d online_banking -f db/rollback/V2__rollback_migration.sql
```

### Full System Rollback

If complete rollback is needed:

1. Stop all new services
2. Restore SQL Server database from backup
3. Restart legacy application
4. Update DNS/load balancer to point to legacy system

---

## Success Criteria

The migration is considered successful when:

1. All users can log in with new credentials
2. All account balances match legacy system
3. All transaction history is preserved
4. All banking operations work correctly
5. Performance meets or exceeds legacy system
6. No critical security vulnerabilities
7. 99.9% uptime maintained during cutover

---

## Support Contacts

- **Technical Lead:** [Name] - [Email]
- **Database Admin:** [Name] - [Email]
- **DevOps Lead:** [Name] - [Email]
- **Security Team:** [Email]

---

*Document Version: 1.0*
*Last Updated: January 2026*

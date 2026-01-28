# Migration Playbook: Java Online Banking System Modernization

## Executive Summary

This playbook provides a comprehensive guide for migrating the legacy Java Online Banking System to a modern technology stack consisting of Java 21, microservices architecture, React frontend, and PostgreSQL database. The migration is designed to be executed in phases to minimize risk and ensure business continuity.

## Current State Analysis

### Existing Technology Stack

The current system is a monolithic Java Servlet/JSP web application developed circa 2012-2018 with the following characteristics:

**Backend Technologies:**
- Java (pre-Java 8 patterns, no build tool configuration)
- Java Servlets for request handling (LoginServlet, SignUpServlet)
- Direct JDBC database access with connection-per-operation pattern
- Microsoft SQL Server database (127.0.0.1:1433)

**Frontend Technologies:**
- HTML frameset architecture (deprecated in HTML5)
- JavaServer Pages (JSP) for dynamic content
- Inline JavaScript for client-side validation
- URL parameter-based context propagation

**Database Schema:**
- Account table: Username (PK), Password, Name
- CheckingAccount table: CheckingAccountNumber (PK), CustomerName, Balance, CustomerID (FK)
- SavingsAccount table: SavingsAccountNumber (PK), CustomerName, Balance, InterestRate, CustomerID (FK)
- Transactions table: TransactionNumber (PK), TransactionAmount, TransactionType, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID (FK)

### Identified Technical Debt and Security Issues

1. **SQL Injection Vulnerabilities**: All database queries use string concatenation instead of prepared statements
2. **Plaintext Password Storage**: No password hashing or encryption
3. **No Session Management**: User context passed via URL parameters, exposing sensitive data
4. **No Connection Pooling**: Each operation creates and destroys database connections
5. **Deprecated APIs**: Usage of raw Vector, new Long(), new Float(), new Double() constructors
6. **No Build Configuration**: Missing Maven/Gradle configuration for dependency management
7. **Frameset UI**: Deprecated HTML frameset architecture
8. **No Input Validation**: Limited server-side validation of user inputs
9. **No Logging Framework**: Uses System.out.println for error logging
10. **No Transaction Management**: No ACID compliance for multi-step operations

## Target State Architecture

### Technology Stack

**Backend:**
- Java 21 LTS with modern language features (records, sealed classes, pattern matching, virtual threads)
- Spring Boot 3.x for microservices framework
- Spring Security 6.x for authentication and authorization
- Spring Data JPA with Hibernate for ORM
- HikariCP for connection pooling
- PostgreSQL 16 database
- Maven or Gradle for build management
- Docker for containerization
- Kubernetes for orchestration (optional)

**Frontend:**
- React 18+ with TypeScript
- Next.js 15 for server-side rendering and routing
- Tailwind CSS for styling
- React Query for server state management
- Zustand or Redux Toolkit for client state management
- Axios for HTTP client

**Infrastructure:**
- RESTful API design with OpenAPI 3.0 specification
- JWT-based authentication
- API Gateway for routing and rate limiting
- Message queue (RabbitMQ/Kafka) for async operations
- Redis for caching and session management

### Microservices Architecture

The monolithic application will be decomposed into the following microservices:

```
                                    +------------------+
                                    |   API Gateway    |
                                    |   (Spring Cloud) |
                                    +--------+---------+
                                             |
              +------------------------------+------------------------------+
              |                              |                              |
    +---------v---------+        +-----------v-----------+        +---------v---------+
    |   Auth Service    |        |   Account Service     |        | Transaction Svc   |
    |                   |        |                       |        |                   |
    | - User Registration|       | - Checking Account    |        | - Record Trans    |
    | - Authentication  |        | - Savings Account     |        | - Search Trans    |
    | - Token Management|        | - Balance Operations  |        | - Transfer        |
    +---------+---------+        +-----------+-----------+        +---------+---------+
              |                              |                              |
              +------------------------------+------------------------------+
                                             |
                                    +--------v---------+
                                    |    PostgreSQL    |
                                    |    Database      |
                                    +------------------+
```

**Service Boundaries:**

1. **Auth Service**: Handles user registration, authentication, password management, and JWT token issuance
2. **Account Service**: Manages checking and savings accounts, including balance inquiries, deposits, and withdrawals
3. **Transaction Service**: Records all financial transactions, provides transaction history and search capabilities
4. **Notification Service** (future): Email/SMS notifications for account activities
5. **API Gateway**: Routes requests, handles authentication, rate limiting, and load balancing

---

## Migration Phases

### Phase 1: Foundation and Infrastructure Setup (Weeks 1-3)

#### 1.1 Development Environment Setup

**Install Java 21 JDK:**
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-21-jdk

# Verify installation
java -version
javac -version

# Set JAVA_HOME
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
```

**Install PostgreSQL 16:**
```bash
# Add PostgreSQL repository
sudo sh -c 'echo "deb http://apt.postgresql.org/pub/repos/apt $(lsb_release -cs)-pgdg main" > /etc/apt/sources.list.d/pgdg.list'
wget --quiet -O - https://www.postgresql.org/media/keys/ACCC4CF8.asc | sudo apt-key add -
sudo apt update
sudo apt install postgresql-16

# Start PostgreSQL
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

**Install Node.js (for React frontend):**
```bash
# Install Node.js 20 LTS
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install -y nodejs

# Verify installation
node -v
npm -v
```

**Install Docker:**
```bash
sudo apt install docker.io docker-compose
sudo usermod -aG docker $USER
```

#### 1.2 Project Structure Setup

Create the following multi-module Maven project structure:

```
online-banking-system/
├── pom.xml (parent POM)
├── docker-compose.yml
├── .gitignore
├── README.md
│
├── common/
│   ├── pom.xml
│   └── src/main/java/com/bank/common/
│       ├── dto/
│       ├── exception/
│       ├── util/
│       └── config/
│
├── auth-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   ├── java/com/bank/auth/
│       │   │   ├── AuthServiceApplication.java
│       │   │   ├── controller/
│       │   │   ├── service/
│       │   │   ├── repository/
│       │   │   ├── entity/
│       │   │   ├── dto/
│       │   │   ├── security/
│       │   │   └── config/
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│
├── account-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   ├── java/com/bank/account/
│       │   │   ├── AccountServiceApplication.java
│       │   │   ├── controller/
│       │   │   ├── service/
│       │   │   ├── repository/
│       │   │   ├── entity/
│       │   │   └── config/
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│
├── transaction-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   ├── java/com/bank/transaction/
│       │   │   ├── TransactionServiceApplication.java
│       │   │   ├── controller/
│       │   │   ├── service/
│       │   │   ├── repository/
│       │   │   ├── entity/
│       │   │   └── config/
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│
├── api-gateway/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       └── main/
│           ├── java/com/bank/gateway/
│           └── resources/
│               └── application.yml
│
└── frontend/
    ├── package.json
    ├── next.config.js
    ├── tsconfig.json
    ├── tailwind.config.js
    ├── Dockerfile
    └── src/
        ├── app/
        ├── components/
        ├── hooks/
        ├── services/
        ├── store/
        └── types/
```

#### 1.3 Parent POM Configuration

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.bank</groupId>
    <artifactId>online-banking-system</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>
    <name>Online Banking System</name>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <properties>
        <java.version>21</java.version>
        <spring-cloud.version>2023.0.0</spring-cloud.version>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <modules>
        <module>common</module>
        <module>auth-service</module>
        <module>account-service</module>
        <module>transaction-service</module>
        <module>api-gateway</module>
    </modules>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <!-- Common dependencies for all modules -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>21</source>
                    <target>21</target>
                    <compilerArgs>
                        <arg>--enable-preview</arg>
                    </compilerArgs>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

#### 1.4 PostgreSQL Database Setup

**Create Database and User:**
```sql
-- Connect as postgres superuser
sudo -u postgres psql

-- Create database
CREATE DATABASE online_banking;

-- Create user with password
CREATE USER banking_app WITH ENCRYPTED PASSWORD 'secure_password_here';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE online_banking TO banking_app;

-- Connect to the database
\c online_banking

-- Grant schema privileges
GRANT ALL ON SCHEMA public TO banking_app;
```

**Create Initial Schema:**
```sql
-- Users table (replaces Account table)
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP WITH TIME ZONE
);

-- Checking accounts table
CREATE TABLE checking_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number VARCHAR(20) UNIQUE NOT NULL,
    user_id UUID NOT NULL REFERENCES users(id),
    balance DECIMAL(15, 2) DEFAULT 0.00,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Savings accounts table
CREATE TABLE savings_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number VARCHAR(20) UNIQUE NOT NULL,
    user_id UUID NOT NULL REFERENCES users(id),
    balance DECIMAL(15, 2) DEFAULT 0.00,
    interest_rate DECIMAL(5, 4) DEFAULT 0.0200,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Transactions table
CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_number VARCHAR(50) UNIQUE NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    from_account_id UUID,
    to_account_id UUID,
    from_account_type VARCHAR(20),
    to_account_type VARCHAR(20),
    user_id UUID NOT NULL REFERENCES users(id),
    description TEXT,
    status VARCHAR(20) DEFAULT 'COMPLETED',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for performance
CREATE INDEX idx_checking_accounts_user_id ON checking_accounts(user_id);
CREATE INDEX idx_savings_accounts_user_id ON savings_accounts(user_id);
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_created_at ON transactions(created_at);
CREATE INDEX idx_transactions_type ON transactions(transaction_type);

-- Refresh tokens table for JWT
CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id),
    token VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
```

---

### Phase 2: Auth Service Implementation (Weeks 4-6)

#### 2.1 Auth Service Dependencies (pom.xml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.bank</groupId>
        <artifactId>online-banking-system</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>auth-service</artifactId>
    <name>Auth Service</name>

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
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.3.0</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

#### 2.2 User Entity (Java 21 with Records)

```java
package com.bank.auth.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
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
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
    
    // Getters and setters omitted for brevity - use Lombok @Data or generate
    
    public enum UserStatus {
        ACTIVE, INACTIVE, SUSPENDED, PENDING_VERIFICATION
    }
}
```

#### 2.3 DTOs Using Java 21 Records

```java
package com.bank.auth.dto;

import jakarta.validation.constraints.*;

// Registration Request
public record RegisterRequest(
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
) {}

// Login Request
public record LoginRequest(
    @NotBlank(message = "Username is required")
    String username,
    
    @NotBlank(message = "Password is required")
    String password
) {}

// Auth Response
public record AuthResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    long expiresIn,
    UserInfo user
) {
    public AuthResponse(String accessToken, String refreshToken, long expiresIn, UserInfo user) {
        this(accessToken, refreshToken, "Bearer", expiresIn, user);
    }
}

// User Info
public record UserInfo(
    String id,
    String username,
    String email,
    String fullName
) {}

// Change Password Request
public record ChangePasswordRequest(
    @NotBlank(message = "Current password is required")
    String currentPassword,
    
    @NotBlank(message = "New password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    String newPassword
) {}
```

#### 2.4 Auth Service Implementation

```java
package com.bank.auth.service;

import com.bank.auth.dto.*;
import com.bank.auth.entity.User;
import com.bank.auth.entity.RefreshToken;
import com.bank.auth.repository.UserRepository;
import com.bank.auth.repository.RefreshTokenRepository;
import com.bank.auth.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {
    
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    
    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if username or email already exists
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        // Create new user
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
        
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        
        if (user.getStatus() != User.UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not active");
        }
        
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
        
        // Invalidate all refresh tokens
        refreshTokenRepository.deleteByUserId(userId);
    }
    
    private AuthResponse generateAuthResponse(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);
        
        // Save refresh token
        var refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setUserId(user.getId());
        refreshTokenEntity.setToken(refreshToken);
        refreshTokenEntity.setExpiresAt(Instant.now().plusSeconds(604800)); // 7 days
        refreshTokenRepository.save(refreshTokenEntity);
        
        var userInfo = new UserInfo(
            user.getId().toString(),
            user.getUsername(),
            user.getEmail(),
            user.getFullName()
        );
        
        return new AuthResponse(accessToken, refreshToken, 3600, userInfo);
    }
}
```

#### 2.5 Auth Controller

```java
package com.bank.auth.controller;

import com.bank.auth.dto.*;
import com.bank.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Authentication and user management endpoints")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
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
    
    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Logout and invalidate tokens")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return ResponseEntity.noContent().build();
    }
}
```

#### 2.6 Mapping Legacy Account.java to New Auth Service

| Legacy Method | New Implementation |
|--------------|-------------------|
| `Account.signUp()` | `AuthService.register()` with password hashing, email validation |
| `Account.signIn()` | `AuthService.login()` with JWT token generation |
| `Account.changePassword()` | `AuthService.changePassword()` with token invalidation |

---

### Phase 3: Account Service Implementation (Weeks 7-9)

#### 3.1 Account Entities

```java
package com.bank.account.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "checking_accounts")
public class CheckingAccount {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "account_number", unique = true, nullable = false, length = 20)
    private String accountNumber;
    
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;
    
    @Column(name = "created_at")
    private Instant createdAt;
    
    @Column(name = "updated_at")
    private Instant updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (accountNumber == null) {
            accountNumber = generateAccountNumber();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
    
    private String generateAccountNumber() {
        return "CHK" + System.currentTimeMillis() + 
               String.format("%04d", (int)(Math.random() * 10000));
    }
    
    public enum AccountStatus {
        ACTIVE, INACTIVE, FROZEN, CLOSED
    }
    
    // Getters and setters
}

@Entity
@Table(name = "savings_accounts")
public class SavingsAccount {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "account_number", unique = true, nullable = false, length = 20)
    private String accountNumber;
    
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Column(name = "interest_rate", precision = 5, scale = 4)
    private BigDecimal interestRate = new BigDecimal("0.0200");
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;
    
    @Column(name = "created_at")
    private Instant createdAt;
    
    @Column(name = "updated_at")
    private Instant updatedAt;
    
    // Similar lifecycle methods and getters/setters
}
```

#### 3.2 Account Service

```java
package com.bank.account.service;

import com.bank.account.dto.*;
import com.bank.account.entity.CheckingAccount;
import com.bank.account.entity.SavingsAccount;
import com.bank.account.repository.CheckingAccountRepository;
import com.bank.account.repository.SavingsAccountRepository;
import com.bank.account.client.TransactionServiceClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AccountService {
    
    private final CheckingAccountRepository checkingAccountRepository;
    private final SavingsAccountRepository savingsAccountRepository;
    private final TransactionServiceClient transactionServiceClient;
    
    public AccountService(CheckingAccountRepository checkingAccountRepository,
                          SavingsAccountRepository savingsAccountRepository,
                          TransactionServiceClient transactionServiceClient) {
        this.checkingAccountRepository = checkingAccountRepository;
        this.savingsAccountRepository = savingsAccountRepository;
        this.transactionServiceClient = transactionServiceClient;
    }
    
    @Transactional
    public CheckingAccountResponse openCheckingAccount(UUID userId, OpenAccountRequest request) {
        // Check if user already has a checking account
        if (checkingAccountRepository.existsByUserId(userId)) {
            throw new IllegalStateException("User already has a checking account");
        }
        
        var account = new CheckingAccount();
        account.setUserId(userId);
        account.setBalance(request.initialDeposit());
        
        account = checkingAccountRepository.save(account);
        
        // Record opening deposit transaction
        if (request.initialDeposit().compareTo(BigDecimal.ZERO) > 0) {
            transactionServiceClient.recordTransaction(new TransactionRequest(
                "DEPOSIT",
                request.initialDeposit(),
                null,
                account.getId(),
                null,
                "CHECKING",
                userId,
                "Initial deposit"
            ));
        }
        
        return mapToCheckingResponse(account);
    }
    
    @Transactional
    public SavingsAccountResponse openSavingsAccount(UUID userId, OpenAccountRequest request) {
        if (savingsAccountRepository.existsByUserId(userId)) {
            throw new IllegalStateException("User already has a savings account");
        }
        
        var account = new SavingsAccount();
        account.setUserId(userId);
        account.setBalance(request.initialDeposit());
        
        account = savingsAccountRepository.save(account);
        
        if (request.initialDeposit().compareTo(BigDecimal.ZERO) > 0) {
            transactionServiceClient.recordTransaction(new TransactionRequest(
                "DEPOSIT",
                request.initialDeposit(),
                null,
                account.getId(),
                null,
                "SAVINGS",
                userId,
                "Initial deposit"
            ));
        }
        
        return mapToSavingsResponse(account);
    }
    
    @Transactional
    public AccountResponse deposit(UUID userId, DepositRequest request) {
        return switch (request.accountType()) {
            case CHECKING -> depositToChecking(userId, request.amount());
            case SAVINGS -> depositToSavings(userId, request.amount());
        };
    }
    
    @Transactional
    public AccountResponse withdraw(UUID userId, WithdrawRequest request) {
        return switch (request.accountType()) {
            case CHECKING -> withdrawFromChecking(userId, request.amount());
            case SAVINGS -> withdrawFromSavings(userId, request.amount());
        };
    }
    
    @Transactional
    public TransferResponse transfer(UUID userId, TransferRequest request) {
        // Validate accounts exist and have sufficient balance
        var fromAccount = getAccountByType(userId, request.fromAccountType());
        var toAccount = getAccountByType(userId, request.toAccountType());
        
        if (fromAccount.getBalance().compareTo(request.amount()) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        
        // Perform transfer
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.amount()));
        toAccount.setBalance(toAccount.getBalance().add(request.amount()));
        
        saveAccount(fromAccount);
        saveAccount(toAccount);
        
        // Record transaction
        transactionServiceClient.recordTransaction(new TransactionRequest(
            "TRANSFER",
            request.amount(),
            fromAccount.getId(),
            toAccount.getId(),
            request.fromAccountType().name(),
            request.toAccountType().name(),
            userId,
            "Transfer between accounts"
        ));
        
        return new TransferResponse(
            fromAccount.getAccountNumber(),
            toAccount.getAccountNumber(),
            request.amount(),
            fromAccount.getBalance(),
            toAccount.getBalance()
        );
    }
    
    public AccountOverviewResponse getAccountOverview(UUID userId) {
        var checkingAccount = checkingAccountRepository.findByUserId(userId).orElse(null);
        var savingsAccount = savingsAccountRepository.findByUserId(userId).orElse(null);
        
        return new AccountOverviewResponse(
            checkingAccount != null ? mapToCheckingResponse(checkingAccount) : null,
            savingsAccount != null ? mapToSavingsResponse(savingsAccount) : null
        );
    }
    
    // Helper methods for mapping and account operations
}
```

#### 3.3 Mapping Legacy CheckingAccount.java and SavingAccount.java

| Legacy Method | New Implementation |
|--------------|-------------------|
| `CheckingAccount.openAcct()` | `AccountService.openCheckingAccount()` with UUID, proper validation |
| `CheckingAccount.getAccno()` | `CheckingAccountRepository.findByUserId()` |
| `CheckingAccount.getBalance()` | `AccountService.getAccountOverview()` |
| `CheckingAccount.deposit()` | `AccountService.deposit()` with transaction recording |
| `CheckingAccount.Withdraw()` | `AccountService.withdraw()` with balance validation |
| `SavingAccount.*` | Similar mappings for savings account operations |

---

### Phase 4: Transaction Service Implementation (Weeks 10-11)

#### 4.1 Transaction Entity

```java
package com.bank.transaction.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "transaction_number", unique = true, nullable = false, length = 50)
    private String transactionNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType transactionType;
    
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    
    @Column(name = "from_account_id")
    private UUID fromAccountId;
    
    @Column(name = "to_account_id")
    private UUID toAccountId;
    
    @Column(name = "from_account_type", length = 20)
    private String fromAccountType;
    
    @Column(name = "to_account_type", length = 20)
    private String toAccountType;
    
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TransactionStatus status = TransactionStatus.COMPLETED;
    
    @Column(name = "created_at")
    private Instant createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        if (transactionNumber == null) {
            transactionNumber = generateTransactionNumber();
        }
    }
    
    private String generateTransactionNumber() {
        return "TXN" + System.currentTimeMillis() + 
               String.format("%04d", (int)(Math.random() * 10000));
    }
    
    public enum TransactionType {
        DEPOSIT, WITHDRAWAL, TRANSFER
    }
    
    public enum TransactionStatus {
        PENDING, COMPLETED, FAILED, REVERSED
    }
    
    // Getters and setters
}
```

#### 4.2 Transaction Service

```java
package com.bank.transaction.service;

import com.bank.transaction.dto.*;
import com.bank.transaction.entity.Transaction;
import com.bank.transaction.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    
    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }
    
    @Transactional
    public TransactionResponse recordTransaction(CreateTransactionRequest request) {
        var transaction = new Transaction();
        transaction.setTransactionType(Transaction.TransactionType.valueOf(request.transactionType()));
        transaction.setAmount(request.amount());
        transaction.setFromAccountId(request.fromAccountId());
        transaction.setToAccountId(request.toAccountId());
        transaction.setFromAccountType(request.fromAccountType());
        transaction.setToAccountType(request.toAccountType());
        transaction.setUserId(request.userId());
        transaction.setDescription(request.description());
        
        transaction = transactionRepository.save(transaction);
        
        return mapToResponse(transaction);
    }
    
    public Page<TransactionResponse> searchTransactions(
            UUID userId, 
            LocalDate startDate, 
            LocalDate endDate,
            String transactionType,
            Pageable pageable) {
        
        Instant startInstant = startDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant endInstant = endDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        
        Page<Transaction> transactions;
        
        if (transactionType != null && !transactionType.isEmpty()) {
            transactions = transactionRepository.findByUserIdAndCreatedAtBetweenAndTransactionType(
                userId, startInstant, endInstant, 
                Transaction.TransactionType.valueOf(transactionType), 
                pageable
            );
        } else {
            transactions = transactionRepository.findByUserIdAndCreatedAtBetween(
                userId, startInstant, endInstant, pageable
            );
        }
        
        return transactions.map(this::mapToResponse);
    }
    
    public TransactionResponse getTransaction(UUID transactionId, UUID userId) {
        var transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        return mapToResponse(transaction);
    }
    
    private TransactionResponse mapToResponse(Transaction transaction) {
        return new TransactionResponse(
            transaction.getId().toString(),
            transaction.getTransactionNumber(),
            transaction.getTransactionType().name(),
            transaction.getAmount(),
            transaction.getFromAccountType(),
            transaction.getToAccountType(),
            transaction.getDescription(),
            transaction.getStatus().name(),
            transaction.getCreatedAt()
        );
    }
}
```

#### 4.3 Mapping Legacy Transaction.java

| Legacy Method | New Implementation |
|--------------|-------------------|
| `Transaction.recordTransaction()` | `TransactionService.recordTransaction()` with proper UUID references |
| `Transaction.searchTransaction()` | `TransactionService.searchTransactions()` with pagination support |

---

### Phase 5: React Frontend Implementation (Weeks 12-15)

#### 5.1 Next.js 15 Project Setup

```bash
# Create Next.js project with TypeScript
npx create-next-app@latest frontend --typescript --tailwind --eslint --app --src-dir

cd frontend

# Install additional dependencies
npm install axios @tanstack/react-query zustand react-hook-form @hookform/resolvers zod
npm install @radix-ui/react-dialog @radix-ui/react-dropdown-menu @radix-ui/react-tabs
npm install lucide-react class-variance-authority clsx tailwind-merge
npm install -D @types/node
```

#### 5.2 Project Structure

```
frontend/src/
├── app/
│   ├── layout.tsx
│   ├── page.tsx
│   ├── (auth)/
│   │   ├── login/
│   │   │   └── page.tsx
│   │   └── register/
│   │       └── page.tsx
│   └── (dashboard)/
│       ├── layout.tsx
│       ├── overview/
│       │   └── page.tsx
│       ├── accounts/
│       │   └── page.tsx
│       ├── transactions/
│       │   └── page.tsx
│       ├── deposit/
│       │   └── page.tsx
│       ├── withdraw/
│       │   └── page.tsx
│       └── transfer/
│       │   └── page.tsx
├── components/
│   ├── ui/
│   │   ├── button.tsx
│   │   ├── input.tsx
│   │   ├── card.tsx
│   │   ├── table.tsx
│   │   └── tabs.tsx
│   ├── layout/
│   │   ├── header.tsx
│   │   ├── sidebar.tsx
│   │   └── footer.tsx
│   └── forms/
│       ├── login-form.tsx
│       ├── register-form.tsx
│       ├── deposit-form.tsx
│       ├── withdraw-form.tsx
│       └── transfer-form.tsx
├── hooks/
│   ├── use-auth.ts
│   ├── use-accounts.ts
│   └── use-transactions.ts
├── services/
│   ├── api.ts
│   ├── auth-service.ts
│   ├── account-service.ts
│   └── transaction-service.ts
├── store/
│   └── auth-store.ts
├── types/
│   ├── auth.ts
│   ├── account.ts
│   └── transaction.ts
└── lib/
    └── utils.ts
```

#### 5.3 API Service Configuration

```typescript
// src/services/api.ts
import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';
import { useAuthStore } from '@/store/auth-store';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1';

export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = useAuthStore.getState().accessToken;
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor for token refresh
api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config;
    
    if (error.response?.status === 401 && originalRequest) {
      const refreshToken = useAuthStore.getState().refreshToken;
      
      if (refreshToken) {
        try {
          const response = await axios.post(`${API_BASE_URL}/auth/refresh`, {
            refreshToken,
          });
          
          const { accessToken, refreshToken: newRefreshToken } = response.data;
          useAuthStore.getState().setTokens(accessToken, newRefreshToken);
          
          originalRequest.headers.Authorization = `Bearer ${accessToken}`;
          return api(originalRequest);
        } catch (refreshError) {
          useAuthStore.getState().logout();
          window.location.href = '/login';
        }
      }
    }
    
    return Promise.reject(error);
  }
);
```

#### 5.4 Auth Store (Zustand)

```typescript
// src/store/auth-store.ts
import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface User {
  id: string;
  username: string;
  email: string;
  fullName: string;
}

interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  setAuth: (user: User, accessToken: string, refreshToken: string) => void;
  setTokens: (accessToken: string, refreshToken: string) => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      user: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,
      
      setAuth: (user, accessToken, refreshToken) =>
        set({
          user,
          accessToken,
          refreshToken,
          isAuthenticated: true,
        }),
      
      setTokens: (accessToken, refreshToken) =>
        set({ accessToken, refreshToken }),
      
      logout: () =>
        set({
          user: null,
          accessToken: null,
          refreshToken: null,
          isAuthenticated: false,
        }),
    }),
    {
      name: 'auth-storage',
    }
  )
);
```

#### 5.5 Dashboard Layout Component

```typescript
// src/app/(dashboard)/layout.tsx
'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/store/auth-store';
import { Sidebar } from '@/components/layout/sidebar';
import { Header } from '@/components/layout/header';

export default function DashboardLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const router = useRouter();
  const { isAuthenticated, user } = useAuthStore();

  useEffect(() => {
    if (!isAuthenticated) {
      router.push('/login');
    }
  }, [isAuthenticated, router]);

  if (!isAuthenticated) {
    return null;
  }

  return (
    <div className="flex h-screen bg-gray-100">
      <Sidebar />
      <div className="flex flex-1 flex-col overflow-hidden">
        <Header user={user} />
        <main className="flex-1 overflow-y-auto p-6">
          {children}
        </main>
      </div>
    </div>
  );
}
```

#### 5.6 Account Overview Component

```typescript
// src/app/(dashboard)/overview/page.tsx
'use client';

import { useQuery } from '@tanstack/react-query';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { accountService } from '@/services/account-service';
import { Skeleton } from '@/components/ui/skeleton';

export default function AccountOverviewPage() {
  const { data: overview, isLoading, error } = useQuery({
    queryKey: ['account-overview'],
    queryFn: () => accountService.getOverview(),
  });

  if (isLoading) {
    return (
      <div className="grid gap-4 md:grid-cols-2">
        <Skeleton className="h-32" />
        <Skeleton className="h-32" />
      </div>
    );
  }

  if (error) {
    return (
      <div className="text-red-500">
        Error loading account overview. Please try again.
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Account Overview</h1>
      
      <div className="grid gap-4 md:grid-cols-2">
        {overview?.checkingAccount && (
          <Card>
            <CardHeader>
              <CardTitle>Checking Account</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-2">
                <p className="text-sm text-gray-500">
                  Account: ****{overview.checkingAccount.accountNumber.slice(-4)}
                </p>
                <p className="text-3xl font-bold">
                  ${overview.checkingAccount.balance.toFixed(2)}
                </p>
                <p className="text-sm text-gray-500">
                  Status: {overview.checkingAccount.status}
                </p>
              </div>
            </CardContent>
          </Card>
        )}
        
        {overview?.savingsAccount && (
          <Card>
            <CardHeader>
              <CardTitle>Savings Account</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-2">
                <p className="text-sm text-gray-500">
                  Account: ****{overview.savingsAccount.accountNumber.slice(-4)}
                </p>
                <p className="text-3xl font-bold">
                  ${overview.savingsAccount.balance.toFixed(2)}
                </p>
                <p className="text-sm text-gray-500">
                  Interest Rate: {(overview.savingsAccount.interestRate * 100).toFixed(2)}%
                </p>
              </div>
            </CardContent>
          </Card>
        )}
      </div>
      
      {!overview?.checkingAccount && !overview?.savingsAccount && (
        <Card>
          <CardContent className="py-8 text-center">
            <p className="text-gray-500">
              You don't have any accounts yet. Open an account to get started.
            </p>
          </CardContent>
        </Card>
      )}
    </div>
  );
}
```

#### 5.7 Mapping Legacy JSP Pages to React Components

| Legacy JSP | React Component | Route |
|-----------|-----------------|-------|
| `login.html` | `LoginForm` | `/login` |
| `SignUp.html` | `RegisterForm` | `/register` |
| `afterlogin.jsp` | `DashboardLayout` + `Sidebar` | `/overview` |
| `AccountOverview.jsp` | `AccountOverviewPage` | `/overview` |
| `OpenBankAccount.jsp` | `OpenAccountPage` | `/accounts/open` |
| `Deposit.jsp` | `DepositPage` | `/deposit` |
| `Withdraw.jsp` | `WithdrawPage` | `/withdraw` |
| `Transfer.jsp` | `TransferPage` | `/transfer` |
| `InquireTransactions.jsp` | `TransactionsPage` | `/transactions` |

---

### Phase 6: Data Migration (Weeks 16-17)

#### 6.1 Data Migration Strategy

The migration from SQL Server to PostgreSQL requires careful planning to ensure data integrity and minimal downtime.

**Pre-Migration Steps:**

1. Create a complete backup of the SQL Server database
2. Analyze data types and convert as needed
3. Create migration scripts with validation
4. Set up a staging PostgreSQL environment for testing

#### 6.2 Data Type Mapping

| SQL Server Type | PostgreSQL Type | Notes |
|----------------|-----------------|-------|
| `varchar(50)` | `VARCHAR(50)` | Direct mapping |
| `float` | `DECIMAL(15,2)` | Better precision for currency |
| `datetime` | `TIMESTAMP WITH TIME ZONE` | Timezone aware |

#### 6.3 Migration Script

```sql
-- Migration script: SQL Server to PostgreSQL

-- Step 1: Migrate Users (from Account table)
INSERT INTO users (id, username, email, password_hash, full_name, created_at)
SELECT 
    gen_random_uuid(),
    Username,
    CONCAT(Username, '@migrated.local'), -- Placeholder email
    -- Note: Passwords need to be re-hashed with BCrypt
    '$2a$10$placeholder_hash_requires_reset',
    Name,
    CURRENT_TIMESTAMP
FROM legacy_account;

-- Step 2: Migrate Checking Accounts
INSERT INTO checking_accounts (id, account_number, user_id, balance, created_at)
SELECT 
    gen_random_uuid(),
    ca.CheckingAccountNumber,
    u.id,
    ca.Balance,
    CURRENT_TIMESTAMP
FROM legacy_checking_account ca
JOIN users u ON u.username = ca.CustomerID;

-- Step 3: Migrate Savings Accounts
INSERT INTO savings_accounts (id, account_number, user_id, balance, interest_rate, created_at)
SELECT 
    gen_random_uuid(),
    sa.SavingsAccountNumber,
    u.id,
    sa.Balance,
    COALESCE(sa.InterestRate, 0.02),
    CURRENT_TIMESTAMP
FROM legacy_savings_account sa
JOIN users u ON u.username = sa.CustomerID;

-- Step 4: Migrate Transactions
INSERT INTO transactions (
    id, transaction_number, transaction_type, amount, 
    from_account_type, to_account_type, user_id, created_at
)
SELECT 
    gen_random_uuid(),
    t.TransactionNumber,
    UPPER(t.TransactionType),
    t.TransactionAmount,
    t.FromAccount,
    t.ToAccount,
    u.id,
    TO_TIMESTAMP(CONCAT(t.TransactionDate, ' ', t.TransactionTime), 'YYYY-MM-DD HH24:MI:SS')
FROM legacy_transactions t
JOIN users u ON u.username = t.CustomerID;
```

#### 6.4 Password Reset Strategy

Since legacy passwords are stored in plaintext, all users must reset their passwords after migration:

1. Generate temporary password reset tokens for all migrated users
2. Send password reset emails to users (using placeholder emails initially)
3. Require password reset on first login
4. Implement password complexity requirements

---

### Phase 7: API Gateway and Integration (Weeks 18-19)

#### 7.1 Spring Cloud Gateway Configuration

```yaml
# api-gateway/src/main/resources/application.yml
server:
  port: 8080

spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: lb://auth-service
          predicates:
            - Path=/api/v1/auth/**
          filters:
            - StripPrefix=0
            
        - id: account-service
          uri: lb://account-service
          predicates:
            - Path=/api/v1/accounts/**
          filters:
            - StripPrefix=0
            - AuthenticationFilter
            
        - id: transaction-service
          uri: lb://transaction-service
          predicates:
            - Path=/api/v1/transactions/**
          filters:
            - StripPrefix=0
            - AuthenticationFilter

      default-filters:
        - name: RequestRateLimiter
          args:
            redis-rate-limiter.replenishRate: 10
            redis-rate-limiter.burstCapacity: 20
            
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

#### 7.2 API Documentation (OpenAPI 3.0)

```yaml
openapi: 3.0.3
info:
  title: Online Banking System API
  description: RESTful API for the modernized Online Banking System
  version: 1.0.0
  
servers:
  - url: http://localhost:8080/api/v1
    description: Development server

paths:
  /auth/register:
    post:
      tags:
        - Authentication
      summary: Register a new user
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/RegisterRequest'
      responses:
        '201':
          description: User registered successfully
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/AuthResponse'
                
  /auth/login:
    post:
      tags:
        - Authentication
      summary: Authenticate user
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/LoginRequest'
      responses:
        '200':
          description: Authentication successful
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/AuthResponse'

  /accounts/overview:
    get:
      tags:
        - Accounts
      summary: Get account overview
      security:
        - bearerAuth: []
      responses:
        '200':
          description: Account overview retrieved
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/AccountOverview'

  /accounts/deposit:
    post:
      tags:
        - Accounts
      summary: Deposit funds
      security:
        - bearerAuth: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/DepositRequest'
      responses:
        '200':
          description: Deposit successful

  /transactions/search:
    get:
      tags:
        - Transactions
      summary: Search transactions
      security:
        - bearerAuth: []
      parameters:
        - name: startDate
          in: query
          schema:
            type: string
            format: date
        - name: endDate
          in: query
          schema:
            type: string
            format: date
        - name: type
          in: query
          schema:
            type: string
            enum: [DEPOSIT, WITHDRAWAL, TRANSFER]
      responses:
        '200':
          description: Transactions retrieved
          content:
            application/json:
              schema:
                type: array
                items:
                  $ref: '#/components/schemas/Transaction'

components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
      
  schemas:
    RegisterRequest:
      type: object
      required:
        - username
        - email
        - password
        - fullName
      properties:
        username:
          type: string
          minLength: 3
          maxLength: 50
        email:
          type: string
          format: email
        password:
          type: string
          minLength: 8
        fullName:
          type: string
        phoneNumber:
          type: string
          
    LoginRequest:
      type: object
      required:
        - username
        - password
      properties:
        username:
          type: string
        password:
          type: string
          
    AuthResponse:
      type: object
      properties:
        accessToken:
          type: string
        refreshToken:
          type: string
        tokenType:
          type: string
        expiresIn:
          type: integer
        user:
          $ref: '#/components/schemas/UserInfo'
          
    UserInfo:
      type: object
      properties:
        id:
          type: string
        username:
          type: string
        email:
          type: string
        fullName:
          type: string
          
    AccountOverview:
      type: object
      properties:
        checkingAccount:
          $ref: '#/components/schemas/CheckingAccount'
        savingsAccount:
          $ref: '#/components/schemas/SavingsAccount'
          
    CheckingAccount:
      type: object
      properties:
        id:
          type: string
        accountNumber:
          type: string
        balance:
          type: number
        status:
          type: string
          
    SavingsAccount:
      type: object
      properties:
        id:
          type: string
        accountNumber:
          type: string
        balance:
          type: number
        interestRate:
          type: number
        status:
          type: string
          
    DepositRequest:
      type: object
      required:
        - accountType
        - amount
      properties:
        accountType:
          type: string
          enum: [CHECKING, SAVINGS]
        amount:
          type: number
          minimum: 0.01
          
    Transaction:
      type: object
      properties:
        id:
          type: string
        transactionNumber:
          type: string
        transactionType:
          type: string
        amount:
          type: number
        fromAccountType:
          type: string
        toAccountType:
          type: string
        description:
          type: string
        status:
          type: string
        createdAt:
          type: string
          format: date-time
```

---

### Phase 8: Testing Strategy (Weeks 20-21)

#### 8.1 Unit Testing

```java
// Example: AuthServiceTest.java
package com.bank.auth.service;

import com.bank.auth.dto.*;
import com.bank.auth.entity.User;
import com.bank.auth.repository.UserRepository;
import com.bank.auth.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    
    @InjectMocks
    private AuthService authService;
    
    @Test
    void register_WithValidRequest_ShouldCreateUser() {
        // Given
        var request = new RegisterRequest(
            "testuser",
            "test@example.com",
            "Password123!",
            "Test User",
            null
        );
        
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
        when(jwtTokenProvider.generateAccessToken(any())).thenReturn("accessToken");
        when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("refreshToken");
        
        // When
        var response = authService.register(request);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isEqualTo("accessToken");
        assertThat(response.user().username()).isEqualTo("testuser");
        
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    void register_WithExistingUsername_ShouldThrowException() {
        // Given
        var request = new RegisterRequest(
            "existinguser",
            "test@example.com",
            "Password123!",
            "Test User",
            null
        );
        
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);
        
        // When/Then
        assertThatThrownBy(() -> authService.register(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Username already exists");
    }
    
    @Test
    void login_WithValidCredentials_ShouldReturnTokens() {
        // Given
        var request = new LoginRequest("testuser", "password");
        var user = new User();
        user.setUsername("testuser");
        user.setPasswordHash("hashedPassword");
        user.setStatus(User.UserStatus.ACTIVE);
        
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(any())).thenReturn("accessToken");
        when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("refreshToken");
        
        // When
        var response = authService.login(request);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isEqualTo("accessToken");
    }
}
```

#### 8.2 Integration Testing

```java
// Example: AccountControllerIntegrationTest.java
package com.bank.account.controller;

import com.bank.account.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class AccountControllerIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test");
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    @WithMockUser(username = "testuser")
    void getAccountOverview_ShouldReturnAccounts() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/overview"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
    
    @Test
    @WithMockUser(username = "testuser")
    void deposit_WithValidRequest_ShouldSucceed() throws Exception {
        String requestBody = """
            {
                "accountType": "CHECKING",
                "amount": 100.00
            }
            """;
        
        mockMvc.perform(post("/api/v1/accounts/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk());
    }
}
```

#### 8.3 Frontend Testing (React Testing Library)

```typescript
// src/__tests__/components/LoginForm.test.tsx
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { LoginForm } from '@/components/forms/login-form';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: { retry: false },
  },
});

const wrapper = ({ children }: { children: React.ReactNode }) => (
  <QueryClientProvider client={queryClient}>
    {children}
  </QueryClientProvider>
);

describe('LoginForm', () => {
  it('renders login form fields', () => {
    render(<LoginForm />, { wrapper });
    
    expect(screen.getByLabelText(/username/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /login/i })).toBeInTheDocument();
  });
  
  it('shows validation errors for empty fields', async () => {
    render(<LoginForm />, { wrapper });
    
    fireEvent.click(screen.getByRole('button', { name: /login/i }));
    
    await waitFor(() => {
      expect(screen.getByText(/username is required/i)).toBeInTheDocument();
      expect(screen.getByText(/password is required/i)).toBeInTheDocument();
    });
  });
  
  it('submits form with valid credentials', async () => {
    render(<LoginForm />, { wrapper });
    
    fireEvent.change(screen.getByLabelText(/username/i), {
      target: { value: 'testuser' },
    });
    fireEvent.change(screen.getByLabelText(/password/i), {
      target: { value: 'password123' },
    });
    fireEvent.click(screen.getByRole('button', { name: /login/i }));
    
    await waitFor(() => {
      // Assert login was attempted
    });
  });
});
```

---

### Phase 9: Deployment and DevOps (Weeks 22-24)

#### 9.1 Docker Configuration

**Auth Service Dockerfile:**
```dockerfile
# auth-service/Dockerfile
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Docker Compose:**
```yaml
# docker-compose.yml
version: '3.8'

services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: online_banking
      POSTGRES_USER: banking_app
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./init-scripts:/docker-entrypoint-initdb.d
    ports:
      - "5432:5432"
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U banking_app -d online_banking"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data

  auth-service:
    build: ./auth-service
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/online_banking
      SPRING_DATASOURCE_USERNAME: banking_app
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
    ports:
      - "8081:8081"
    depends_on:
      postgres:
        condition: service_healthy

  account-service:
    build: ./account-service
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/online_banking
      SPRING_DATASOURCE_USERNAME: banking_app
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
    ports:
      - "8082:8082"
    depends_on:
      postgres:
        condition: service_healthy

  transaction-service:
    build: ./transaction-service
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/online_banking
      SPRING_DATASOURCE_USERNAME: banking_app
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
    ports:
      - "8083:8083"
    depends_on:
      postgres:
        condition: service_healthy

  api-gateway:
    build: ./api-gateway
    environment:
      AUTH_SERVICE_URL: http://auth-service:8081
      ACCOUNT_SERVICE_URL: http://account-service:8082
      TRANSACTION_SERVICE_URL: http://transaction-service:8083
    ports:
      - "8080:8080"
    depends_on:
      - auth-service
      - account-service
      - transaction-service

  frontend:
    build: ./frontend
    environment:
      NEXT_PUBLIC_API_URL: http://api-gateway:8080/api/v1
    ports:
      - "3000:3000"
    depends_on:
      - api-gateway

volumes:
  postgres_data:
  redis_data:
```

#### 9.2 CI/CD Pipeline (GitHub Actions)

```yaml
# .github/workflows/ci-cd.yml
name: CI/CD Pipeline

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

env:
  JAVA_VERSION: '21'
  NODE_VERSION: '20'

jobs:
  test-backend:
    runs-on: ubuntu-latest
    
    services:
      postgres:
        image: postgres:16
        env:
          POSTGRES_DB: test_db
          POSTGRES_USER: test
          POSTGRES_PASSWORD: test
        ports:
          - 5432:5432
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5
    
    steps:
      - uses: actions/checkout@v4
      
      - name: Set up JDK 21
        uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: 'temurin'
          cache: maven
      
      - name: Run tests
        run: mvn clean verify
        env:
          SPRING_DATASOURCE_URL: jdbc:postgresql://localhost:5432/test_db
          SPRING_DATASOURCE_USERNAME: test
          SPRING_DATASOURCE_PASSWORD: test
      
      - name: Upload coverage report
        uses: codecov/codecov-action@v3

  test-frontend:
    runs-on: ubuntu-latest
    
    steps:
      - uses: actions/checkout@v4
      
      - name: Set up Node.js
        uses: actions/setup-node@v4
        with:
          node-version: ${{ env.NODE_VERSION }}
          cache: 'npm'
          cache-dependency-path: frontend/package-lock.json
      
      - name: Install dependencies
        run: npm ci
        working-directory: frontend
      
      - name: Run linter
        run: npm run lint
        working-directory: frontend
      
      - name: Run tests
        run: npm test -- --coverage
        working-directory: frontend

  build-and-push:
    needs: [test-backend, test-frontend]
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    
    steps:
      - uses: actions/checkout@v4
      
      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3
      
      - name: Login to Container Registry
        uses: docker/login-action@v3
        with:
          registry: ghcr.io
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}
      
      - name: Build and push images
        run: |
          docker-compose build
          docker-compose push
```

---

## Linting and Code Quality

### Backend Linting Configuration

**Checkstyle Configuration (checkstyle.xml):**
```xml
<?xml version="1.0"?>
<!DOCTYPE module PUBLIC
    "-//Checkstyle//DTD Checkstyle Configuration 1.3//EN"
    "https://checkstyle.org/dtds/configuration_1_3.dtd">
<module name="Checker">
    <module name="TreeWalker">
        <module name="JavadocMethod"/>
        <module name="JavadocType"/>
        <module name="ConstantName"/>
        <module name="LocalFinalVariableName"/>
        <module name="LocalVariableName"/>
        <module name="MemberName"/>
        <module name="MethodName"/>
        <module name="PackageName"/>
        <module name="ParameterName"/>
        <module name="TypeName"/>
        <module name="AvoidStarImport"/>
        <module name="IllegalImport"/>
        <module name="RedundantImport"/>
        <module name="UnusedImports"/>
        <module name="EmptyBlock"/>
        <module name="LeftCurly"/>
        <module name="NeedBraces"/>
        <module name="RightCurly"/>
    </module>
</module>
```

**Maven Plugin Configuration:**
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-checkstyle-plugin</artifactId>
    <version>3.3.1</version>
    <configuration>
        <configLocation>checkstyle.xml</configLocation>
        <consoleOutput>true</consoleOutput>
        <failsOnError>true</failsOnError>
    </configuration>
    <executions>
        <execution>
            <id>validate</id>
            <phase>validate</phase>
            <goals>
                <goal>check</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

### Frontend Linting Configuration

**ESLint Configuration (.eslintrc.json):**
```json
{
  "extends": [
    "next/core-web-vitals",
    "eslint:recommended",
    "plugin:@typescript-eslint/recommended",
    "plugin:react-hooks/recommended",
    "prettier"
  ],
  "parser": "@typescript-eslint/parser",
  "plugins": ["@typescript-eslint"],
  "rules": {
    "@typescript-eslint/no-unused-vars": "error",
    "@typescript-eslint/explicit-function-return-type": "warn",
    "react-hooks/rules-of-hooks": "error",
    "react-hooks/exhaustive-deps": "warn",
    "no-console": "warn"
  }
}
```

### Common Linting Issues and Fixes

Based on historical analysis, the following are common issues encountered during migration:

| Issue | Frequency | Fix |
|-------|-----------|-----|
| Unused imports | High | Remove unused imports, configure IDE auto-cleanup |
| Missing type annotations | High | Add explicit TypeScript types |
| SQL injection vulnerabilities | Critical | Use parameterized queries/JPA |
| Hardcoded credentials | Critical | Use environment variables |
| Missing null checks | Medium | Use Optional or null-safe operators |
| Inconsistent naming | Medium | Follow naming conventions |
| Missing error handling | Medium | Add try-catch blocks with proper logging |
| Deprecated API usage | Medium | Replace with modern alternatives |

---

## Risk Assessment and Mitigation

### Technical Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Data loss during migration | High | Low | Multiple backups, staged migration, validation scripts |
| Performance degradation | Medium | Medium | Load testing, performance benchmarks, caching |
| Security vulnerabilities | High | Medium | Security audit, penetration testing, code review |
| Integration failures | Medium | Medium | Comprehensive integration tests, API contracts |
| Downtime during cutover | High | Low | Blue-green deployment, rollback plan |

### Business Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| User adoption issues | Medium | Medium | Training, documentation, gradual rollout |
| Extended timeline | Medium | Medium | Agile methodology, regular checkpoints |
| Budget overrun | Medium | Low | Fixed-price contracts, contingency budget |

---

## Timeline Summary

| Phase | Duration | Key Deliverables |
|-------|----------|------------------|
| Phase 1: Foundation | Weeks 1-3 | Dev environment, project structure, database schema |
| Phase 2: Auth Service | Weeks 4-6 | User registration, authentication, JWT tokens |
| Phase 3: Account Service | Weeks 7-9 | Account management, deposits, withdrawals |
| Phase 4: Transaction Service | Weeks 10-11 | Transaction recording, search functionality |
| Phase 5: React Frontend | Weeks 12-15 | Complete UI with all banking features |
| Phase 6: Data Migration | Weeks 16-17 | SQL Server to PostgreSQL migration |
| Phase 7: API Gateway | Weeks 18-19 | Service integration, API documentation |
| Phase 8: Testing | Weeks 20-21 | Unit, integration, and E2E tests |
| Phase 9: Deployment | Weeks 22-24 | Docker, CI/CD, production deployment |

**Total Duration: 24 weeks (6 months)**

---

## Appendix A: Java 21 Features to Leverage

1. **Records**: Use for DTOs and immutable data classes
2. **Sealed Classes**: Use for type hierarchies (e.g., AccountType)
3. **Pattern Matching**: Use in switch expressions for cleaner code
4. **Virtual Threads**: Use for high-throughput I/O operations
5. **Text Blocks**: Use for SQL queries and JSON templates
6. **Enhanced Switch**: Use for cleaner conditional logic

## Appendix B: Security Checklist

- [ ] Implement password hashing with BCrypt
- [ ] Configure HTTPS/TLS for all communications
- [ ] Implement rate limiting on authentication endpoints
- [ ] Add CSRF protection for state-changing operations
- [ ] Implement input validation on all endpoints
- [ ] Configure CORS properly for frontend
- [ ] Implement audit logging for sensitive operations
- [ ] Set up security headers (CSP, X-Frame-Options, etc.)
- [ ] Implement account lockout after failed attempts
- [ ] Regular security dependency updates

## Appendix C: Monitoring and Observability

- **Metrics**: Micrometer + Prometheus
- **Logging**: SLF4J + Logback with structured logging
- **Tracing**: OpenTelemetry for distributed tracing
- **Alerting**: Grafana for dashboards and alerts
- **Health Checks**: Spring Boot Actuator endpoints

---

*Document Version: 1.0*
*Last Updated: January 2026*
*Author: Migration Team*

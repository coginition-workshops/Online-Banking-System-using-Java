# Spring Boot Migration Planning
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive migration plan for transitioning the Online Banking System from a legacy Java Servlet/JSP architecture to Spring Boot 3.2.x. The migration will modernize the application architecture, improve maintainability, and enable cloud-native deployment capabilities.

---

## 1. Current Architecture Analysis

### 1.1 Existing Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           CURRENT ARCHITECTURE                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              PRESENTATION LAYER                                  │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
    │  │ index.html  │  │ login.html  │  │ *.jsp files │  │ Display.html│            │
    │  │ (Frameset)  │  │             │  │ (10 pages)  │  │             │            │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘            │
    └─────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              CONTROLLER LAYER                                    │
    │  ┌─────────────────────────┐  ┌─────────────────────────┐                       │
    │  │    LoginServlet.java    │  │   SignUpServlet.java    │                       │
    │  │  (javax.servlet.http)   │  │  (javax.servlet.http)   │                       │
    │  └─────────────────────────┘  └─────────────────────────┘                       │
    └─────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              BUSINESS LAYER                                      │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
    │  │ Account.java│  │ Checking    │  │ Savings     │  │ Transaction │            │
    │  │             │  │ Account.java│  │ Account.java│  │ .java       │            │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘            │
    └─────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              DATA ACCESS LAYER                                   │
    │  ┌─────────────────────────────────────────────────────────────────────────────┐│
    │  │                         DBConnection.java                                    ││
    │  │                    (Direct JDBC, Connection-per-operation)                   ││
    │  └─────────────────────────────────────────────────────────────────────────────┘│
    └─────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              DATABASE                                            │
    │  ┌─────────────────────────────────────────────────────────────────────────────┐│
    │  │                    Microsoft SQL Server (127.0.0.1:1433)                     ││
    │  └─────────────────────────────────────────────────────────────────────────────┘│
    └─────────────────────────────────────────────────────────────────────────────────┘
```

### 1.2 Current Technology Stack

| Layer | Technology | Issues |
|-------|------------|--------|
| Presentation | HTML Framesets, JSP | Deprecated, no separation of concerns |
| Controller | Raw Servlets (javax.servlet) | No MVC framework, deprecated namespace |
| Business | Plain Java classes | No dependency injection, tight coupling |
| Data Access | Direct JDBC | No connection pooling, SQL injection risk |
| Database | SQL Server | Hardcoded credentials |

---

## 2. Target Architecture

### 2.1 Spring Boot Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           TARGET ARCHITECTURE (Spring Boot 3.2.x)                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              PRESENTATION LAYER                                  │
    │  ┌─────────────────────────────────────────────────────────────────────────────┐│
    │  │                         Thymeleaf Templates                                  ││
    │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        ││
    │  │  │ layout.html │  │ login.html  │  │ dashboard   │  │ accounts    │        ││
    │  │  │ (fragments) │  │             │  │ .html       │  │ .html       │        ││
    │  │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        ││
    │  └─────────────────────────────────────────────────────────────────────────────┘│
    └─────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              CONTROLLER LAYER                                    │
    │  ┌─────────────────────────────────────────────────────────────────────────────┐│
    │  │                         Spring MVC Controllers                               ││
    │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        ││
    │  │  │ Auth        │  │ Account     │  │ Transaction │  │ Transfer    │        ││
    │  │  │ Controller  │  │ Controller  │  │ Controller  │  │ Controller  │        ││
    │  │  │ @Controller │  │ @Controller │  │ @Controller │  │ @Controller │        ││
    │  │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        ││
    │  └─────────────────────────────────────────────────────────────────────────────┘│
    └─────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              SERVICE LAYER                                       │
    │  ┌─────────────────────────────────────────────────────────────────────────────┐│
    │  │                         Spring Services (@Service)                           ││
    │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        ││
    │  │  │ User        │  │ Account     │  │ Transaction │  │ Audit       │        ││
    │  │  │ Service     │  │ Service     │  │ Service     │  │ Service     │        ││
    │  │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        ││
    │  └─────────────────────────────────────────────────────────────────────────────┘│
    └─────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              DATA ACCESS LAYER                                   │
    │  ┌─────────────────────────────────────────────────────────────────────────────┐│
    │  │                    Spring Data JPA Repositories                              ││
    │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        ││
    │  │  │ User        │  │ Account     │  │ Transaction │  │ Audit       │        ││
    │  │  │ Repository  │  │ Repository  │  │ Repository  │  │ Repository  │        ││
    │  │  │ @Repository │  │ @Repository │  │ @Repository │  │ @Repository │        ││
    │  │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        ││
    │  └─────────────────────────────────────────────────────────────────────────────┘│
    └─────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              DATABASE                                            │
    │  ┌─────────────────────────────────────────────────────────────────────────────┐│
    │  │              HikariCP Connection Pool → SQL Server                           ││
    │  └─────────────────────────────────────────────────────────────────────────────┘│
    └─────────────────────────────────────────────────────────────────────────────────┘
```

### 2.2 Target Technology Stack

| Layer | Technology | Benefits |
|-------|------------|----------|
| Presentation | Thymeleaf 3.1.x | Server-side templating, natural templates |
| Controller | Spring MVC 6.1.x | Annotation-based, REST support |
| Service | Spring Framework 6.1.x | Dependency injection, AOP |
| Data Access | Spring Data JPA 3.2.x | Repository pattern, query methods |
| Security | Spring Security 6.2.x | Authentication, authorization, CSRF |
| Database | HikariCP + SQL Server | Connection pooling, performance |

---

## 3. Migration Strategy

### 3.1 Migration Approach: Strangler Fig Pattern

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    STRANGLER FIG MIGRATION PATTERN                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Phase 1: Coexistence          Phase 2: Gradual Migration       Phase 3: Completion
    ══════════════════            ════════════════════════         ══════════════════

    ┌─────────────────┐           ┌─────────────────┐              ┌─────────────────┐
    │   Load Balancer │           │   Load Balancer │              │   Load Balancer │
    └────────┬────────┘           └────────┬────────┘              └────────┬────────┘
             │                             │                                │
    ┌────────┴────────┐           ┌────────┴────────┐              ┌───────┴────────┐
    │                 │           │                 │              │                │
    ▼                 ▼           ▼                 ▼              ▼                ▼
┌───────┐       ┌───────┐    ┌───────┐       ┌───────┐       ┌───────────────────────┐
│Legacy │       │Spring │    │Legacy │       │Spring │       │      Spring Boot      │
│Servlet│       │ Boot  │    │(Auth) │       │ Boot  │       │    (All Features)     │
│(100%) │       │ (0%)  │    │(20%)  │       │(80%)  │       │       (100%)          │
└───────┘       └───────┘    └───────┘       └───────┘       └───────────────────────┘
    │               │            │               │                       │
    └───────┬───────┘            └───────┬───────┘                       │
            │                            │                               │
            ▼                            ▼                               ▼
    ┌───────────────┐           ┌───────────────┐              ┌───────────────┐
    │   SQL Server  │           │   SQL Server  │              │   SQL Server  │
    └───────────────┘           └───────────────┘              └───────────────┘

    Week 11-12                   Week 13-16                     Week 17-18
```

### 3.2 Migration Phases

| Phase | Duration | Scope | Risk |
|-------|----------|-------|------|
| Phase 1: Foundation | Week 11-12 | Project setup, Spring Boot skeleton | LOW |
| Phase 2: Data Layer | Week 13-14 | JPA entities, repositories | MEDIUM |
| Phase 3: Service Layer | Week 14-15 | Business logic migration | MEDIUM |
| Phase 4: Controller Layer | Week 15-16 | Controllers, security | HIGH |
| Phase 5: UI Migration | Week 16-17 | Thymeleaf templates | MEDIUM |
| Phase 6: Cutover | Week 17-18 | Testing, deployment | HIGH |

---

## 4. Phase 1: Foundation Setup

### 4.1 Project Structure

```
online-banking-system/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── banking/
│   │   │           ├── OnlineBankingApplication.java
│   │   │           ├── config/
│   │   │           │   ├── SecurityConfig.java
│   │   │           │   ├── DatabaseConfig.java
│   │   │           │   └── WebConfig.java
│   │   │           ├── controller/
│   │   │           │   ├── AuthController.java
│   │   │           │   ├── AccountController.java
│   │   │           │   ├── TransactionController.java
│   │   │           │   └── TransferController.java
│   │   │           ├── service/
│   │   │           │   ├── UserService.java
│   │   │           │   ├── AccountService.java
│   │   │           │   ├── TransactionService.java
│   │   │           │   └── AuditService.java
│   │   │           ├── repository/
│   │   │           │   ├── UserRepository.java
│   │   │           │   ├── AccountRepository.java
│   │   │           │   └── TransactionRepository.java
│   │   │           ├── entity/
│   │   │           │   ├── User.java
│   │   │           │   ├── CheckingAccount.java
│   │   │           │   ├── SavingsAccount.java
│   │   │           │   └── Transaction.java
│   │   │           ├── dto/
│   │   │           │   ├── LoginRequest.java
│   │   │           │   ├── AccountDTO.java
│   │   │           │   └── TransactionDTO.java
│   │   │           └── exception/
│   │   │               ├── GlobalExceptionHandler.java
│   │   │               └── InsufficientFundsException.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       ├── templates/
│   │       │   ├── layout/
│   │       │   │   └── main.html
│   │       │   ├── auth/
│   │       │   │   ├── login.html
│   │       │   │   └── signup.html
│   │       │   ├── account/
│   │       │   │   ├── overview.html
│   │       │   │   ├── open.html
│   │       │   │   └── details.html
│   │       │   └── transaction/
│   │       │       ├── deposit.html
│   │       │       ├── withdraw.html
│   │       │       ├── transfer.html
│   │       │       └── history.html
│   │       └── static/
│   │           ├── css/
│   │           ├── js/
│   │           └── images/
│   └── test/
│       └── java/
│           └── com/
│               └── banking/
│                   ├── controller/
│                   ├── service/
│                   └── repository/
└── docker-compose.yml
```

### 4.2 Maven Configuration (pom.xml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.2</version>
        <relativePath/>
    </parent>
    
    <groupId>com.banking</groupId>
    <artifactId>online-banking-system</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>
    <name>Online Banking System</name>
    <description>Modernized Online Banking System with Spring Boot</description>
    
    <properties>
        <java.version>21</java.version>
        <spring-boot.version>3.2.2</spring-boot.version>
    </properties>
    
    <dependencies>
        <!-- Spring Boot Starters -->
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
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <!-- Thymeleaf Extras -->
        <dependency>
            <groupId>org.thymeleaf.extras</groupId>
            <artifactId>thymeleaf-extras-springsecurity6</artifactId>
        </dependency>
        <dependency>
            <groupId>nz.net.ultraq.thymeleaf</groupId>
            <artifactId>thymeleaf-layout-dialect</artifactId>
        </dependency>
        
        <!-- Database -->
        <dependency>
            <groupId>com.microsoft.sqlserver</groupId>
            <artifactId>mssql-jdbc</artifactId>
            <version>12.6.1.jre11</version>
        </dependency>
        
        <!-- Password Encoding -->
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-crypto</artifactId>
        </dependency>
        
        <!-- Development Tools -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
        
        <!-- Testing -->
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
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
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

### 4.3 Application Configuration (application.yml)

```yaml
# application.yml
spring:
  application:
    name: online-banking-system
  
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}
  
  datasource:
    url: ${DB_URL:jdbc:sqlserver://localhost:1433;databaseName=BankDB;encrypt=true;trustServerCertificate=true}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      idle-timeout: 300000
      connection-timeout: 20000
      max-lifetime: 1200000
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.SQLServerDialect
  
  thymeleaf:
    cache: false
    prefix: classpath:/templates/
    suffix: .html
    mode: HTML

server:
  port: ${SERVER_PORT:8080}
  servlet:
    session:
      timeout: 30m
      cookie:
        http-only: true
        secure: true

logging:
  level:
    root: INFO
    com.banking: DEBUG
    org.springframework.security: DEBUG

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when_authorized
```

### 4.4 Main Application Class

```java
// OnlineBankingApplication.java
package com.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class OnlineBankingApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(OnlineBankingApplication.class, args);
    }
}
```

---

## 5. Phase 2: Data Layer Migration

### 5.1 Entity Mapping

#### 5.1.1 Legacy to JPA Entity Mapping

| Legacy Class | JPA Entity | Table |
|--------------|------------|-------|
| Account.java | User.java | Account |
| CheckingAccount.java | CheckingAccount.java | CheckingAccount |
| SavingsAccount.java | SavingsAccount.java | SavingsAccount |
| Transaction.java | Transaction.java | Transactions |

#### 5.1.2 User Entity

```java
// entity/User.java
package com.banking.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

@Entity
@Table(name = "Account")
public class User {
    
    @Id
    @Column(name = "Username", length = 50)
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;
    
    @Column(name = "Password", length = 255, nullable = false)
    @NotBlank(message = "Password is required")
    private String password;
    
    @Column(name = "Name", length = 50)
    @NotBlank(message = "Name is required")
    private String name;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CheckingAccount> checkingAccounts;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SavingsAccount> savingsAccounts;
    
    // Constructors
    public User() {}
    
    public User(String username, String password, String name) {
        this.username = username;
        this.password = password;
        this.name = name;
    }
    
    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public List<CheckingAccount> getCheckingAccounts() { return checkingAccounts; }
    public void setCheckingAccounts(List<CheckingAccount> checkingAccounts) { 
        this.checkingAccounts = checkingAccounts; 
    }
    
    public List<SavingsAccount> getSavingsAccounts() { return savingsAccounts; }
    public void setSavingsAccounts(List<SavingsAccount> savingsAccounts) { 
        this.savingsAccounts = savingsAccounts; 
    }
}
```

#### 5.1.3 CheckingAccount Entity

```java
// entity/CheckingAccount.java
package com.banking.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

@Entity
@Table(name = "CheckingAccount")
public class CheckingAccount {
    
    @Id
    @Column(name = "CheckingAccountNumber", length = 50)
    private String accountNumber;
    
    @Column(name = "CustomerName", length = 50)
    private String customerName;
    
    @Column(name = "Balance", precision = 19, scale = 4)
    @NotNull
    @PositiveOrZero(message = "Balance cannot be negative")
    private BigDecimal balance = BigDecimal.ZERO;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CustomerID", referencedColumnName = "Username")
    private User customer;
    
    // Constructors
    public CheckingAccount() {}
    
    public CheckingAccount(String accountNumber, User customer, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.customer = customer;
        this.customerName = customer.getName();
        this.balance = balance;
    }
    
    // Business Methods
    public void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        this.balance = this.balance.add(amount);
    }
    
    public void withdraw(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (amount.compareTo(this.balance) > 0) {
            throw new InsufficientFundsException("Insufficient funds in checking account");
        }
        this.balance = this.balance.subtract(amount);
    }
    
    // Getters and Setters
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    
    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }
}
```

#### 5.1.4 Transaction Entity

```java
// entity/Transaction.java
package com.banking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Transactions")
public class Transaction {
    
    @Id
    @Column(name = "TransactionNumber", length = 50)
    private String transactionNumber;
    
    @Column(name = "TransactionAmount", precision = 19, scale = 4)
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "TransactionType", length = 50)
    private TransactionType type;
    
    @Column(name = "TransactionTime", length = 50)
    private String transactionTime;
    
    @Column(name = "TransactionDate", length = 50)
    private String transactionDate;
    
    @Column(name = "FromAccount", length = 50)
    private String fromAccount;
    
    @Column(name = "ToAccount", length = 50)
    private String toAccount;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CustomerID", referencedColumnName = "Username")
    private User customer;
    
    @Transient
    private LocalDateTime timestamp;
    
    public enum TransactionType {
        DEPOSIT, WITHDRAW, TRANSFER
    }
    
    // Constructors, Getters, Setters
    public Transaction() {
        this.timestamp = LocalDateTime.now();
    }
    
    @PrePersist
    public void prePersist() {
        if (this.transactionNumber == null) {
            this.transactionNumber = generateTransactionNumber();
        }
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
        this.transactionDate = timestamp.toLocalDate().toString();
        this.transactionTime = timestamp.toLocalTime().toString();
    }
    
    private String generateTransactionNumber() {
        return "TXN" + System.currentTimeMillis();
    }
    
    // Getters and Setters omitted for brevity
}
```

### 5.2 Repository Layer

```java
// repository/UserRepository.java
package com.banking.repository;

import com.banking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    
    Optional<User> findByUsername(String username);
    
    boolean existsByUsername(String username);
}

// repository/CheckingAccountRepository.java
package com.banking.repository;

import com.banking.entity.CheckingAccount;
import com.banking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CheckingAccountRepository extends JpaRepository<CheckingAccount, String> {
    
    List<CheckingAccount> findByCustomer(User customer);
    
    Optional<CheckingAccount> findByAccountNumber(String accountNumber);
    
    Optional<CheckingAccount> findByCustomer_Username(String username);
}

// repository/TransactionRepository.java
package com.banking.repository;

import com.banking.entity.Transaction;
import com.banking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    
    List<Transaction> findByCustomerOrderByTransactionDateDescTransactionTimeDesc(User customer);
    
    @Query("SELECT t FROM Transaction t WHERE t.customer = :customer " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.transactionDate DESC, t.transactionTime DESC")
    List<Transaction> findByCustomerAndDateRange(
        @Param("customer") User customer,
        @Param("startDate") String startDate,
        @Param("endDate") String endDate
    );
}
```

---

## 6. Phase 3: Service Layer Migration

### 6.1 Service Classes

```java
// service/UserService.java
package com.banking.service;

import com.banking.entity.User;
import com.banking.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public User registerUser(String username, String password, String name) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        User user = new User(username, passwordEncoder.encode(password), name);
        return userRepository.save(user);
    }
    
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
    
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = findByUsername(username);
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("Invalid current password");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}

// service/AccountService.java
package com.banking.service;

import com.banking.entity.*;
import com.banking.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class AccountService {
    
    private final CheckingAccountRepository checkingAccountRepository;
    private final SavingsAccountRepository savingsAccountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    
    public AccountService(
            CheckingAccountRepository checkingAccountRepository,
            SavingsAccountRepository savingsAccountRepository,
            TransactionRepository transactionRepository,
            UserRepository userRepository) {
        this.checkingAccountRepository = checkingAccountRepository;
        this.savingsAccountRepository = savingsAccountRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }
    
    public CheckingAccount openCheckingAccount(String username, BigDecimal initialDeposit) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        String accountNumber = generateAccountNumber("CHK");
        CheckingAccount account = new CheckingAccount(accountNumber, user, initialDeposit);
        
        CheckingAccount savedAccount = checkingAccountRepository.save(account);
        
        // Record initial deposit transaction
        recordTransaction(user, initialDeposit, Transaction.TransactionType.DEPOSIT, 
                         null, accountNumber);
        
        return savedAccount;
    }
    
    public void deposit(String accountNumber, BigDecimal amount, String accountType) {
        if ("Checking".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            account.deposit(amount);
            checkingAccountRepository.save(account);
            recordTransaction(account.getCustomer(), amount, Transaction.TransactionType.DEPOSIT,
                            null, accountNumber);
        } else {
            SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            account.deposit(amount);
            savingsAccountRepository.save(account);
            recordTransaction(account.getCustomer(), amount, Transaction.TransactionType.DEPOSIT,
                            null, accountNumber);
        }
    }
    
    public void withdraw(String accountNumber, BigDecimal amount, String accountType) {
        if ("Checking".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            account.withdraw(amount);
            checkingAccountRepository.save(account);
            recordTransaction(account.getCustomer(), amount, Transaction.TransactionType.WITHDRAW,
                            accountNumber, null);
        } else {
            SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            account.withdraw(amount);
            savingsAccountRepository.save(account);
            recordTransaction(account.getCustomer(), amount, Transaction.TransactionType.WITHDRAW,
                            accountNumber, null);
        }
    }
    
    public void transfer(String fromAccount, String toAccount, BigDecimal amount,
                        String fromType, String toType) {
        withdraw(fromAccount, amount, fromType);
        deposit(toAccount, amount, toType);
        
        // The individual transactions are already recorded
        // Optionally record a transfer-specific transaction
    }
    
    private void recordTransaction(User customer, BigDecimal amount, 
                                   Transaction.TransactionType type,
                                   String fromAccount, String toAccount) {
        Transaction transaction = new Transaction();
        transaction.setCustomer(customer);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transactionRepository.save(transaction);
    }
    
    private String generateAccountNumber(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
```

---

## 7. Phase 4: Controller Layer Migration

### 7.1 Security Configuration

```java
// config/SecurityConfig.java
package com.banking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/signup", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
            )
            .sessionManagement(session -> session
                .maximumSessions(1)
                .expiredUrl("/login?expired=true")
            );
        
        return http.build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
```

### 7.2 Controllers

```java
// controller/AuthController.java
package com.banking.controller;

import com.banking.dto.SignupRequest;
import com.banking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    
    private final UserService userService;
    
    public AuthController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                           @RequestParam(required = false) String logout,
                           Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully");
        }
        return "auth/login";
    }
    
    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("signupRequest", new SignupRequest());
        return "auth/signup";
    }
    
    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute SignupRequest request,
                        BindingResult result,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "auth/signup";
        }
        
        try {
            userService.registerUser(request.getUsername(), 
                                    request.getPassword(), 
                                    request.getName());
            redirectAttributes.addFlashAttribute("message", 
                "Registration successful! Please login.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            result.rejectValue("username", "error.username", e.getMessage());
            return "auth/signup";
        }
    }
}

// controller/AccountController.java
package com.banking.controller;

import com.banking.entity.*;
import com.banking.service.AccountService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
@RequestMapping("/account")
public class AccountController {
    
    private final AccountService accountService;
    
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    @GetMapping("/overview")
    public String overview(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        model.addAttribute("checkingAccounts", 
            accountService.getCheckingAccounts(username));
        model.addAttribute("savingsAccounts", 
            accountService.getSavingsAccounts(username));
        return "account/overview";
    }
    
    @GetMapping("/deposit")
    public String depositForm(Model model) {
        return "transaction/deposit";
    }
    
    @PostMapping("/deposit")
    public String deposit(@RequestParam String accountNumber,
                         @RequestParam BigDecimal amount,
                         @RequestParam String accountType,
                         RedirectAttributes redirectAttributes) {
        try {
            accountService.deposit(accountNumber, amount, accountType);
            redirectAttributes.addFlashAttribute("success", 
                "Deposit of $" + amount + " successful");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account/overview";
    }
    
    @GetMapping("/withdraw")
    public String withdrawForm(Model model) {
        return "transaction/withdraw";
    }
    
    @PostMapping("/withdraw")
    public String withdraw(@RequestParam String accountNumber,
                          @RequestParam BigDecimal amount,
                          @RequestParam String accountType,
                          RedirectAttributes redirectAttributes) {
        try {
            accountService.withdraw(accountNumber, amount, accountType);
            redirectAttributes.addFlashAttribute("success", 
                "Withdrawal of $" + amount + " successful");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account/overview";
    }
    
    @GetMapping("/transfer")
    public String transferForm(Model model) {
        return "transaction/transfer";
    }
    
    @PostMapping("/transfer")
    public String transfer(@RequestParam String fromAccount,
                          @RequestParam String toAccount,
                          @RequestParam BigDecimal amount,
                          @RequestParam String fromType,
                          @RequestParam String toType,
                          RedirectAttributes redirectAttributes) {
        try {
            accountService.transfer(fromAccount, toAccount, amount, fromType, toType);
            redirectAttributes.addFlashAttribute("success", 
                "Transfer of $" + amount + " successful");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account/overview";
    }
}
```

---

## 8. Phase 5: UI Migration

### 8.1 Thymeleaf Layout Template

```html
<!-- templates/layout/main.html -->
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:layout="http://www.ultraq.net.nz/thymeleaf/layout"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title layout:title-pattern="$CONTENT_TITLE - Online Banking">Online Banking</title>
    <link rel="stylesheet" th:href="@{/css/bootstrap.min.css}">
    <link rel="stylesheet" th:href="@{/css/style.css}">
</head>
<body>
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary" sec:authorize="isAuthenticated()">
        <div class="container">
            <a class="navbar-brand" th:href="@{/dashboard}">Bank of Java</a>
            <div class="navbar-nav ms-auto">
                <a class="nav-link" th:href="@{/account/overview}">Account Overview</a>
                <a class="nav-link" th:href="@{/account/deposit}">Deposit</a>
                <a class="nav-link" th:href="@{/account/withdraw}">Withdraw</a>
                <a class="nav-link" th:href="@{/account/transfer}">Transfer</a>
                <a class="nav-link" th:href="@{/transaction/history}">Transactions</a>
                <form th:action="@{/logout}" method="post" class="d-inline">
                    <button type="submit" class="btn btn-outline-light">Logout</button>
                </form>
            </div>
        </div>
    </nav>
    
    <main class="container mt-4">
        <div th:if="${success}" class="alert alert-success" th:text="${success}"></div>
        <div th:if="${error}" class="alert alert-danger" th:text="${error}"></div>
        <div layout:fragment="content"></div>
    </main>
    
    <script th:src="@{/js/bootstrap.bundle.min.js}"></script>
</body>
</html>
```

### 8.2 Login Page

```html
<!-- templates/auth/login.html -->
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Online Banking</title>
    <link rel="stylesheet" th:href="@{/css/bootstrap.min.css}">
</head>
<body class="bg-light">
    <div class="container">
        <div class="row justify-content-center mt-5">
            <div class="col-md-4">
                <div class="card shadow">
                    <div class="card-header bg-primary text-white text-center">
                        <h3>Bank of Java</h3>
                    </div>
                    <div class="card-body">
                        <div th:if="${error}" class="alert alert-danger" th:text="${error}"></div>
                        <div th:if="${message}" class="alert alert-success" th:text="${message}"></div>
                        
                        <form th:action="@{/login}" method="post">
                            <div class="mb-3">
                                <label for="username" class="form-label">Username</label>
                                <input type="text" class="form-control" id="username" 
                                       name="username" required autofocus>
                            </div>
                            <div class="mb-3">
                                <label for="password" class="form-label">Password</label>
                                <input type="password" class="form-control" id="password" 
                                       name="password" required>
                            </div>
                            <button type="submit" class="btn btn-primary w-100">Login</button>
                        </form>
                        
                        <div class="text-center mt-3">
                            <a th:href="@{/signup}">Create an account</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
```

---

## 9. Migration Checklist

### 9.1 Pre-Migration Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PRE-MIGRATION CHECKLIST                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

Environment Setup:
[ ] JDK 21 installed and configured
[ ] Maven 3.9+ installed
[ ] IDE configured for Spring Boot development
[ ] Database access verified
[ ] Git repository initialized

Knowledge Transfer:
[ ] Team trained on Spring Boot basics
[ ] Spring Security concepts understood
[ ] JPA/Hibernate patterns reviewed
[ ] Thymeleaf templating learned

Documentation:
[ ] Current system documented
[ ] Data model documented
[ ] Business rules documented
[ ] Integration points identified
```

### 9.2 Migration Execution Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MIGRATION EXECUTION CHECKLIST                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

Phase 1 - Foundation:
[ ] Spring Boot project created
[ ] Dependencies configured
[ ] Application properties set up
[ ] Database connection verified
[ ] Application starts successfully

Phase 2 - Data Layer:
[ ] JPA entities created
[ ] Repositories implemented
[ ] Entity relationships mapped
[ ] Data access tests passing

Phase 3 - Service Layer:
[ ] Service classes created
[ ] Business logic migrated
[ ] Transaction management configured
[ ] Service tests passing

Phase 4 - Controller Layer:
[ ] Controllers implemented
[ ] Security configured
[ ] Request mapping verified
[ ] Controller tests passing

Phase 5 - UI Migration:
[ ] Thymeleaf templates created
[ ] Static resources migrated
[ ] Forms working correctly
[ ] UI tests passing

Phase 6 - Cutover:
[ ] Integration tests passing
[ ] Performance tests passing
[ ] Security scan passed
[ ] Production deployment successful
```

---

## 10. Rollback Plan

### 10.1 Rollback Triggers

| Trigger | Severity | Action |
|---------|----------|--------|
| Data corruption | CRITICAL | Immediate rollback |
| Security breach | CRITICAL | Immediate rollback |
| >50% error rate | HIGH | Rollback within 1 hour |
| Performance degradation >30% | MEDIUM | Evaluate, rollback if needed |
| Minor UI issues | LOW | Hotfix, no rollback |

### 10.2 Rollback Procedure

```bash
# 1. Stop Spring Boot application
sudo systemctl stop online-banking

# 2. Restore legacy application
sudo systemctl start tomcat

# 3. Verify legacy application
curl -I http://localhost:8080/CSCI6810/

# 4. Update load balancer to route to legacy
# (Configuration depends on infrastructure)

# 5. Notify stakeholders
# Send rollback notification

# 6. Investigate root cause
# Review logs, metrics, and error reports
```

---

## 11. Timeline Summary

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SPRING BOOT MIGRATION TIMELINE                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Week 11         Week 12         Week 13         Week 14         Week 15
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ Foundation    │ Foundation    │ Data Layer    │ Service       │ Controller  │
    │ Setup         │ Complete      │ Migration     │ Layer         │ Layer       │
    │               │               │               │ Migration     │ Migration   │
    │ ▪ Project     │ ▪ Config      │ ▪ Entities    │ ▪ Services    │ ▪ Security  │
    │   structure   │ ▪ Properties  │ ▪ Repos       │ ▪ Business    │ ▪ Controllers│
    │ ▪ Maven       │ ▪ Testing     │ ▪ Tests       │   logic       │ ▪ Tests     │
    └───────────────────────────────────────────────────────────────────────────────┘

    Week 16         Week 17         Week 18
    ┌─────────────────────────────────────────────┐
    │ UI Migration  │ Testing &     │ Cutover &   │
    │               │ Stabilization │ Release     │
    │               │               │             │
    │ ▪ Thymeleaf   │ ▪ Integration │ ▪ Blue-green│
    │ ▪ Templates   │ ▪ Performance │ ▪ Monitoring│
    │ ▪ Static      │ ▪ Security    │ ▪ R4.0.0    │
    └─────────────────────────────────────────────┘
```

---

## 12. Appendix

### 12.1 Related Documents

| Document | Purpose |
|----------|---------|
| JAVA_UPGRADE_PATH.md | Java version upgrade details |
| TARGET_STATE_ARCHITECTURE.md | Target architecture |
| BUILD_TOOL_UPGRADE.md | Maven configuration |
| CI_CD_PIPELINE.md | CI/CD setup |

### 12.2 References

- [Spring Boot Reference Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Thymeleaf Documentation](https://www.thymeleaf.org/documentation.html)

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** Before Wave 4  
**Status:** Approved

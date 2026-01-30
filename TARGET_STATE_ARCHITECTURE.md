# Target State Architecture
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document defines the target state architecture for the modernized Online Banking System. The architecture is designed to address all security vulnerabilities, compliance requirements, and scalability needs identified in the current state assessment. The target architecture leverages modern Java technologies, cloud-native patterns, and industry best practices to deliver a secure, maintainable, and scalable banking platform.

---

## 1. Architecture Vision

### 1.1 Architecture Principles

| Principle | Description | Implementation |
|-----------|-------------|----------------|
| **Security First** | Security is built into every layer | Spring Security, encryption, secure coding |
| **Scalability** | Horizontal scaling capability | Stateless services, connection pooling |
| **Maintainability** | Clean, testable code | Layered architecture, dependency injection |
| **Observability** | Full visibility into system behavior | Logging, metrics, tracing |
| **Compliance** | Meet regulatory requirements | Audit logging, data protection |
| **Resilience** | Graceful degradation | Circuit breakers, retry patterns |

### 1.2 Architecture Goals

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           ARCHITECTURE GOALS                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                                                                      │
│   ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  ┌───────────────┐  │
│   │    Security     │  │   Performance   │  │   Scalability   │  │  Compliance   │  │
│   │                 │  │                 │  │                 │  │               │  │
│   │ • Zero critical │  │ • < 500ms P95   │  │ • 10x current   │  │ • PCI-DSS 4.0 │  │
│   │   vulnerabilities│  │   response time │  │   load capacity │  │ • GDPR        │  │
│   │ • OWASP Top 10  │  │ • 99.9% uptime  │  │ • Horizontal    │  │ • SOC 2       │  │
│   │   compliant     │  │ • < 2s page load│  │   scaling       │  │ • Audit ready │  │
│   │                 │  │                 │  │                 │  │               │  │
│   └─────────────────┘  └─────────────────┘  └─────────────────┘  └───────────────┘  │
│                                                                                      │
│   ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  ┌───────────────┐  │
│   │ Maintainability │  │  Testability    │  │  Observability  │  │   Agility     │  │
│   │                 │  │                 │  │                 │  │               │  │
│   │ • Clean code    │  │ • 80% coverage  │  │ • Centralized   │  │ • CI/CD       │  │
│   │ • SOLID         │  │ • Automated     │  │   logging       │  │ • Feature     │  │
│   │   principles    │  │   testing       │  │ • APM           │  │   flags       │  │
│   │ • Documentation │  │ • Integration   │  │ • Alerting      │  │ • Blue/green  │  │
│   │                 │  │   tests         │  │                 │  │   deploys     │  │
│   └─────────────────┘  └─────────────────┘  └─────────────────┘  └───────────────┘  │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. Target System Context Diagram

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                        TARGET SYSTEM CONTEXT DIAGRAM                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

                                    ┌─────────────┐
                                    │   Banking   │
                                    │  Customer   │
                                    └──────┬──────┘
                                           │
                                           │ HTTPS (TLS 1.3)
                                           │ Modern Browser / Mobile
                                           ▼
                              ┌────────────────────────┐
                              │         CDN            │
                              │   (Static Assets)      │
                              └───────────┬────────────┘
                                          │
                                          ▼
                              ┌────────────────────────┐
                              │    Load Balancer       │
                              │   (SSL Termination)    │
                              └───────────┬────────────┘
                                          │
                    ┌─────────────────────┼─────────────────────┐
                    │                     │                     │
                    ▼                     ▼                     ▼
           ┌──────────────┐      ┌──────────────┐      ┌──────────────┐
           │   App Node   │      │   App Node   │      │   App Node   │
           │      1       │      │      2       │      │      N       │
           │              │      │              │      │              │
           │ Spring Boot  │      │ Spring Boot  │      │ Spring Boot  │
           │   3.2.x      │      │   3.2.x      │      │   3.2.x      │
           └──────┬───────┘      └──────┬───────┘      └──────┬───────┘
                  │                     │                     │
                  └─────────────────────┼─────────────────────┘
                                        │
                    ┌───────────────────┼───────────────────┐
                    │                   │                   │
                    ▼                   ▼                   ▼
           ┌──────────────┐    ┌──────────────┐    ┌──────────────┐
           │    Redis     │    │  SQL Server  │    │   Secrets    │
           │   (Cache/    │    │   (Primary)  │    │   Manager    │
           │   Session)   │    │              │    │              │
           └──────────────┘    └──────┬───────┘    └──────────────┘
                                      │
                                      ▼
                              ┌──────────────┐
                              │  SQL Server  │
                              │  (Replica)   │
                              └──────────────┘


    ┌─────────────────────────────────────────────────────────────────────────────┐
    │ EXTERNAL INTEGRATIONS                                                        │
    ├─────────────────────────────────────────────────────────────────────────────┤
    │                                                                             │
    │  ┌───────────┐  ┌───────────┐  ┌───────────┐  ┌───────────┐  ┌───────────┐ │
    │  │   Email   │  │    SMS    │  │  Identity │  │    APM    │  │    Log    │ │
    │  │  Service  │  │  Gateway  │  │  Provider │  │  Service  │  │Aggregator │ │
    │  │           │  │           │  │           │  │           │  │           │ │
    │  │ SendGrid  │  │  Twilio   │  │   Okta    │  │ Datadog   │  │   ELK     │ │
    │  └───────────┘  └───────────┘  └───────────┘  └───────────┘  └───────────┘ │
    │                                                                             │
    └─────────────────────────────────────────────────────────────────────────────┘
```

---

## 3. Target Container Diagram

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          TARGET CONTAINER DIAGRAM                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              PRESENTATION TIER                                       │
│                                                                                      │
│  ┌─────────────────────────────────────────────────────────────────────────────┐    │
│  │                         Web Application (SPA)                               │    │
│  │                                                                             │    │
│  │   Technology: React 18 / Next.js 15 (or Thymeleaf for SSR)                  │    │
│  │   Features:                                                                 │    │
│  │   • Responsive design (mobile-first)                                        │    │
│  │   • Accessibility (WCAG 2.1 AA)                                             │    │
│  │   • Progressive Web App capabilities                                        │    │
│  │   • Client-side validation                                                  │    │
│  │                                                                             │    │
│  └─────────────────────────────────────────────────────────────────────────────┘    │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        │ HTTPS / REST API
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              APPLICATION TIER                                        │
│                                                                                      │
│  ┌─────────────────────────────────────────────────────────────────────────────┐    │
│  │                    Spring Boot Application (3.2.x)                          │    │
│  │                                                                             │    │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │    │
│  │  │    API      │  │  Security   │  │  Business   │  │    Data     │        │    │
│  │  │   Layer     │  │   Layer     │  │   Layer     │  │   Layer     │        │    │
│  │  │             │  │             │  │             │  │             │        │    │
│  │  │ REST        │  │ Spring      │  │ Services    │  │ Spring Data │        │    │
│  │  │ Controllers │  │ Security    │  │ Domain      │  │ JPA         │        │    │
│  │  │ DTOs        │  │ JWT/OAuth   │  │ Logic       │  │ Repositories│        │    │
│  │  │ Validation  │  │ CSRF        │  │ Validation  │  │ Entities    │        │    │
│  │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │    │
│  │                                                                             │    │
│  │  Cross-Cutting Concerns:                                                    │    │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │    │
│  │  │  Logging    │  │  Metrics    │  │  Caching    │  │  Exception  │        │    │
│  │  │  (SLF4J)    │  │ (Micrometer)│  │  (Redis)    │  │  Handling   │        │    │
│  │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │    │
│  │                                                                             │    │
│  └─────────────────────────────────────────────────────────────────────────────┘    │
│                                                                                      │
│  Runtime: Java 21 LTS | Container: Embedded Tomcat 10.1.x | Build: Maven 3.9.x      │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        │ JDBC (Encrypted)
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                DATA TIER                                             │
│                                                                                      │
│  ┌─────────────────────────────────────────────────────────────────────────────┐    │
│  │                      Microsoft SQL Server 2022                              │    │
│  │                                                                             │    │
│  │  Features:                                                                  │    │
│  │  • Always Encrypted for sensitive columns                                   │    │
│  │  • Transparent Data Encryption (TDE)                                        │    │
│  │  • Row-Level Security for multi-tenancy                                     │    │
│  │  • Temporal tables for audit history                                        │    │
│  │  • Read replicas for reporting                                              │    │
│  │                                                                             │    │
│  └─────────────────────────────────────────────────────────────────────────────┘    │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 4. Target Component Diagram

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          TARGET COMPONENT DIAGRAM                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────────────────────┐
│                         SPRING BOOT APPLICATION                                      │
│                                                                                      │
│  ┌─────────────────────────────────────────────────────────────────────────────────┐ │
│  │                            API LAYER                                            │ │
│  │                                                                                 │ │
│  │  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐    │ │
│  │  │ AuthController│  │AccountController│ │TransController│  │ AdminController│   │ │
│  │  │               │  │               │  │               │  │               │    │ │
│  │  │ POST /login   │  │ GET /accounts │  │ POST /deposit │  │ GET /users    │    │ │
│  │  │ POST /logout  │  │ GET /accounts │  │ POST /withdraw│  │ GET /audit    │    │ │
│  │  │ POST /refresh │  │     /{id}     │  │ POST /transfer│  │ GET /reports  │    │ │
│  │  │ POST /register│  │ POST /accounts│  │ GET /history  │  │               │    │ │
│  │  └───────┬───────┘  └───────┬───────┘  └───────┬───────┘  └───────┬───────┘    │ │
│  │          │                  │                  │                  │             │ │
│  └──────────┼──────────────────┼──────────────────┼──────────────────┼─────────────┘ │
│             │                  │                  │                  │               │
│             ▼                  ▼                  ▼                  ▼               │
│  ┌─────────────────────────────────────────────────────────────────────────────────┐ │
│  │                          SECURITY LAYER                                         │ │
│  │                                                                                 │ │
│  │  ┌───────────────────────────────────────────────────────────────────────────┐  │ │
│  │  │                      Spring Security Configuration                        │  │ │
│  │  │                                                                           │  │ │
│  │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐      │  │ │
│  │  │  │    JWT      │  │   CSRF      │  │   CORS      │  │   Rate      │      │  │ │
│  │  │  │   Filter    │  │  Filter     │  │  Filter     │  │  Limiter    │      │  │ │
│  │  │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘      │  │ │
│  │  │                                                                           │  │ │
│  │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                       │  │ │
│  │  │  │  Password   │  │   Session   │  │   Audit     │                       │  │ │
│  │  │  │  Encoder    │  │  Manager    │  │  Logger     │                       │  │ │
│  │  │  │  (BCrypt)   │  │  (Redis)    │  │             │                       │  │ │
│  │  │  └─────────────┘  └─────────────┘  └─────────────┘                       │  │ │
│  │  │                                                                           │  │ │
│  │  └───────────────────────────────────────────────────────────────────────────┘  │ │
│  │                                                                                 │ │
│  └─────────────────────────────────────────────────────────────────────────────────┘ │
│                                                                                      │
│  ┌─────────────────────────────────────────────────────────────────────────────────┐ │
│  │                          SERVICE LAYER                                          │ │
│  │                                                                                 │ │
│  │  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐    │ │
│  │  │ AuthService   │  │AccountService │  │TransService   │  │ AuditService  │    │ │
│  │  │               │  │               │  │               │  │               │    │ │
│  │  │ • authenticate│  │ • getAccounts │  │ • deposit     │  │ • logEvent    │    │ │
│  │  │ • register    │  │ • getBalance  │  │ • withdraw    │  │ • getAuditLog │    │ │
│  │  │ • changePass  │  │ • openAccount │  │ • transfer    │  │ • search      │    │ │
│  │  │ • validateJWT │  │ • closeAccount│  │ • getHistory  │  │               │    │ │
│  │  └───────┬───────┘  └───────┬───────┘  └───────┬───────┘  └───────┬───────┘    │ │
│  │          │                  │                  │                  │             │ │
│  └──────────┼──────────────────┼──────────────────┼──────────────────┼─────────────┘ │
│             │                  │                  │                  │               │
│             ▼                  ▼                  ▼                  ▼               │
│  ┌─────────────────────────────────────────────────────────────────────────────────┐ │
│  │                        REPOSITORY LAYER                                         │ │
│  │                                                                                 │ │
│  │  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐    │ │
│  │  │UserRepository │  │AccountRepo    │  │TransactionRepo│  │ AuditRepo     │    │ │
│  │  │               │  │               │  │               │  │               │    │ │
│  │  │ Spring Data   │  │ Spring Data   │  │ Spring Data   │  │ Spring Data   │    │ │
│  │  │ JPA           │  │ JPA           │  │ JPA           │  │ JPA           │    │ │
│  │  └───────────────┘  └───────────────┘  └───────────────┘  └───────────────┘    │ │
│  │                                                                                 │ │
│  └─────────────────────────────────────────────────────────────────────────────────┘ │
│                                                                                      │
│  ┌─────────────────────────────────────────────────────────────────────────────────┐ │
│  │                          ENTITY LAYER                                           │ │
│  │                                                                                 │ │
│  │  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐    │ │
│  │  │    User       │  │   Account     │  │  Transaction  │  │  AuditEvent   │    │ │
│  │  │               │  │               │  │               │  │               │    │ │
│  │  │ • id          │  │ • id          │  │ • id          │  │ • id          │    │ │
│  │  │ • username    │  │ • accountNo   │  │ • transNo     │  │ • eventType   │    │ │
│  │  │ • passwordHash│  │ • type        │  │ • type        │  │ • userId      │    │ │
│  │  │ • email       │  │ • balance     │  │ • amount      │  │ • timestamp   │    │ │
│  │  │ • roles       │  │ • status      │  │ • timestamp   │  │ • details     │    │ │
│  │  │ • mfaEnabled  │  │ • userId      │  │ • accountId   │  │ • ipAddress   │    │ │
│  │  └───────────────┘  └───────────────┘  └───────────────┘  └───────────────┘    │ │
│  │                                                                                 │ │
│  └─────────────────────────────────────────────────────────────────────────────────┘ │
│                                                                                      │
└──────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 5. Target Data Flow Diagrams

### 5.1 Secure Login Flow

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          SECURE LOGIN DATA FLOW                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌──────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  Client  │     │AuthController│     │ AuthService  │     │UserRepository│
│ Browser  │     │              │     │              │     │              │
└────┬─────┘     └──────┬───────┘     └──────┬───────┘     └──────┬───────┘
     │                  │                    │                    │
     │  1. POST /api/   │                    │                    │
     │  auth/login      │                    │                    │
     │  {username,      │                    │                    │
     │   password}      │                    │                    │
     │  (HTTPS + CSRF)  │                    │                    │
     │─────────────────▶│                    │                    │
     │                  │                    │                    │
     │                  │  2. @Valid        │                    │
     │                  │  LoginRequest      │                    │
     │                  │  (Input validated) │                    │
     │                  │───────────────────▶│                    │
     │                  │                    │                    │
     │                  │                    │  3. findByUsername │
     │                  │                    │  (Parameterized)   │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  4. Optional<User> │
     │                  │                    │◀───────────────────│
     │                  │                    │                    │
     │                  │                    │  5. BCrypt.matches │
     │                  │                    │  (password, hash)  │
     │                  │                    │                    │
     │                  │                    │  6. Check account  │
     │                  │                    │  lockout status    │
     │                  │                    │                    │
     │                  │                    │  7. Generate JWT   │
     │                  │                    │  (access + refresh)│
     │                  │                    │                    │
     │                  │                    │  8. Create session │
     │                  │                    │  in Redis          │
     │                  │                    │                    │
     │                  │                    │  9. Log audit event│
     │                  │                    │                    │
     │                  │  10. AuthResponse  │                    │
     │                  │  {accessToken,     │                    │
     │                  │   refreshToken,    │                    │
     │                  │   expiresIn}       │                    │
     │                  │◀───────────────────│                    │
     │                  │                    │                    │
     │  11. 200 OK      │                    │                    │
     │  Set-Cookie:     │                    │                    │
     │  refreshToken    │                    │                    │
     │  (HttpOnly,      │                    │                    │
     │   Secure,        │                    │                    │
     │   SameSite)      │                    │                    │
     │◀─────────────────│                    │                    │
     │                  │                    │                    │

    ┌─────────────────────────────────────────────────────────────────────────────┐
    │ SECURITY CONTROLS:                                                          │
    │                                                                             │
    │ [✓] HTTPS/TLS 1.3 encryption                                                │
    │ [✓] CSRF token validation                                                   │
    │ [✓] Input validation (@Valid)                                               │
    │ [✓] Parameterized queries (JPA)                                             │
    │ [✓] BCrypt password hashing                                                 │
    │ [✓] Account lockout after failed attempts                                   │
    │ [✓] JWT with short expiry                                                   │
    │ [✓] HttpOnly, Secure cookies                                                │
    │ [✓] Audit logging                                                           │
    │ [✓] Rate limiting                                                           │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 5.2 Secure Transaction Flow

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                       SECURE TRANSACTION DATA FLOW                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌──────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  Client  │     │TransController│    │ TransService │     │  Database    │
│ Browser  │     │              │     │              │     │  (SQL Svr)   │
└────┬─────┘     └──────┬───────┘     └──────┬───────┘     └──────┬───────┘
     │                  │                    │                    │
     │  1. POST /api/   │                    │                    │
     │  transactions/   │                    │                    │
     │  transfer        │                    │                    │
     │  Authorization:  │                    │                    │
     │  Bearer {JWT}    │                    │                    │
     │  {fromAcct,      │                    │                    │
     │   toAcct, amount}│                    │                    │
     │─────────────────▶│                    │                    │
     │                  │                    │                    │
     │                  │  2. JWT validated  │                    │
     │                  │  by Security Filter│                    │
     │                  │                    │                    │
     │                  │  3. @Valid         │                    │
     │                  │  TransferRequest   │                    │
     │                  │  @PreAuthorize     │                    │
     │                  │  ("hasRole('USER')")│                   │
     │                  │───────────────────▶│                    │
     │                  │                    │                    │
     │                  │                    │  4. Verify account │
     │                  │                    │  ownership         │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  5. @Transactional │
     │                  │                    │  BEGIN TRANSACTION │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  6. Lock source    │
     │                  │                    │  account (SELECT   │
     │                  │                    │  FOR UPDATE)       │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  7. Validate       │
     │                  │                    │  sufficient balance│
     │                  │                    │                    │
     │                  │                    │  8. Debit source   │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  9. Credit dest    │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  10. Record trans  │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  11. COMMIT        │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  12. Audit log     │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │  13. TransferResp  │                    │
     │                  │  {transactionId,   │                    │
     │                  │   newBalance}      │                    │
     │                  │◀───────────────────│                    │
     │                  │                    │                    │
     │  14. 200 OK      │                    │                    │
     │  {confirmation}  │                    │                    │
     │◀─────────────────│                    │                    │
     │                  │                    │                    │

    ┌─────────────────────────────────────────────────────────────────────────────┐
    │ SECURITY CONTROLS:                                                          │
    │                                                                             │
    │ [✓] JWT authentication                                                      │
    │ [✓] Role-based authorization (@PreAuthorize)                                │
    │ [✓] Account ownership verification                                          │
    │ [✓] Input validation (@Valid, @Positive)                                    │
    │ [✓] Database transaction (ACID)                                             │
    │ [✓] Pessimistic locking (SELECT FOR UPDATE)                                 │
    │ [✓] Parameterized queries                                                   │
    │ [✓] Comprehensive audit logging                                             │
    │ [✓] Idempotency key support                                                 │
    └─────────────────────────────────────────────────────────────────────────────┘
```

---

## 6. Target Database Schema

### 6.1 Entity Relationship Diagram

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      TARGET ENTITY RELATIONSHIP DIAGRAM                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────┐          ┌─────────────────────────┐
    │         USERS           │          │        ACCOUNTS         │
    ├─────────────────────────┤          ├─────────────────────────┤
    │ PK  id (BIGINT)         │──────┐   │ PK  id (BIGINT)         │
    │     username (VARCHAR)  │      │   │ FK  user_id (BIGINT)    │◀─┐
    │     password_hash       │      └──▶│     account_number      │  │
    │       (VARCHAR 60)      │          │     account_type        │  │
    │     email (VARCHAR)     │          │     balance (DECIMAL)   │  │
    │     first_name          │          │     currency (VARCHAR)  │  │
    │     last_name           │          │     status (VARCHAR)    │  │
    │     phone (VARCHAR)     │          │     created_at          │  │
    │     mfa_enabled (BIT)   │          │     updated_at          │  │
    │     mfa_secret          │          │     version (INT)       │  │
    │     account_locked (BIT)│          └──────────┬──────────────┘  │
    │     failed_attempts     │                     │                 │
    │     lock_time           │                     │ 1               │
    │     created_at          │                     │                 │
    │     updated_at          │                     ▼ *               │
    │     version (INT)       │        ┌─────────────────────────┐    │
    └─────────────────────────┘        │      TRANSACTIONS       │    │
              │                        ├─────────────────────────┤    │
              │ 1                      │ PK  id (BIGINT)         │    │
              │                        │ FK  account_id (BIGINT) │────┘
              ▼ *                      │     transaction_number  │
    ┌─────────────────────────┐        │     transaction_type    │
    │       USER_ROLES        │        │     amount (DECIMAL)    │
    ├─────────────────────────┤        │     balance_after       │
    │ PK  id (BIGINT)         │        │     description         │
    │ FK  user_id (BIGINT)    │        │     reference_id        │
    │     role (VARCHAR)      │        │     status (VARCHAR)    │
    └─────────────────────────┘        │     created_at          │
                                       │     idempotency_key     │
                                       └─────────────────────────┘
                                                   │
                                                   │ 1
                                                   │
                                                   ▼ *
                                       ┌─────────────────────────┐
                                       │      AUDIT_EVENTS       │
                                       ├─────────────────────────┤
                                       │ PK  id (BIGINT)         │
                                       │ FK  user_id (BIGINT)    │
                                       │     event_type          │
                                       │     entity_type         │
                                       │     entity_id           │
                                       │     action              │
                                       │     old_value (JSON)    │
                                       │     new_value (JSON)    │
                                       │     ip_address          │
                                       │     user_agent          │
                                       │     created_at          │
                                       └─────────────────────────┘


    ┌─────────────────────────────────────────────────────────────────────────────┐
    │ KEY IMPROVEMENTS:                                                           │
    │                                                                             │
    │ [✓] Password stored as BCrypt hash (60 chars)                               │
    │ [✓] Optimistic locking with version column                                  │
    │ [✓] Audit timestamps (created_at, updated_at)                               │
    │ [✓] Account lockout support                                                 │
    │ [✓] MFA support                                                             │
    │ [✓] Idempotency keys for transactions                                       │
    │ [✓] Comprehensive audit trail                                               │
    │ [✓] Role-based access control                                               │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 6.2 Table Definitions

| Table | Column | Type | Constraints | Notes |
|-------|--------|------|-------------|-------|
| **users** | id | BIGINT | PK, IDENTITY | Auto-increment |
| | username | VARCHAR(50) | UNIQUE, NOT NULL | Login identifier |
| | password_hash | VARCHAR(60) | NOT NULL | BCrypt hash |
| | email | VARCHAR(100) | UNIQUE, NOT NULL | For notifications |
| | mfa_enabled | BIT | DEFAULT 0 | MFA flag |
| | account_locked | BIT | DEFAULT 0 | Lockout flag |
| | failed_attempts | INT | DEFAULT 0 | Failed login count |
| | version | INT | DEFAULT 0 | Optimistic lock |
| **accounts** | id | BIGINT | PK, IDENTITY | Auto-increment |
| | user_id | BIGINT | FK, NOT NULL | References users |
| | account_number | VARCHAR(20) | UNIQUE, NOT NULL | Display number |
| | account_type | VARCHAR(20) | NOT NULL | CHECKING, SAVINGS |
| | balance | DECIMAL(19,4) | NOT NULL, DEFAULT 0 | Current balance |
| | status | VARCHAR(20) | NOT NULL | ACTIVE, CLOSED, FROZEN |
| | version | INT | DEFAULT 0 | Optimistic lock |
| **transactions** | id | BIGINT | PK, IDENTITY | Auto-increment |
| | account_id | BIGINT | FK, NOT NULL | References accounts |
| | transaction_type | VARCHAR(20) | NOT NULL | DEPOSIT, WITHDRAW, TRANSFER |
| | amount | DECIMAL(19,4) | NOT NULL | Transaction amount |
| | idempotency_key | VARCHAR(36) | UNIQUE | Prevent duplicates |

---

## 7. Target Technology Stack

### 7.1 Technology Stack Diagram

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          TARGET TECHNOLOGY STACK                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              PRESENTATION TIER                                       │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   Option A: Server-Side Rendering          Option B: Single Page Application        │
│                                                                                      │
│   ┌─────────────────────────────┐          ┌─────────────────────────────┐          │
│   │       Thymeleaf 3.1         │    OR    │      Next.js 15 / React 18  │          │
│   │                             │          │                             │          │
│   │  • Spring Boot integrated   │          │  • Modern SPA framework     │          │
│   │  • Server-side templates    │          │  • Client-side rendering    │          │
│   │  • Progressive enhancement  │          │  • API-first architecture   │          │
│   │  • SEO friendly             │          │  • Rich interactivity       │          │
│   └─────────────────────────────┘          └─────────────────────────────┘          │
│                                                                                      │
│   UI Framework: Bootstrap 5 / Tailwind CSS                                          │
│   Accessibility: WCAG 2.1 AA compliant                                              │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              APPLICATION TIER                                        │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                         Spring Boot 3.2.x                                   │   │
│   │                                                                             │   │
│   │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │   │
│   │  │Spring Web   │  │Spring       │  │Spring Data  │  │Spring       │        │   │
│   │  │MVC          │  │Security 6.2 │  │JPA 3.2      │  │Validation   │        │   │
│   │  │             │  │             │  │             │  │             │        │   │
│   │  │REST APIs    │  │JWT Auth     │  │Hibernate 6  │  │Bean Valid   │        │   │
│   │  │Controllers  │  │OAuth 2.0   │  │Repositories │  │Constraints  │        │   │
│   │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │   │
│   │                                                                             │   │
│   │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │   │
│   │  │Spring       │  │Spring       │  │Micrometer   │  │Spring       │        │   │
│   │  │Cache        │  │Session      │  │             │  │Actuator     │        │   │
│   │  │             │  │             │  │             │  │             │        │   │
│   │  │Redis        │  │Redis Store  │  │Metrics      │  │Health/Info  │        │   │
│   │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   Runtime: OpenJDK 21 LTS                                                            │
│   Container: Embedded Tomcat 10.1.x (Jakarta EE 10)                                  │
│   Build: Maven 3.9.x                                                                 │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                DATA TIER                                             │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────┐  ┌─────────────────────────────┐                  │
│   │   Microsoft SQL Server      │  │         Redis 7.x           │                  │
│   │         2022                │  │                             │                  │
│   │                             │  │  • Session storage          │                  │
│   │  • Primary database         │  │  • Caching layer            │                  │
│   │  • Always Encrypted         │  │  • Rate limiting            │                  │
│   │  • TDE enabled              │  │  • Pub/Sub for events       │                  │
│   │  • Read replicas            │  │                             │                  │
│   └─────────────────────────────┘  └─────────────────────────────┘                  │
│                                                                                      │
│   Connection Pool: HikariCP 5.1.x                                                    │
│   JDBC Driver: mssql-jdbc 12.6.x                                                     │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                            INFRASTRUCTURE TIER                                       │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐               │
│   │   Docker    │  │ Kubernetes  │  │   Nginx     │  │   Vault     │               │
│   │             │  │   (K8s)     │  │             │  │             │               │
│   │ Container   │  │ Orchestr.   │  │ Load Bal.   │  │ Secrets     │               │
│   │ Runtime     │  │ (Optional)  │  │ Reverse Prx │  │ Management  │               │
│   └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘               │
│                                                                                      │
│   ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐               │
│   │  Datadog    │  │    ELK      │  │  Prometheus │  │   Grafana   │               │
│   │             │  │   Stack     │  │             │  │             │               │
│   │ APM         │  │ Logging     │  │ Metrics     │  │ Dashboards  │               │
│   │ Tracing     │  │ Search      │  │ Alerting    │  │ Viz         │               │
│   └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘               │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 7.2 Technology Version Matrix

| Layer | Technology | Version | Purpose |
|-------|------------|---------|---------|
| **Runtime** | OpenJDK | 21 LTS | Java runtime |
| **Framework** | Spring Boot | 3.2.x | Application framework |
| **Security** | Spring Security | 6.2.x | Authentication/Authorization |
| **ORM** | Hibernate | 6.4.x | Object-relational mapping |
| **Database** | SQL Server | 2022 | Primary data store |
| **Cache** | Redis | 7.x | Session/Cache store |
| **Connection Pool** | HikariCP | 5.1.x | JDBC connection pooling |
| **JDBC Driver** | mssql-jdbc | 12.6.x | SQL Server connectivity |
| **Logging** | Logback | 1.4.x | Logging framework |
| **Metrics** | Micrometer | 1.12.x | Application metrics |
| **Build** | Maven | 3.9.x | Build tool |
| **Testing** | JUnit 5 | 5.10.x | Unit testing |

---

## 8. Security Architecture

### 8.1 Security Controls Matrix

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          SECURITY ARCHITECTURE                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              AUTHENTICATION                                          │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                                                                             │   │
│   │   [✓] BCrypt password hashing (cost factor 12)                              │   │
│   │   [✓] JWT tokens with RS256 signing                                         │   │
│   │   [✓] Short-lived access tokens (15 min)                                    │   │
│   │   [✓] Refresh token rotation                                                │   │
│   │   [✓] Account lockout after 5 failed attempts                               │   │
│   │   [✓] MFA support (TOTP)                                                    │   │
│   │   [✓] Password complexity requirements                                      │   │
│   │   [✓] Password history (prevent reuse)                                      │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              AUTHORIZATION                                           │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                                                                             │   │
│   │   [✓] Role-based access control (RBAC)                                      │   │
│   │   [✓] Method-level security (@PreAuthorize)                                 │   │
│   │   [✓] Resource ownership verification                                       │   │
│   │   [✓] Principle of least privilege                                          │   │
│   │                                                                             │   │
│   │   Roles:                                                                    │   │
│   │   • ROLE_USER - Standard customer access                                    │   │
│   │   • ROLE_ADMIN - Administrative functions                                   │   │
│   │   • ROLE_AUDITOR - Read-only audit access                                   │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              INPUT VALIDATION                                        │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                                                                             │   │
│   │   [✓] Bean Validation (JSR 380)                                             │   │
│   │   [✓] Custom validators for business rules                                  │   │
│   │   [✓] Whitelist validation for enums                                        │   │
│   │   [✓] Size/length constraints                                               │   │
│   │   [✓] Pattern matching for formats                                          │   │
│   │   [✓] Sanitization of user input                                            │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              DATA PROTECTION                                         │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                                                                             │   │
│   │   [✓] TLS 1.3 for all communications                                        │   │
│   │   [✓] SQL Server Always Encrypted for PII                                   │   │
│   │   [✓] Transparent Data Encryption (TDE)                                     │   │
│   │   [✓] Secrets in HashiCorp Vault                                            │   │
│   │   [✓] No sensitive data in logs                                             │   │
│   │   [✓] Data masking in non-prod environments                                 │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              WEB SECURITY                                            │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                                                                             │   │
│   │   [✓] CSRF protection (SameSite cookies + tokens)                           │   │
│   │   [✓] XSS prevention (Content-Security-Policy)                              │   │
│   │   [✓] Clickjacking protection (X-Frame-Options)                             │   │
│   │   [✓] HSTS enabled                                                          │   │
│   │   [✓] Secure cookie flags (HttpOnly, Secure, SameSite)                      │   │
│   │   [✓] Rate limiting (100 req/min per IP)                                    │   │
│   │   [✓] CORS configuration                                                    │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 9. Migration Path

### 9.1 Current to Target Mapping

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          MIGRATION PATH DIAGRAM                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT STATE                                      TARGET STATE
    ─────────────                                      ────────────

    ┌─────────────────┐                               ┌─────────────────┐
    │  javax.servlet  │  ─────────────────────────▶   │ jakarta.servlet │
    │  Servlet 4.0    │         Namespace             │  Servlet 6.0    │
    └─────────────────┘         Migration             └─────────────────┘

    ┌─────────────────┐                               ┌─────────────────┐
    │   JSP Pages     │  ─────────────────────────▶   │   Thymeleaf /   │
    │   Scriptlets    │         Template              │   React SPA     │
    └─────────────────┘         Migration             └─────────────────┘

    ┌─────────────────┐                               ┌─────────────────┐
    │  Raw JDBC       │  ─────────────────────────▶   │  Spring Data    │
    │  SQL Strings    │         ORM                   │  JPA            │
    └─────────────────┘         Migration             └─────────────────┘

    ┌─────────────────┐                               ┌─────────────────┐
    │  No Security    │  ─────────────────────────▶   │  Spring         │
    │  Plaintext PWD  │         Security              │  Security       │
    └─────────────────┘         Implementation        └─────────────────┘

    ┌─────────────────┐                               ┌─────────────────┐
    │  URL Parameters │  ─────────────────────────▶   │  JWT + Redis    │
    │  (Credentials)  │         Session               │  Sessions       │
    └─────────────────┘         Management            └─────────────────┘

    ┌─────────────────┐                               ┌─────────────────┐
    │  No Build Tool  │  ─────────────────────────▶   │  Maven 3.9.x    │
    │  Manual Compile │         Build                 │  CI/CD Pipeline │
    └─────────────────┘         Automation            └─────────────────┘

    ┌─────────────────┐                               ┌─────────────────┐
    │  No Tests       │  ─────────────────────────▶   │  JUnit 5        │
    │  0% Coverage    │         Testing               │  80% Coverage   │
    └─────────────────┘         Implementation        └─────────────────┘

    ┌─────────────────┐                               ┌─────────────────┐
    │  No Logging     │  ─────────────────────────▶   │  SLF4J +        │
    │  System.out     │         Logging               │  Logback + ELK  │
    └─────────────────┘         Implementation        └─────────────────┘
```

### 9.2 Migration Phases

| Phase | Duration | Focus | Key Deliverables |
|-------|----------|-------|------------------|
| **Phase 1** | Weeks 1-4 | Security Fixes | PreparedStatement, BCrypt, Session mgmt |
| **Phase 2** | Weeks 5-8 | Build & Test | Maven, JUnit, CI/CD pipeline |
| **Phase 3** | Weeks 9-16 | Framework Migration | Spring Boot, JPA, Security |
| **Phase 4** | Weeks 17-24 | UI Modernization | Thymeleaf/React, responsive design |
| **Phase 5** | Weeks 25-32 | Infrastructure | Docker, monitoring, cloud deployment |

---

## 10. Appendix

### 10.1 API Specification (OpenAPI Summary)

| Endpoint | Method | Description | Auth Required |
|----------|--------|-------------|---------------|
| /api/auth/login | POST | User authentication | No |
| /api/auth/logout | POST | Session termination | Yes |
| /api/auth/refresh | POST | Token refresh | Yes (refresh token) |
| /api/accounts | GET | List user accounts | Yes |
| /api/accounts/{id} | GET | Account details | Yes |
| /api/accounts | POST | Open new account | Yes |
| /api/transactions/deposit | POST | Deposit funds | Yes |
| /api/transactions/withdraw | POST | Withdraw funds | Yes |
| /api/transactions/transfer | POST | Transfer funds | Yes |
| /api/transactions/history | GET | Transaction history | Yes |
| /api/admin/users | GET | List users (admin) | Yes (ADMIN) |
| /api/admin/audit | GET | Audit log (admin) | Yes (AUDITOR) |

### 10.2 Configuration Properties

```yaml
# application.yml (Target Configuration)
spring:
  application:
    name: online-banking-system
  
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
  
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.SQLServerDialect
  
  security:
    jwt:
      secret: ${JWT_SECRET}
      expiration: 900000  # 15 minutes
      refresh-expiration: 604800000  # 7 days
  
  session:
    store-type: redis
    redis:
      namespace: banking:session
  
  cache:
    type: redis
    redis:
      time-to-live: 3600000  # 1 hour

server:
  port: 8080
  ssl:
    enabled: true
    key-store: ${SSL_KEYSTORE}
    key-store-password: ${SSL_PASSWORD}

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

### 10.3 References

- CURRENT_STATE_ARCHITECTURE.md - Current architecture documentation
- UPGRADE_ASSESSMENT_REPORT.md - Detailed upgrade recommendations
- TECH_DEBT_REGISTER.md - Technical debt inventory
- CVE_REPORT.md - Security vulnerability report
- DEPENDENCY_INVENTORY.md - Dependency analysis
- BUSINESS_CASE.md - Financial justification
- PRODUCT_VISION.md - Product strategy

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 1 completion  
**Status:** Complete - Target Architecture Defined

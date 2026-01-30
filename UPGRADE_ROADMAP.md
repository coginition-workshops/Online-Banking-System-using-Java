# Upgrade Roadmap
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This Upgrade Roadmap provides a visual and strategic overview of the Online Banking System modernization journey. The roadmap spans 24 weeks (6 months) and transforms the legacy Java Servlet/JSP application into a modern, secure, cloud-ready Spring Boot platform. This document serves as the primary reference for stakeholders to understand the modernization timeline, key milestones, and strategic objectives.

---

## 1. Roadmap Vision

### 1.1 Strategic Objectives

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           MODERNIZATION VISION                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    FROM (Current State)                          TO (Target State)
    ════════════════════                          ═════════════════

    ┌─────────────────────┐                       ┌─────────────────────┐
    │  Legacy Servlet/JSP │                       │  Spring Boot 3.2.x  │
    │  Java 8+ Compatible │         ───►          │  Java 21 LTS        │
    │  javax.servlet      │                       │  jakarta.servlet    │
    │  Raw JDBC           │                       │  Spring Data JPA    │
    │  HTML Framesets     │                       │  Modern Responsive  │
    │  No Security        │                       │  Spring Security    │
    │  No Tests           │                       │  >50% Coverage      │
    │  Manual Deployment  │                       │  CI/CD Pipeline     │
    │  No Monitoring      │                       │  Full Observability │
    └─────────────────────┘                       └─────────────────────┘

    Key Outcomes:
    ─────────────
    ✓ Zero critical security vulnerabilities
    ✓ PCI-DSS and GDPR compliance ready
    ✓ 40% reduction in development time
    ✓ 99.9% availability target
    ✓ Cloud-native architecture
```

### 1.2 Success Metrics

| Metric | Current | Target | Measurement |
|--------|---------|--------|-------------|
| Security Vulnerabilities | 12 Critical | 0 Critical | OWASP ZAP Scan |
| Test Coverage | 0% | >50% | JaCoCo Report |
| Deployment Frequency | Manual | Daily capable | CI/CD Metrics |
| Mean Time to Recovery | Unknown | <1 hour | Incident Metrics |
| Developer Productivity | Baseline | +40% | Velocity Tracking |
| System Availability | Unknown | 99.9% | Monitoring |

---

## 2. Master Roadmap Timeline

### 2.1 High-Level Timeline

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           MASTER ROADMAP TIMELINE                                    │
│                              24 Weeks / 6 Months                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    2026
    ════

    FEBRUARY                    MARCH                       APRIL
    Week 1  2  3  4            Week 5  6  7  8            Week 9  10  11  12
    ┌──────────────────┐       ┌──────────────────┐       ┌──────────────────────────┐
    │ ████████████████ │       │ ████████████████ │       │ ████████████████████████ │
    │   WAVE 1         │       │   WAVE 2         │       │        WAVE 3            │
    │   SECURITY       │       │   BUILD & TEST   │       │    JAVA MODERNIZATION    │
    │   HARDENING      │       │   INFRASTRUCTURE │       │                          │
    └──────────────────┘       └──────────────────┘       └──────────────────────────┘
           │                          │                              │
           ▼                          ▼                              ▼
        R1.0.0                     R2.0.0                         R3.0.0
      Security                   Build/Test                    Java 21 +
      Release                    Release                       Jakarta


    MAY                         JUNE                        JULY
    Week 13  14  15  16        Week 17  18  19  20        Week 21  22  23  24
    ┌──────────────────────────┐┌──────────────────────────────────────────────┐
    │ ████████████████████████ ││ ████████████████████████████████████████████ │
    │      WAVE 4              ││              WAVE 5                          │
    │   SPRING BOOT            ││         UI & INFRASTRUCTURE                  │
    │   MIGRATION              ││                                              │
    └──────────────────────────┘└──────────────────────────────────────────────┘
              │                              │
              ▼                              ▼
           R4.0.0                         R5.0.0
         Spring Boot                    UI + Cloud
          Release                        Release


    Legend:
    ═══════
    ████  Active Development
    ▼     Major Release
    R     Release Version
```

### 2.2 Detailed Week-by-Week Timeline

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                        DETAILED WEEKLY TIMELINE                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

Week  Wave   Focus Area                    Key Deliverables                    Release
────  ────   ──────────                    ────────────────                    ───────
  1    1     SQL Injection                 PreparedStatement migration
  2    1     Password Security             BCrypt implementation
  3    1     Session Management            HTTP session auth
  4    1     Credentials & Validation      Env vars, input validation         R1.0.0
  ─────────────────────────────────────────────────────────────────────────────────────
  5    2     Maven Setup                   pom.xml, project structure
  6    2     Testing & CI/CD               JUnit 5, GitHub Actions            R2.0.0
  ─────────────────────────────────────────────────────────────────────────────────────
  7    3     Java 21 Upgrade               Runtime upgrade, compilation
  8    3     Jakarta Migration             javax → jakarta namespace
  9    3     Deprecated APIs               Modern API replacements
 10    3     Modern Features               Records, pattern matching
 11    3     Integration Testing           Full system testing
 12    3     Stabilization                 Bug fixes, performance             R3.0.0
  ─────────────────────────────────────────────────────────────────────────────────────
 13    4     Spring Boot Foundation        Project setup, configuration
 14    4     Entity & Repository           JPA entities, Spring Data
 15    4     Service Layer                 Business logic migration
 16    4     Spring Security               Authentication, authorization
 17    4     REST API                      Controllers, documentation
 18    4     Integration & Testing         Full system testing                R4.0.0
  ─────────────────────────────────────────────────────────────────────────────────────
 19    5     UI Framework                  Modern UI implementation
 20    5     Docker                        Containerization
 21    5     Monitoring                    Metrics, dashboards
 22    5     Logging                       Structured logging
 23    5     Cloud Readiness               Kubernetes manifests
 24    5     Final Release                 Documentation, handover            R5.0.0
```

---

## 3. Wave Details

### 3.1 Wave 1: Security Hardening (Weeks 1-4)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 1: SECURITY HARDENING                                        │
│                         Weeks 1-4 | Priority: CRITICAL                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    OBJECTIVE: Eliminate all critical security vulnerabilities

    Week 1                Week 2                Week 3                Week 4
    ┌─────────────┐       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
    │ SQL         │       │ Password    │       │ Session     │       │ Credentials │
    │ Injection   │ ───►  │ Security    │ ───►  │ Management  │ ───►  │ & Validation│
    │ Prevention  │       │ (BCrypt)    │       │ (HTTP)      │       │             │
    └─────────────┘       └─────────────┘       └─────────────┘       └─────────────┘
          │                     │                     │                     │
          ▼                     ▼                     ▼                     ▼
    ┌─────────────┐       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
    │PreparedStmt │       │BCrypt hash  │       │HttpSession  │       │Env vars     │
    │All queries  │       │Cost 12+     │       │Timeout      │       │Input valid  │
    │0 SQLi vulns │       │Migration    │       │Logout       │       │Whitelist    │
    └─────────────┘       └─────────────┘       └─────────────┘       └─────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ SUCCESS CRITERIA                                                                 │
    ├─────────────────────────────────────────────────────────────────────────────────┤
    │ ☐ Zero SQL injection vulnerabilities (OWASP ZAP)                                │
    │ ☐ All passwords hashed with BCrypt (cost factor 12)                             │
    │ ☐ HTTP session management implemented                                           │
    │ ☐ No hardcoded credentials in source code                                       │
    │ ☐ All user inputs validated                                                     │
    └─────────────────────────────────────────────────────────────────────────────────┘

    RISK LEVEL: HIGH          ROLLBACK COMPLEXITY: LOW          RELEASE: R1.0.0
```

### 3.2 Wave 2: Build & Test Infrastructure (Weeks 3-6)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 2: BUILD & TEST INFRASTRUCTURE                               │
│                         Weeks 3-6 | Priority: HIGH                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

    OBJECTIVE: Establish modern development infrastructure

    Week 3-4              Week 5                Week 6
    (Overlap)             ┌─────────────┐       ┌─────────────┐
    ┌─────────────┐       │ Testing     │       │ CI/CD &     │
    │ Maven       │ ───►  │ Framework   │ ───►  │ Quality     │
    │ Setup       │       │ (JUnit 5)   │       │ Tools       │
    └─────────────┘       └─────────────┘       └─────────────┘
          │                     │                     │
          ▼                     ▼                     ▼
    ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
    │pom.xml      │       │Unit tests   │       │GitHub Actions│
    │Std layout   │       │Coverage >50%│       │SpotBugs     │
    │Profiles     │       │Mockito      │       │OWASP Check  │
    └─────────────┘       └─────────────┘       └─────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ SUCCESS CRITERIA                                                                 │
    ├─────────────────────────────────────────────────────────────────────────────────┤
    │ ☐ mvn clean install succeeds                                                    │
    │ ☐ Test coverage > 50%                                                           │
    │ ☐ CI/CD pipeline operational                                                    │
    │ ☐ Code quality gates passing                                                    │
    │ ☐ Security scanning integrated                                                  │
    └─────────────────────────────────────────────────────────────────────────────────┘

    RISK LEVEL: LOW           ROLLBACK COMPLEXITY: LOW          RELEASE: R2.0.0
```

### 3.3 Wave 3: Java Modernization (Weeks 5-12)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 3: JAVA PLATFORM MODERNIZATION                               │
│                         Weeks 5-12 | Priority: HIGH                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    OBJECTIVE: Upgrade to Java 21 LTS and Jakarta EE 10

    Weeks 5-6             Weeks 7-8             Weeks 9-10            Weeks 11-12
    ┌─────────────┐       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
    │ Java 21     │       │ Jakarta     │       │ Deprecated  │       │ Modern      │
    │ Upgrade     │ ───►  │ Namespace   │ ───►  │ API         │ ───►  │ Features    │
    │             │       │ Migration   │       │ Replacement │       │             │
    └─────────────┘       └─────────────┘       └─────────────┘       └─────────────┘
          │                     │                     │                     │
          ▼                     ▼                     ▼                     ▼
    ┌─────────────┐       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
    │JDK 21 LTS   │       │javax→jakarta│       │valueOf()    │       │Records      │
    │Compilation  │       │web.xml      │       │Generics     │       │Pattern match│
    │CI/CD update │       │Tomcat 10.1  │       │try-resources│       │Text blocks  │
    └─────────────┘       └─────────────┘       └─────────────┘       └─────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ SUCCESS CRITERIA                                                                 │
    ├─────────────────────────────────────────────────────────────────────────────────┤
    │ ☐ Application runs on Java 21 LTS                                               │
    │ ☐ All jakarta namespace migration complete                                      │
    │ ☐ Zero deprecation warnings                                                     │
    │ ☐ Performance within 10% of baseline                                            │
    │ ☐ All tests passing                                                             │
    └─────────────────────────────────────────────────────────────────────────────────┘

    RISK LEVEL: MEDIUM        ROLLBACK COMPLEXITY: MEDIUM        RELEASE: R3.0.0
```

### 3.4 Wave 4: Spring Boot Migration (Weeks 11-18)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 4: SPRING BOOT MIGRATION                                     │
│                         Weeks 11-18 | Priority: HIGH                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

    OBJECTIVE: Migrate to Spring Boot 3.2.x framework

    Weeks 11-12           Weeks 13-14           Weeks 15-16           Weeks 17-18
    ┌─────────────┐       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
    │ Spring Boot │       │ Entity &    │       │ Spring      │       │ REST API    │
    │ Foundation  │ ───►  │ Repository  │ ───►  │ Security    │ ───►  │ Development │
    │             │       │ Layer       │       │             │       │             │
    └─────────────┘       └─────────────┘       └─────────────┘       └─────────────┘
          │                     │                     │                     │
          ▼                     ▼                     ▼                     ▼
    ┌─────────────┐       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
    │Boot 3.2.x   │       │JPA Entities │       │JWT Auth     │       │REST Ctrl    │
    │Starters     │       │Spring Data  │       │CSRF protect │       │OpenAPI      │
    │Config       │       │Repositories │       │RBAC         │       │Exception    │
    └─────────────┘       └─────────────┘       └─────────────┘       └─────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ SUCCESS CRITERIA                                                                 │
    ├─────────────────────────────────────────────────────────────────────────────────┤
    │ ☐ Spring Boot application running in production                                 │
    │ ☐ All business logic migrated                                                   │
    │ ☐ Spring Security configured correctly                                          │
    │ ☐ REST API documented with OpenAPI                                              │
    │ ☐ Performance acceptable                                                        │
    └─────────────────────────────────────────────────────────────────────────────────┘

    RISK LEVEL: HIGH          ROLLBACK COMPLEXITY: HIGH          RELEASE: R4.0.0

    DEPLOYMENT STRATEGY: Blue-Green with parallel operation
```

### 3.5 Wave 5: UI & Infrastructure (Weeks 17-24)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 5: UI & INFRASTRUCTURE                                       │
│                         Weeks 17-24 | Priority: MEDIUM                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    OBJECTIVE: Modernize UI and establish cloud-ready infrastructure

    Weeks 17-18           Weeks 19-20           Weeks 21-22           Weeks 23-24
    ┌─────────────┐       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
    │ UI          │       │ Docker      │       │ Monitoring  │       │ Cloud       │
    │ Modernization│ ───► │ Container   │ ───►  │ & Logging   │ ───►  │ Readiness   │
    │             │       │             │       │             │       │             │
    └─────────────┘       └─────────────┘       └─────────────┘       └─────────────┘
          │                     │                     │                     │
          ▼                     ▼                     ▼                     ▼
    ┌─────────────┐       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
    │Modern UI    │       │Dockerfile   │       │Micrometer   │       │K8s manifests│
    │Responsive   │       │Compose      │       │Prometheus   │       │Helm charts  │
    │Accessible   │       │Security     │       │Grafana      │       │Documentation│
    └─────────────┘       └─────────────┘       └─────────────┘       └─────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ SUCCESS CRITERIA                                                                 │
    ├─────────────────────────────────────────────────────────────────────────────────┤
    │ ☐ Modern responsive UI deployed                                                 │
    │ ☐ Docker deployment operational                                                 │
    │ ☐ Monitoring dashboards live                                                    │
    │ ☐ Structured logging implemented                                                │
    │ ☐ Cloud deployment documentation complete                                       │
    └─────────────────────────────────────────────────────────────────────────────────┘

    RISK LEVEL: MEDIUM        ROLLBACK COMPLEXITY: MEDIUM        RELEASE: R5.0.0
```

---

## 4. Technology Evolution

### 4.1 Technology Stack Transformation

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TECHNOLOGY STACK EVOLUTION                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    LAYER           CURRENT                 WAVE        TARGET
    ─────           ───────                 ────        ──────

    Runtime         Java 8+ compatible      Wave 3      Java 21 LTS
                    │                                   │
                    └───────────────────────────────────┘

    Framework       Raw Servlet/JSP         Wave 4      Spring Boot 3.2.x
                    │                                   │
                    └───────────────────────────────────┘

    Namespace       javax.servlet           Wave 3      jakarta.servlet
                    │                                   │
                    └───────────────────────────────────┘

    Data Access     Raw JDBC                Wave 4      Spring Data JPA
                    │                                   │
                    └───────────────────────────────────┘

    Security        None (plaintext)        Wave 1,4    Spring Security + BCrypt
                    │                                   │
                    └───────────────────────────────────┘

    UI              HTML Framesets          Wave 5      Modern Responsive
                    │                                   │
                    └───────────────────────────────────┘

    Build           None                    Wave 2      Maven 3.9+
                    │                                   │
                    └───────────────────────────────────┘

    Testing         None                    Wave 2      JUnit 5 + Mockito
                    │                                   │
                    └───────────────────────────────────┘

    CI/CD           Manual                  Wave 2      GitHub Actions
                    │                                   │
                    └───────────────────────────────────┘

    Container       None                    Wave 5      Docker + K8s
                    │                                   │
                    └───────────────────────────────────┘

    Monitoring      None                    Wave 5      Prometheus + Grafana
                    │                                   │
                    └───────────────────────────────────┘
```

### 4.2 Dependency Evolution

| Component | Current | After Wave 2 | After Wave 3 | After Wave 4 | After Wave 5 |
|-----------|---------|--------------|--------------|--------------|--------------|
| Java | 8+ | 8+ | 21 LTS | 21 LTS | 21 LTS |
| Servlet API | javax 3.x | javax 3.x | jakarta 6.0 | jakarta 6.0 | jakarta 6.0 |
| JDBC Driver | Unknown | 12.6.x | 12.6.x | 12.6.x | 12.6.x |
| Spring Boot | - | - | - | 3.2.x | 3.2.x |
| Spring Security | - | - | - | 6.2.x | 6.2.x |
| JUnit | - | 5.10.x | 5.10.x | 5.10.x | 5.10.x |
| Docker | - | - | - | - | 24.x |

---

## 5. Milestone Summary

### 5.1 Key Milestones

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           KEY MILESTONES                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Week 4  ─────────────────────────────────────────────────────────────────────────►
            │
            ▼
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ M1: SECURITY BASELINE                                                          │
    │ • Zero critical security vulnerabilities                                       │
    │ • Compliance-ready security controls                                           │
    └───────────────────────────────────────────────────────────────────────────────┘

    Week 6  ─────────────────────────────────────────────────────────────────────────►
            │
            ▼
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ M2: DEVELOPMENT INFRASTRUCTURE                                                 │
    │ • Automated build and test pipeline                                            │
    │ • Code quality gates operational                                               │
    └───────────────────────────────────────────────────────────────────────────────┘

    Week 12 ─────────────────────────────────────────────────────────────────────────►
            │
            ▼
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ M3: PLATFORM MODERNIZATION                                                     │
    │ • Java 21 LTS running in production                                            │
    │ • Jakarta EE 10 namespace migration complete                                   │
    └───────────────────────────────────────────────────────────────────────────────┘

    Week 18 ─────────────────────────────────────────────────────────────────────────►
            │
            ▼
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ M4: FRAMEWORK MODERNIZATION                                                    │
    │ • Spring Boot 3.2.x in production                                              │
    │ • Modern security architecture                                                 │
    └───────────────────────────────────────────────────────────────────────────────┘

    Week 24 ─────────────────────────────────────────────────────────────────────────►
            │
            ▼
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ M5: MODERNIZATION COMPLETE                                                     │
    │ • Cloud-ready architecture                                                     │
    │ • Full observability                                                           │
    │ • Modern user experience                                                       │
    └───────────────────────────────────────────────────────────────────────────────┘
```

### 5.2 Milestone Checklist

| Milestone | Week | Key Deliverables | Success Criteria |
|-----------|------|------------------|------------------|
| M1 | 4 | Security hardening complete | 0 critical vulnerabilities |
| M2 | 6 | CI/CD operational | Automated build/test/deploy |
| M3 | 12 | Java 21 + Jakarta | Platform upgraded |
| M4 | 18 | Spring Boot live | Framework migrated |
| M5 | 24 | Modernization complete | All objectives met |

---

## 6. Resource Requirements

### 6.1 Team Structure

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           TEAM STRUCTURE                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

                              ┌─────────────────┐
                              │ Project Sponsor │
                              │   (Executive)   │
                              └────────┬────────┘
                                       │
                              ┌────────┴────────┐
                              │ Project Manager │
                              └────────┬────────┘
                                       │
           ┌───────────────────────────┼───────────────────────────┐
           │                           │                           │
    ┌──────┴──────┐            ┌───────┴───────┐           ┌───────┴───────┐
    │ Tech Lead   │            │   QA Lead     │           │ DevOps Lead   │
    │ (1 FTE)     │            │   (1 FTE)     │           │   (0.5 FTE)   │
    └──────┬──────┘            └───────┬───────┘           └───────┬───────┘
           │                           │                           │
    ┌──────┴──────┐            ┌───────┴───────┐           ┌───────┴───────┐
    │ Developers  │            │ QA Engineers  │           │ DevOps Eng    │
    │ (3 FTE)     │            │   (1 FTE)     │           │   (0.5 FTE)   │
    └─────────────┘            └───────────────┘           └───────────────┘

    Total Team: 7 FTE
    ─────────────────
    • 1 Tech Lead
    • 3 Developers
    • 1 QA Lead
    • 1 QA Engineer
    • 1 DevOps (shared)
```

### 6.2 Resource Allocation by Wave

| Wave | Developers | QA | DevOps | Duration |
|------|------------|-----|--------|----------|
| Wave 1 | 3 | 1 | 0.5 | 4 weeks |
| Wave 2 | 2 | 1 | 1 | 4 weeks |
| Wave 3 | 3 | 1 | 0.5 | 8 weeks |
| Wave 4 | 3 | 2 | 0.5 | 8 weeks |
| Wave 5 | 2 | 1 | 1 | 8 weeks |

### 6.3 Skills Required

| Skill | Wave 1 | Wave 2 | Wave 3 | Wave 4 | Wave 5 |
|-------|--------|--------|--------|--------|--------|
| Java Security | Required | - | - | - | - |
| Maven/Gradle | - | Required | Required | Required | Required |
| JUnit/Testing | - | Required | Required | Required | Required |
| Java 21 | - | - | Required | Required | Required |
| Spring Boot | - | - | - | Required | Required |
| Spring Security | - | - | - | Required | - |
| Docker/K8s | - | - | - | - | Required |
| Monitoring | - | - | - | - | Required |

---

## 7. Budget Summary

### 7.1 Investment Overview

| Category | Amount | Percentage |
|----------|--------|------------|
| Personnel (7 FTE x 6 months) | $126,000 | 80% |
| Training & Certification | $10,000 | 6% |
| Tools & Licenses | $8,000 | 5% |
| Infrastructure | $8,000 | 5% |
| Contingency (15%) | $5,000 | 4% |
| **Total** | **$157,000** | **100%** |

### 7.2 ROI Projection

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           ROI PROJECTION                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Investment: $157,000

    Benefits (3-Year):
    ──────────────────
    Risk Reduction (breach prevention)     $6,450,000
    Productivity Improvement               $  360,000
    Maintenance Cost Reduction             $  180,000
    Compliance Cost Avoidance              $  100,000
    ─────────────────────────────────────────────────
    Total Benefits                         $7,090,000

    ROI = (Benefits - Investment) / Investment
    ROI = ($7,090,000 - $157,000) / $157,000
    ROI = 4,416%

    Payback Period: < 1 month (based on risk reduction alone)
```

---

## 8. Risk Summary

### 8.1 Top Risks by Wave

| Wave | Top Risk | Mitigation |
|------|----------|------------|
| Wave 1 | SQL injection exploitation before fix | WAF, accelerated timeline |
| Wave 2 | Learning curve for new tools | Training, documentation |
| Wave 3 | Jakarta migration complexity | Eclipse Transformer, testing |
| Wave 4 | Spring Boot learning curve | Training, consultant |
| Wave 5 | User adoption of new UI | User involvement, gradual rollout |

### 8.2 Risk Trend

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           RISK TREND OVER TIME                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Risk Level
    ▲
    │
    │  ████
    │  ████ ████
    │  ████ ████
    │  ████ ████ ████
    │  ████ ████ ████ ████
    │  ████ ████ ████ ████ ████
    └──────────────────────────────────────────────────────────────────────────────►
       Current  Wave 1   Wave 2   Wave 3   Wave 4   Wave 5   Post

    Legend:
    ████ = Risk Level (decreasing over time as vulnerabilities are addressed)
```

---

## 9. Governance

### 9.1 Decision Authority

| Decision Type | Authority | Escalation |
|---------------|-----------|------------|
| Technical decisions | Tech Lead | Project Manager |
| Scope changes | Project Manager | Steering Committee |
| Budget changes | Project Manager | Sponsor |
| Timeline changes | Project Manager | Steering Committee |
| Go/No-Go releases | Release Manager | Steering Committee |

### 9.2 Review Cadence

| Review | Frequency | Participants |
|--------|-----------|--------------|
| Daily Standup | Daily | Development Team |
| Sprint Review | Bi-weekly | All Stakeholders |
| Steering Committee | Monthly | Leadership |
| Risk Review | Weekly | Project Team |
| Architecture Review | Per Wave | Tech Lead, Architects |

---

## 10. Success Criteria

### 10.1 Project Success Metrics

| Metric | Target | Measurement |
|--------|--------|-------------|
| On-Time Delivery | 100% milestones | Schedule tracking |
| Budget Adherence | Within 10% | Financial tracking |
| Quality | 0 critical defects | Defect tracking |
| Security | 0 critical vulnerabilities | Security scans |
| Stakeholder Satisfaction | >80% | Surveys |

### 10.2 Definition of Done (Project)

- [ ] All 5 waves completed successfully
- [ ] All releases deployed to production
- [ ] Zero critical security vulnerabilities
- [ ] Test coverage > 50%
- [ ] CI/CD pipeline operational
- [ ] Documentation complete
- [ ] Team trained on new stack
- [ ] Monitoring and alerting operational
- [ ] Stakeholder sign-off obtained

---

## 11. Appendix

### 11.1 Related Documents

| Document | Purpose |
|----------|---------|
| UPGRADE_ASSESSMENT_REPORT.md | Initial assessment and recommendations |
| TECH_DEBT_REGISTER.md | Technical debt inventory |
| CVE_REPORT.md | Security vulnerability analysis |
| BUSINESS_CASE.md | Financial justification |
| PRODUCT_BACKLOG.md | Detailed backlog items |
| USER_STORIES.md | User story details |
| RISK_REGISTER.md | Risk management |
| RELEASE_PLAN.md | Release procedures |
| INCREMENTAL_UPGRADE_PLAN.md | Detailed wave plans |

### 11.2 Glossary

| Term | Definition |
|------|------------|
| Wave | A phase of the modernization with specific objectives |
| Release | A deployable version of the application |
| Checkpoint | A quality gate between waves |
| Rollback | Reverting to a previous version |
| Blue-Green | Deployment strategy with parallel environments |

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** Monthly  
**Status:** Approved

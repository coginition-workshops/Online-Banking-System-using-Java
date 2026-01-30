# Critical Path Dependencies
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Project Manager:** Project Management Office  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document identifies and prioritizes the critical path dependencies for the Online Banking System modernization project. The critical path represents the longest sequence of dependent tasks that determines the minimum project duration. Understanding these dependencies is essential for effective resource allocation, risk mitigation, and schedule management.

---

## 1. Critical Path Overview

### 1.1 Critical Path Definition

The critical path is the sequence of project activities that determines the shortest possible project duration. Any delay in critical path activities directly impacts the project completion date.

**Project Duration:** 24 weeks (12 sprints)
**Critical Path Length:** 24 weeks
**Float/Slack:** 0 days on critical path

### 1.2 Critical Path Visualization

```
CRITICAL PATH DIAGRAM
=====================

Week:  1   2   3   4   5   6   7   8   9  10  11  12  13  14  15  16  17  18  19  20  21  22  23  24
       |---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|

CRITICAL PATH (No Float):
[S0: Foundation]──>[S1: Security]──>[S2: Session]──>[S3: Validation]──>[S4: Java 11]──>[S5: Java 17]
       │                  │               │               │                │               │
       └──────────────────┴───────────────┴───────────────┴────────────────┴───────────────┘
                                          │
                                          ▼
[S6: Java 21/Spring]──>[S7: Domain]──>[S8: Service]──>[S9: Controller]──>[S10: UI]──>[S11: Infra]──>[S12: Release]
       │                    │              │               │                │            │              │
       └────────────────────┴──────────────┴───────────────┴────────────────┴────────────┴──────────────┘

PARALLEL WORK OPPORTUNITIES (Has Float):
                    [Documentation]─────────────────────────────────────────────────────────────────────>
                              [Test Automation]─────────────────────────────────────────────────────────>
                                        [Monitoring Setup]──────────────────────────────────────────────>

Legend:
──> = Critical path dependency (no float)
─── = Parallel work (has float)
[ ] = Sprint/Activity
```

### 1.3 Critical Path Summary

| Sequence | Sprint | Duration | Dependency Type | Float |
|----------|--------|----------|-----------------|-------|
| 1 | S0: Foundation | 2 weeks | Start | 0 days |
| 2 | S1: Security Fixes | 2 weeks | Finish-to-Start | 0 days |
| 3 | S2: Session Management | 2 weeks | Finish-to-Start | 0 days |
| 4 | S3: Input Validation | 2 weeks | Finish-to-Start | 0 days |
| 5 | S4: Java 11 Migration | 2 weeks | Finish-to-Start | 0 days |
| 6 | S5: Java 17 Migration | 2 weeks | Finish-to-Start | 0 days |
| 7 | S6: Java 21 + Spring Boot | 2 weeks | Finish-to-Start | 0 days |
| 8 | S7: Domain Layer | 2 weeks | Finish-to-Start | 0 days |
| 9 | S8: Service Layer | 2 weeks | Finish-to-Start | 0 days |
| 10 | S9: Controller Layer | 2 weeks | Finish-to-Start | 0 days |
| 11 | S10: UI Modernization | 2 weeks | Finish-to-Start | 0 days |
| 12 | S11: Infrastructure | 2 weeks | Finish-to-Start | 0 days |
| 13 | S12: Final Release | 2 weeks | Finish-to-Start | 0 days |

---

## 2. Dependency Classification

### 2.1 Dependency Types

| Type | Description | Example |
|------|-------------|---------|
| **Mandatory (Hard)** | Technically required sequence | Java 11 before Java 17 |
| **Discretionary (Soft)** | Best practice sequence | Security before features |
| **External** | Outside project control | Vendor releases |
| **Internal** | Within project control | Team availability |

### 2.2 Dependency Matrix

```
DEPENDENCY MATRIX
=================

                    S0   S1   S2   S3   S4   S5   S6   S7   S8   S9  S10  S11  S12
Sprint 0 (S0)       -    FS   -    -    -    -    -    -    -    -    -    -    -
Sprint 1 (S1)       -    -    FS   -    -    -    -    -    -    -    -    -    -
Sprint 2 (S2)       -    -    -    FS   -    -    -    -    -    -    -    -    -
Sprint 3 (S3)       -    -    -    -    FS   -    -    -    -    -    -    -    -
Sprint 4 (S4)       -    -    -    -    -    FS   -    -    -    -    -    -    -
Sprint 5 (S5)       -    -    -    -    -    -    FS   -    -    -    -    -    -
Sprint 6 (S6)       -    -    -    -    -    -    -    FS   -    -    -    -    -
Sprint 7 (S7)       -    -    -    -    -    -    -    -    FS   -    -    -    -
Sprint 8 (S8)       -    -    -    -    -    -    -    -    -    FS   -    -    -
Sprint 9 (S9)       -    -    -    -    -    -    -    -    -    -    FS   -    -
Sprint 10 (S10)     -    -    -    -    -    -    -    -    -    -    -    FS   -
Sprint 11 (S11)     -    -    -    -    -    -    -    -    -    -    -    -    FS
Sprint 12 (S12)     -    -    -    -    -    -    -    -    -    -    -    -    -

Legend:
FS = Finish-to-Start (predecessor must finish before successor starts)
SS = Start-to-Start (can start together)
FF = Finish-to-Finish (must finish together)
-  = No direct dependency
```

---

## 3. Sprint-to-Sprint Dependencies

### 3.1 Sprint 0 → Sprint 1 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** HIGH

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| Maven pom.xml created | Security fixes can be tested | Build system required for testing |
| JUnit 5 configured | Security unit tests | Test framework required |
| CI/CD pipeline setup | Automated security testing | Pipeline runs tests on commit |
| Project structure | Code organization | Standard layout for new code |

**Blocking Conditions:**
- Maven build must succeed before security work begins
- Test framework must be operational
- CI pipeline must trigger on commits

**Risk if Delayed:** All subsequent sprints delayed by equal duration

### 3.2 Sprint 1 → Sprint 2 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** HIGH

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| SQL injection fixes | Session management | Secure foundation required |
| Password hashing | Session authentication | Passwords must be secure first |
| Security tests passing | Session tests | Security baseline established |

**Blocking Conditions:**
- Zero SQL injection vulnerabilities
- BCrypt password hashing implemented
- Security scan passed

**Risk if Delayed:** Session management built on insecure foundation

### 3.3 Sprint 2 → Sprint 3 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** MEDIUM

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| Session management | Input validation | Session context for validation |
| Credential externalization | Environment configuration | Config pattern established |
| Session tests passing | Validation tests | Authentication working |

**Blocking Conditions:**
- HTTP session authentication working
- No credentials in URL parameters
- Environment variable configuration working

**Risk if Delayed:** Input validation without proper session context

### 3.4 Sprint 3 → Sprint 4 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** HIGH

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| Input validation complete | Java 11 migration | Stable codebase for migration |
| All security fixes | Platform upgrade | Security before platform changes |
| Deprecated API identification | Java 11 fixes | Know what to fix |

**Blocking Conditions:**
- All Wave 1 security work complete
- Codebase stable and tested
- Deprecated APIs documented

**Risk if Delayed:** Java migration on unstable codebase

### 3.5 Sprint 4 → Sprint 5 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** HIGH

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| Java 11 migration complete | Java 17 migration | Sequential upgrade required |
| All tests passing on Java 11 | Java 17 testing | Baseline established |
| Dependencies updated for Java 11 | Dependencies for Java 17 | Incremental updates |

**Blocking Conditions:**
- Application runs on Java 11
- All tests pass on Java 11
- Performance baseline on Java 11

**Risk if Delayed:** Cannot skip Java versions safely

### 3.6 Sprint 5 → Sprint 6 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** HIGH

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| Java 17 migration complete | Java 21 migration | Sequential upgrade required |
| Java 17 features adopted | Java 21 features | Build on previous features |
| All tests passing on Java 17 | Spring Boot foundation | Stable platform for framework |

**Blocking Conditions:**
- Application runs on Java 17
- All tests pass on Java 17
- Ready for Spring Boot 3.2.x (requires Java 17+)

**Risk if Delayed:** Spring Boot 3.x requires Java 17 minimum

### 3.7 Sprint 6 → Sprint 7 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** HIGH

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| Java 21 migration complete | Domain layer | Final Java version for entities |
| Spring Boot foundation | JPA entities | Spring Data JPA required |
| Jakarta namespace | Entity annotations | jakarta.persistence required |

**Blocking Conditions:**
- Spring Boot 3.2.x application starts
- Java 21 runtime configured
- Jakarta EE 10 namespace in use

**Risk if Delayed:** Domain layer built on wrong platform

### 3.8 Sprint 7 → Sprint 8 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** HIGH

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| JPA entities created | Service layer | Services use entities |
| Repositories implemented | Service injection | Services depend on repositories |
| Entity tests passing | Service tests | Data layer verified |

**Blocking Conditions:**
- All entities mapped to database
- All repositories implement CRUD
- Integration tests pass

**Risk if Delayed:** Services without data access layer

### 3.9 Sprint 8 → Sprint 9 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** HIGH

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| Services implemented | Controllers | Controllers call services |
| Transaction management | Controller transactions | Proper transaction boundaries |
| Service tests passing | Controller tests | Business logic verified |

**Blocking Conditions:**
- All business logic in services
- Transaction management configured
- Service layer tests pass

**Risk if Delayed:** Controllers without business logic

### 3.10 Sprint 9 → Sprint 10 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** MEDIUM

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| REST controllers | UI integration | UI calls REST APIs |
| Spring Security | UI authentication | Secure UI access |
| API documentation | UI development | API contracts defined |

**Blocking Conditions:**
- All REST endpoints working
- Spring Security configured
- JWT authentication functional

**Risk if Delayed:** UI without backend APIs

### 3.11 Sprint 10 → Sprint 11 Dependencies

**Dependency Type:** Discretionary (Soft)
**Criticality:** MEDIUM

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| UI complete | Containerization | Full application to containerize |
| Application functional | Monitoring setup | Something to monitor |
| All features working | Infrastructure | Complete application |

**Blocking Conditions:**
- UI modernization complete
- All functionality working
- Ready for production deployment

**Risk if Delayed:** Containerizing incomplete application

### 3.12 Sprint 11 → Sprint 12 Dependencies

**Dependency Type:** Mandatory (Hard)
**Criticality:** HIGH

| Predecessor Task | Successor Task | Dependency Reason |
|------------------|----------------|-------------------|
| Docker images built | Final testing | Test containerized app |
| Monitoring configured | Production readiness | Observability required |
| Infrastructure ready | Release preparation | Deployment target ready |

**Blocking Conditions:**
- Docker deployment working
- Monitoring dashboards operational
- Logging infrastructure ready

**Risk if Delayed:** Release without infrastructure

---

## 4. Technology Stack Dependencies

### 4.1 Java Version Dependencies

```
JAVA VERSION DEPENDENCY CHAIN
=============================

Java 8 (Current)
    │
    │ [Sprint 4: Java 11 Migration]
    │ - Update Maven compiler
    │ - Update dependencies
    │ - Fix compilation issues
    ▼
Java 11 LTS
    │
    │ [Sprint 5: Java 17 Migration]
    │ - Update Maven compiler
    │ - Adopt new features (Records, Sealed Classes)
    │ - Update dependencies
    ▼
Java 17 LTS
    │
    │ [Sprint 6: Java 21 Migration]
    │ - Update Maven compiler
    │ - Adopt new features (Virtual Threads)
    │ - Final platform for Spring Boot 3.x
    ▼
Java 21 LTS (Target)

CANNOT SKIP VERSIONS:
- Java 8 → Java 21 directly: HIGH RISK
- Incremental migration reduces risk
- Each version has breaking changes
```

### 4.2 Spring Boot Dependencies

```
SPRING BOOT DEPENDENCY CHAIN
============================

No Framework (Current)
    │
    │ [Prerequisite: Java 17+]
    │ - Spring Boot 3.x requires Java 17 minimum
    │
    │ [Sprint 6: Spring Boot Foundation]
    │ - Add Spring Boot starter dependencies
    │ - Configure application.properties
    │ - Set up Spring Boot application class
    ▼
Spring Boot 3.2.x
    │
    │ [Sprint 7: Spring Data JPA]
    │ - Add spring-boot-starter-data-jpa
    │ - Configure JPA/Hibernate
    │ - Create entities and repositories
    ▼
Spring Data JPA
    │
    │ [Sprint 9: Spring Security]
    │ - Add spring-boot-starter-security
    │ - Configure security filters
    │ - Implement JWT authentication
    ▼
Spring Security 6.x

DEPENDENCY REQUIREMENTS:
- Spring Boot 3.2.x → Java 17+ (MANDATORY)
- Spring Data JPA → Spring Boot (MANDATORY)
- Spring Security 6.x → Spring Boot 3.x (MANDATORY)
```

### 4.3 Jakarta EE Dependencies

```
JAKARTA EE DEPENDENCY CHAIN
===========================

javax.servlet (Current)
    │
    │ [Sprint 6: Jakarta Migration]
    │ - javax.servlet → jakarta.servlet
    │ - javax.persistence → jakarta.persistence
    │ - Update all imports
    ▼
jakarta.servlet (Jakarta EE 10)

BREAKING CHANGE:
- Package rename from javax.* to jakarta.*
- All imports must be updated
- Cannot mix javax and jakarta
- Tomcat 10.1.x required for jakarta.servlet
```

### 4.4 Database Dependencies

```
DATABASE DEPENDENCY CHAIN
=========================

Raw JDBC (Current)
    │
    │ [Sprint 1: Security Fixes]
    │ - PreparedStatement for all queries
    │ - No SQL string concatenation
    ▼
Secure JDBC
    │
    │ [Sprint 7: JPA Migration]
    │ - Entity mapping
    │ - Repository pattern
    │ - Connection pooling (HikariCP)
    ▼
Spring Data JPA + HikariCP

DEPENDENCY REQUIREMENTS:
- Security fixes before JPA migration
- HikariCP included with Spring Boot
- SQL Server JDBC driver update required
```

---

## 5. Infrastructure Dependencies

### 5.1 Build Tool Dependencies

```
BUILD TOOL DEPENDENCY CHAIN
===========================

No Build Tool (Current)
    │
    │ [Sprint 0: Maven Setup]
    │ - Create pom.xml
    │ - Configure dependencies
    │ - Set up project structure
    ▼
Maven 3.9.x
    │
    │ [All Subsequent Sprints]
    │ - Dependency management
    │ - Build automation
    │ - Test execution
    ▼
Maven-based CI/CD

BLOCKING DEPENDENCY:
- ALL work depends on Maven setup
- Sprint 0 is the foundation for everything
- No testing without Maven
```

### 5.2 CI/CD Pipeline Dependencies

```
CI/CD DEPENDENCY CHAIN
======================

No CI/CD (Current)
    │
    │ [Sprint 0: GitHub Actions Setup]
    │ - Create workflow files
    │ - Configure build triggers
    │ - Set up test execution
    ▼
Basic CI (Build + Test)
    │
    │ [Sprint 2: Security Scanning]
    │ - Add OWASP Dependency-Check
    │ - Add secrets scanning
    │ - Add static analysis
    ▼
Security-Enhanced CI
    │
    │ [Sprint 11: Deployment Pipeline]
    │ - Add Docker build
    │ - Add deployment stages
    │ - Add environment promotion
    ▼
Full CI/CD Pipeline

DEPENDENCY REQUIREMENTS:
- Maven required for CI
- Tests required for quality gates
- Docker required for deployment
```

### 5.3 Container Dependencies

```
CONTAINER DEPENDENCY CHAIN
==========================

No Containers (Current)
    │
    │ [Prerequisite: Application Complete]
    │ - All features implemented
    │ - All tests passing
    │
    │ [Sprint 11: Docker Setup]
    │ - Create Dockerfile
    │ - Create docker-compose.yml
    │ - Configure health checks
    ▼
Docker Containers
    │
    │ [Optional: Kubernetes]
    │ - Create K8s manifests
    │ - Configure deployments
    │ - Set up services
    ▼
Kubernetes Deployment

DEPENDENCY REQUIREMENTS:
- Complete application before containerization
- Docker before Kubernetes
- Health checks for orchestration
```

---

## 6. Team Skill Dependencies

### 6.1 Required Skills by Sprint

| Sprint | Required Skills | Team Members | Gap Analysis |
|--------|-----------------|--------------|--------------|
| S0 | Maven, CI/CD | Tech Lead, DevOps | None |
| S1 | Security, SQL | Senior Devs | Training on OWASP |
| S2 | Session Management | Senior Devs | None |
| S3 | Validation | Developers | None |
| S4-S6 | Java 11/17/21 | All Devs | Training on new features |
| S6-S9 | Spring Boot | All Devs | Training required |
| S10 | Thymeleaf, CSS | Developers | Training on Thymeleaf |
| S11 | Docker, K8s | DevOps | None |
| S12 | Testing, Release | QA, All | None |

### 6.2 Knowledge Transfer Dependencies

```
KNOWLEDGE TRANSFER CHAIN
========================

Sprint 0-2: Foundation Knowledge
    │
    │ - Maven build system
    │ - Security best practices
    │ - Testing frameworks
    ▼
Sprint 3-6: Platform Knowledge
    │
    │ - Java 11/17/21 features
    │ - Spring Boot fundamentals
    │ - Jakarta EE migration
    ▼
Sprint 7-9: Framework Knowledge
    │
    │ - Spring Data JPA
    │ - Spring Security
    │ - REST API design
    ▼
Sprint 10-12: Operations Knowledge
    │
    │ - UI frameworks
    │ - Docker/Kubernetes
    │ - Monitoring/Logging

DEPENDENCY: Each phase builds on previous knowledge
```

---

## 7. Risk Dependencies

### 7.1 Security Risk Dependencies

| Risk | Blocking Work | Must Complete Before |
|------|---------------|---------------------|
| SQL Injection | All feature work | Sprint 2 |
| Plaintext Passwords | User authentication | Sprint 2 |
| Session Vulnerabilities | Any authenticated features | Sprint 3 |
| Hardcoded Credentials | Production deployment | Sprint 2 |

**Critical Path Impact:** Security fixes are on critical path and block all subsequent work.

### 7.2 Technical Risk Dependencies

| Risk | Blocking Work | Must Complete Before |
|------|---------------|---------------------|
| Java Version Incompatibility | Spring Boot migration | Sprint 6 |
| Dependency Conflicts | Any new features | Each sprint |
| Database Schema Changes | JPA migration | Sprint 7 |
| API Breaking Changes | UI development | Sprint 10 |

**Critical Path Impact:** Technical risks can cause sprint delays if not addressed early.

### 7.3 Resource Risk Dependencies

| Risk | Blocking Work | Mitigation |
|------|---------------|------------|
| Key Person Unavailable | Specialized work | Cross-training |
| Skill Gap | New technology adoption | Training before sprint |
| Team Turnover | All work | Documentation, pair programming |

---

## 8. Dependency Prioritization Matrix

### 8.1 Priority Scoring

| Priority | Score | Criteria |
|----------|-------|----------|
| P0 - Critical | 10 | On critical path, no workaround |
| P1 - High | 8 | On critical path, workaround exists |
| P2 - Medium | 5 | Not on critical path, affects quality |
| P3 - Low | 3 | Not on critical path, nice to have |
| P4 - Optional | 1 | Can be deferred |

### 8.2 Dependency Priority Matrix

| Dependency | Type | Priority | Impact | Mitigation |
|------------|------|----------|--------|------------|
| Maven Setup → All Work | Mandatory | P0 | Total block | Complete first |
| Security Fixes → Features | Mandatory | P0 | Security risk | No shortcuts |
| Java 11 → Java 17 | Mandatory | P0 | Platform block | Sequential upgrade |
| Java 17 → Spring Boot | Mandatory | P0 | Framework block | Cannot skip |
| Spring Boot → JPA | Mandatory | P0 | Data layer block | Sequential |
| JPA → Services | Mandatory | P0 | Business logic block | Sequential |
| Services → Controllers | Mandatory | P0 | API block | Sequential |
| Controllers → UI | Mandatory | P1 | UI block | API mocking possible |
| UI → Containers | Discretionary | P2 | Deployment delay | Can containerize partial |
| Containers → K8s | Discretionary | P3 | Orchestration delay | Docker-only option |
| Monitoring → Release | Discretionary | P2 | Observability gap | Basic monitoring first |

---

## 9. Parallel Work Opportunities

### 9.1 Parallel Tracks

Despite the sequential critical path, some work can proceed in parallel:

```
PARALLEL WORK TRACKS
====================

Track 1: Critical Path (Sequential)
S0 → S1 → S2 → S3 → S4 → S5 → S6 → S7 → S8 → S9 → S10 → S11 → S12

Track 2: Documentation (Parallel)
[────────────────────────────────────────────────────────────────────>
 - API documentation
 - User guides
 - Runbooks
 - Architecture diagrams

Track 3: Test Automation (Parallel)
     [──────────────────────────────────────────────────────────────>
      - Test framework setup
      - Test data preparation
      - Performance test scripts
      - Security test scripts

Track 4: Infrastructure Preparation (Parallel)
                              [─────────────────────────────────────>
                               - Docker image optimization
                               - K8s manifest preparation
                               - Monitoring dashboard design
                               - Logging configuration

Track 5: Training (Parallel)
[────────────────────────────────────────────────────────────────────>
 - Java 11/17/21 training
 - Spring Boot training
 - Security training
 - DevOps training
```

### 9.2 Parallel Work Items by Sprint

| Sprint | Critical Path Work | Parallel Work |
|--------|-------------------|---------------|
| S0 | Maven, CI/CD setup | Documentation templates |
| S1 | SQL injection, password hashing | Security training |
| S2 | Session management | Test automation framework |
| S3 | Input validation | Java 11/17 training |
| S4 | Java 11 migration | Spring Boot training |
| S5 | Java 17 migration | JPA training |
| S6 | Java 21, Spring Boot foundation | Docker preparation |
| S7 | Domain layer | K8s manifest drafts |
| S8 | Service layer | Monitoring design |
| S9 | Controller layer | UI mockups |
| S10 | UI modernization | Infrastructure testing |
| S11 | Infrastructure | Release documentation |
| S12 | Final testing | Runbook finalization |

---

## 10. Dependency Risk Mitigation

### 10.1 Mitigation Strategies

| Risk | Strategy | Action |
|------|----------|--------|
| Sprint 0 delay | Fast-track | Dedicate full team to foundation |
| Security sprint overrun | Buffer | Add 2-day buffer to Sprint 1 |
| Java migration issues | Incremental | Test each version thoroughly |
| Spring Boot learning curve | Training | Pre-sprint training sessions |
| Integration failures | Early testing | Continuous integration from Sprint 0 |
| Resource unavailability | Cross-training | Pair programming, documentation |

### 10.2 Contingency Plans

**If Sprint 0 is delayed:**
- Reduce scope to minimum viable build system
- Defer code quality tools to Sprint 2
- Focus on Maven and basic CI only

**If Security sprints are delayed:**
- Do not proceed with feature work
- Add resources to security work
- Consider security consultant

**If Java migration fails:**
- Rollback to previous Java version
- Investigate root cause
- Extend sprint if necessary

**If Spring Boot migration fails:**
- Keep legacy servlet architecture
- Implement security fixes in legacy code
- Defer Spring Boot to future phase

---

## 11. Dependency Tracking

### 11.1 Dependency Status Template

```
DEPENDENCY STATUS TRACKER
=========================

Sprint: [N]
Date: [Date]

| Dependency | Status | Blocker | Resolution | Owner |
|------------|--------|---------|------------|-------|
|            |        |         |            |       |

Status Values:
- GREEN: On track, no issues
- YELLOW: At risk, mitigation in progress
- RED: Blocked, escalation required
- COMPLETE: Dependency satisfied
```

### 11.2 Weekly Dependency Review

**Review Agenda:**
1. Review all RED dependencies
2. Review all YELLOW dependencies
3. Identify new dependencies
4. Update dependency status
5. Escalate blockers

**Attendees:** Tech Lead, Scrum Master, Product Owner

---

## 12. Appendices

### 12.1 Dependency Glossary

| Term | Definition |
|------|------------|
| Critical Path | Longest sequence of dependent tasks |
| Float/Slack | Time a task can be delayed without affecting project end date |
| Finish-to-Start (FS) | Predecessor must finish before successor starts |
| Start-to-Start (SS) | Tasks can start at the same time |
| Finish-to-Finish (FF) | Tasks must finish at the same time |
| Mandatory Dependency | Technically required sequence |
| Discretionary Dependency | Best practice sequence |
| External Dependency | Outside project control |
| Lead Time | Overlap between predecessor and successor |
| Lag Time | Delay between predecessor and successor |

### 12.2 Dependency Change Log

| Date | Change | Impact | Approved By |
|------|--------|--------|-------------|
| Jan 30, 2026 | Initial dependency analysis | Baseline | Project Manager |

---

## Document Control

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | January 30, 2026 | Project Team | Initial version |

---

*This Critical Path Dependencies document is a living document and will be updated as the project progresses. All changes must be reviewed by the Project Manager and approved by the Steering Committee.*

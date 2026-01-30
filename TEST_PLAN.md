# Test Plan

## Online Banking System - Java Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Project:** Online Banking System Java Upgrade  
**Test Manager:** Automated Testing Framework

---

## 1. Introduction

### 1.1 Purpose

This Test Plan defines the testing strategy, scope, approach, and schedule for validating the modernized Online Banking System. The plan covers all testing activities required to ensure the upgraded application meets functional, security, performance, and compatibility requirements.

### 1.2 Scope

**In Scope:**
- Unit testing of all Java classes
- Integration testing of database operations
- Security testing for OWASP Top 10 vulnerabilities
- Performance testing under load
- Compatibility testing across Java versions and servlet containers
- Regression testing of existing functionality
- API testing for servlet endpoints

**Out of Scope:**
- UI/UX testing (JSP files not modified)
- Mobile application testing
- Third-party integration testing
- Disaster recovery testing

### 1.3 References

| Document | Description |
|----------|-------------|
| UPGRADE_ASSESSMENT_REPORT.md | Current state and upgrade goals |
| VALIDATION_CRITERIA.md | Success criteria and acceptance tests |
| CODE_REVIEW_REPORT.md | Code quality assessment |
| MIGRATION_AUTOMATION_REPORT.md | Migration details |

---

## 2. Test Strategy

### 2.1 Testing Levels

```
┌─────────────────────────────────────────────────────────────┐
│                    Testing Pyramid                          │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│                    ┌─────────┐                              │
│                    │   E2E   │  5%                          │
│                    │  Tests  │                              │
│                 ┌──┴─────────┴──┐                           │
│                 │  Integration  │  25%                      │
│                 │    Tests      │                           │
│              ┌──┴───────────────┴──┐                        │
│              │     Unit Tests      │  70%                   │
│              │                     │                        │
│              └─────────────────────┘                        │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 Test Types

| Test Type | Purpose | Tools | Priority |
|-----------|---------|-------|----------|
| Unit Testing | Verify individual components | JUnit 5, Mockito | P0 |
| Integration Testing | Verify component interactions | Testcontainers, H2 | P0 |
| Security Testing | Verify security controls | OWASP ZAP, SQLMap | P0 |
| Performance Testing | Verify response times | JMeter, Gatling | P1 |
| Compatibility Testing | Verify cross-platform support | Multiple JDKs | P1 |
| Regression Testing | Verify existing functionality | Automated suite | P0 |
| Smoke Testing | Verify basic functionality | Manual/Automated | P0 |

### 2.3 Test Approach

**Shift-Left Testing:** Testing integrated early in development cycle with:
- Pre-commit hooks for unit tests
- CI pipeline for integration tests
- Automated security scanning on every build

**Risk-Based Testing:** Priority given to:
1. Security-critical functions (authentication, authorization)
2. Financial transactions (deposits, withdrawals)
3. Data integrity (account balances, transaction records)

---

## 3. Test Environment

### 3.1 Hardware Requirements

| Environment | CPU | Memory | Storage | Purpose |
|-------------|-----|--------|---------|---------|
| Development | 2 cores | 4 GB | 20 GB | Unit tests |
| Integration | 4 cores | 8 GB | 50 GB | Integration tests |
| Performance | 8 cores | 16 GB | 100 GB | Load tests |
| Staging | 4 cores | 8 GB | 50 GB | UAT |

### 3.2 Software Requirements

| Component | Version | Purpose |
|-----------|---------|---------|
| Java JDK | 17 LTS | Runtime |
| Maven | 3.9+ | Build tool |
| SQL Server | 2019+ | Database |
| Tomcat | 10.1+ | Servlet container |
| JUnit | 5.10.1 | Unit testing |
| Mockito | 5.8.0 | Mocking |
| Testcontainers | 1.19.3 | Integration testing |
| JMeter | 5.6.2 | Performance testing |

### 3.3 Test Data Requirements

| Data Set | Records | Purpose |
|----------|---------|---------|
| Users | 1,000 | Functional testing |
| Accounts | 2,500 | Transaction testing |
| Transactions | 50,000 | Performance testing |
| Edge Cases | 100 | Boundary testing |

---

## 4. Test Cases

### 4.1 Unit Test Cases

#### 4.1.1 PasswordUtils Tests

| TC-ID | Test Case | Input | Expected Output | Priority |
|-------|-----------|-------|-----------------|----------|
| TC-PW-001 | Hash valid password | "password123" | BCrypt hash starting with $2 | P0 |
| TC-PW-002 | Verify correct password | password + hash | true | P0 |
| TC-PW-003 | Verify incorrect password | wrong password + hash | false | P0 |
| TC-PW-004 | Hash null password | null | IllegalArgumentException | P0 |
| TC-PW-005 | Hash empty password | "" | IllegalArgumentException | P0 |
| TC-PW-006 | Verify null password | null + hash | false | P1 |
| TC-PW-007 | Verify null hash | password + null | false | P1 |
| TC-PW-008 | Detect BCrypt hash | BCrypt hash | true | P1 |
| TC-PW-009 | Detect plaintext | "plaintext" | false | P1 |
| TC-PW-010 | Detect null in isBCryptHash | null | false | P2 |
| TC-PW-011 | Detect short string | "abc" | false | P2 |

#### 4.1.2 InputValidator Tests

| TC-ID | Test Case | Input | Expected Output | Priority |
|-------|-----------|-------|-----------------|----------|
| TC-IV-001 | Valid username | "john_doe123" | true | P0 |
| TC-IV-002 | Invalid username - null | null | false | P0 |
| TC-IV-003 | Invalid username - empty | "" | false | P0 |
| TC-IV-004 | Invalid username - too short | "ab" | false | P0 |
| TC-IV-005 | Invalid username - special chars | "user@domain" | false | P0 |
| TC-IV-006 | Valid password | "password123" | true | P0 |
| TC-IV-007 | Invalid password - null | null | false | P0 |
| TC-IV-008 | Invalid password - too short | "short" | false | P0 |
| TC-IV-009 | Valid account number | "12345" | true | P0 |
| TC-IV-010 | Invalid account number - special chars | "acc-001" | false | P0 |
| TC-IV-011 | Valid name | "John Doe" | true | P1 |
| TC-IV-012 | Valid name with apostrophe | "Mary O'Brien" | true | P1 |
| TC-IV-013 | Invalid name - numbers | "John123" | false | P1 |
| TC-IV-014 | Valid amount | 100.0f | true | P0 |
| TC-IV-015 | Invalid amount - zero | 0 | false | P0 |
| TC-IV-016 | Invalid amount - negative | -100.0f | false | P0 |
| TC-IV-017 | Invalid amount - too large | 2000000000.0f | false | P1 |
| TC-IV-018 | Parse valid amount | "100.0" | 100.0f | P1 |
| TC-IV-019 | Parse invalid amount | "abc" | -1 | P1 |
| TC-IV-020 | Sanitize input | "  test  " | "test" | P1 |

#### 4.1.3 Account Tests

| TC-ID | Test Case | Input | Expected Output | Priority |
|-------|-----------|-------|-----------------|----------|
| TC-AC-001 | Sign up with valid data | valid credentials | true | P0 |
| TC-AC-002 | Sign up with duplicate username | existing username | false | P0 |
| TC-AC-003 | Sign up with mismatched passwords | password != confirm | false | P0 |
| TC-AC-004 | Sign up with SQL injection | "' OR '1'='1" | false | P0 |
| TC-AC-005 | Sign in with valid credentials | valid user/pass | customer name | P0 |
| TC-AC-006 | Sign in with invalid password | wrong password | null | P0 |
| TC-AC-007 | Sign in with nonexistent user | unknown user | null | P0 |
| TC-AC-008 | Sign in with SQL injection | "admin'--" | null | P0 |
| TC-AC-009 | Change password - valid | new password | true | P1 |
| TC-AC-010 | Change password - empty | "" | false | P1 |
| TC-AC-011 | Legacy password migration | plaintext in DB | BCrypt after signin | P0 |

#### 4.1.4 CheckingAccount Tests

| TC-ID | Test Case | Input | Expected Output | Priority |
|-------|-----------|-------|-----------------|----------|
| TC-CA-001 | Open account | valid data | account number | P0 |
| TC-CA-002 | Deposit valid amount | 100.0 | updated balance | P0 |
| TC-CA-003 | Deposit zero amount | 0 | false | P0 |
| TC-CA-004 | Deposit negative amount | -100.0 | false | P0 |
| TC-CA-005 | Withdraw valid amount | 50.0 (balance > 50) | updated balance | P0 |
| TC-CA-006 | Withdraw exceeds balance | 1000.0 (balance < 1000) | false | P0 |
| TC-CA-007 | Get balance | valid account | current balance | P0 |
| TC-CA-008 | Get balance - invalid account | nonexistent | null | P1 |
| TC-CA-009 | SQL injection in deposit | "'; DROP TABLE--" | false | P0 |

#### 4.1.5 SavingAccount Tests

| TC-ID | Test Case | Input | Expected Output | Priority |
|-------|-----------|-------|-----------------|----------|
| TC-SA-001 | Open account | valid data | account number | P0 |
| TC-SA-002 | Deposit valid amount | 100.0 | updated balance | P0 |
| TC-SA-003 | Withdraw valid amount | 50.0 | updated balance | P0 |
| TC-SA-004 | Withdraw exceeds balance | overdraft | false | P0 |
| TC-SA-005 | Get balance | valid account | current balance | P0 |

#### 4.1.6 Transaction Tests

| TC-ID | Test Case | Input | Expected Output | Priority |
|-------|-----------|-------|-----------------|----------|
| TC-TR-001 | Record transaction | valid data | transaction number | P0 |
| TC-TR-002 | Search by transaction number | valid number | transaction details | P0 |
| TC-TR-003 | Search nonexistent transaction | invalid number | empty list | P1 |
| TC-TR-004 | Transaction date format | current date | yyyy-MM-dd format | P1 |
| TC-TR-005 | Transaction time format | current time | HH:mm:ss format | P1 |

### 4.2 Integration Test Cases

#### 4.2.1 Database Integration

| TC-ID | Test Case | Description | Priority |
|-------|-----------|-------------|----------|
| TC-DB-001 | Connection establishment | Verify DB connection opens | P0 |
| TC-DB-002 | Connection pooling | Verify connections are reused | P1 |
| TC-DB-003 | Transaction rollback | Verify rollback on error | P0 |
| TC-DB-004 | Concurrent connections | Verify 10 concurrent connections | P1 |
| TC-DB-005 | Connection timeout | Verify timeout handling | P2 |

#### 4.2.2 Servlet Integration

| TC-ID | Test Case | Description | Priority |
|-------|-----------|-------------|----------|
| TC-SV-001 | Login flow | POST /login with valid credentials | P0 |
| TC-SV-002 | Login failure | POST /login with invalid credentials | P0 |
| TC-SV-003 | Session creation | Verify session created on login | P0 |
| TC-SV-004 | Session timeout | Verify session expires after 30 min | P1 |
| TC-SV-005 | Logout flow | POST /logout invalidates session | P0 |
| TC-SV-006 | Sign up flow | POST /signup creates account | P0 |
| TC-SV-007 | Sign up validation | POST /signup with invalid data | P0 |

### 4.3 Security Test Cases

| TC-ID | Test Case | Attack Vector | Expected Result | Priority |
|-------|-----------|---------------|-----------------|----------|
| TC-SEC-001 | SQL injection - login | ' OR '1'='1 | Rejected | P0 |
| TC-SEC-002 | SQL injection - signup | '; DROP TABLE-- | Rejected | P0 |
| TC-SEC-003 | SQL injection - deposit | UNION SELECT | Rejected | P0 |
| TC-SEC-004 | Password brute force | 1000 attempts | Rate limited | P1 |
| TC-SEC-005 | Session fixation | Pre-set session ID | New session created | P0 |
| TC-SEC-006 | Session hijacking | Stolen session cookie | Requires re-auth | P1 |
| TC-SEC-007 | XSS in username | <script>alert(1)</script> | Sanitized | P0 |
| TC-SEC-008 | CSRF attack | Cross-site form submission | Rejected | P1 |
| TC-SEC-009 | Password in logs | Login attempt | Password not logged | P0 |
| TC-SEC-010 | Credential exposure | URL parameters | No credentials in URL | P0 |

### 4.4 Performance Test Cases

| TC-ID | Test Case | Load | Target | Priority |
|-------|-----------|------|--------|----------|
| TC-PERF-001 | Login response time | 1 user | < 500ms | P0 |
| TC-PERF-002 | Login under load | 100 concurrent | < 2s avg | P1 |
| TC-PERF-003 | Deposit response time | 1 user | < 300ms | P0 |
| TC-PERF-004 | Transaction throughput | 100 concurrent | > 50 TPS | P1 |
| TC-PERF-005 | Memory usage | 1000 sessions | < 512 MB | P1 |
| TC-PERF-006 | Connection pool stress | 200 concurrent | No failures | P1 |
| TC-PERF-007 | BCrypt hashing time | 1 hash | < 500ms | P0 |
| TC-PERF-008 | Database query time | Complex query | < 100ms | P1 |

---

## 5. Test Schedule

### 5.1 Test Phases

| Phase | Duration | Start | End | Activities |
|-------|----------|-------|-----|------------|
| Phase 1: Unit Testing | 1 week | Week 1 | Week 1 | Unit tests, code coverage |
| Phase 2: Integration Testing | 1 week | Week 2 | Week 2 | DB integration, servlet tests |
| Phase 3: Security Testing | 1 week | Week 3 | Week 3 | Penetration testing, vulnerability scan |
| Phase 4: Performance Testing | 1 week | Week 4 | Week 4 | Load testing, stress testing |
| Phase 5: UAT | 1 week | Week 5 | Week 5 | User acceptance testing |
| Phase 6: Regression | Ongoing | Week 1 | Week 5 | Continuous regression |

### 5.2 Milestones

| Milestone | Date | Criteria |
|-----------|------|----------|
| M1: Unit Test Complete | Week 1 | 70% code coverage |
| M2: Integration Test Complete | Week 2 | All integration tests pass |
| M3: Security Test Complete | Week 3 | No critical vulnerabilities |
| M4: Performance Test Complete | Week 4 | All performance targets met |
| M5: UAT Sign-off | Week 5 | Business approval |
| M6: Go-Live Ready | Week 5 | All tests pass |

---

## 6. Test Deliverables

### 6.1 Documents

| Deliverable | Description | Owner |
|-------------|-------------|-------|
| Test Plan | This document | Test Lead |
| Test Cases | Detailed test cases | Test Team |
| Test Scripts | Automated test scripts | Automation Team |
| Test Data | Test data sets | Test Team |
| Test Results | Execution results | Test Team |
| Defect Reports | Bug reports | Test Team |
| Test Summary | Final test report | Test Lead |

### 6.2 Metrics

| Metric | Target | Measurement |
|--------|--------|-------------|
| Test Coverage | 70% | JaCoCo report |
| Test Pass Rate | 95% | JUnit results |
| Defect Density | < 1 per KLOC | Defects / Lines of Code |
| Critical Defects | 0 | Severity tracking |
| Test Execution | 100% | Tests run / Tests planned |

---

## 7. Entry and Exit Criteria

### 7.1 Entry Criteria

| Phase | Entry Criteria |
|-------|----------------|
| Unit Testing | Code compiles, development complete |
| Integration Testing | Unit tests pass (>90%), test environment ready |
| Security Testing | Integration tests pass, security tools configured |
| Performance Testing | Functional tests pass, performance environment ready |
| UAT | All other testing complete, staging environment ready |

### 7.2 Exit Criteria

| Phase | Exit Criteria |
|-------|---------------|
| Unit Testing | 70% coverage, 100% pass rate |
| Integration Testing | 100% pass rate, no critical defects |
| Security Testing | No critical/high vulnerabilities |
| Performance Testing | All performance targets met |
| UAT | Business sign-off obtained |

---

## 8. Defect Management

### 8.1 Defect Severity

| Severity | Description | Resolution Time |
|----------|-------------|-----------------|
| Critical | System crash, data loss, security breach | 4 hours |
| High | Major feature broken, no workaround | 24 hours |
| Medium | Feature partially broken, workaround exists | 72 hours |
| Low | Minor issue, cosmetic | Next release |

### 8.2 Defect Workflow

```
┌─────────┐    ┌──────────┐    ┌────────────┐    ┌──────────┐
│   New   │───>│ Assigned │───>│ In Progress│───>│  Fixed   │
└─────────┘    └──────────┘    └────────────┘    └──────────┘
                                                       │
                                                       v
┌─────────┐    ┌──────────┐    ┌────────────┐    ┌──────────┐
│ Closed  │<───│ Verified │<───│  Retest    │<───│          │
└─────────┘    └──────────┘    └────────────┘    └──────────┘
```

---

## 9. Risk and Mitigation

### 9.1 Testing Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Test environment unavailable | High | Medium | Maintain backup environment |
| Test data corruption | High | Low | Regular data backups |
| Resource unavailability | Medium | Medium | Cross-train team members |
| Tool license expiry | Medium | Low | Track license renewals |
| Scope creep | Medium | Medium | Change control process |

### 9.2 Contingency Plans

| Scenario | Contingency |
|----------|-------------|
| Critical defect found in UAT | Extend UAT, defer go-live |
| Performance targets not met | Optimize code, scale infrastructure |
| Security vulnerability found | Immediate patch, re-test |
| Test environment failure | Use backup environment |

---

## 10. Approval

| Role | Name | Signature | Date |
|------|------|-----------|------|
| Test Lead | | | |
| Development Lead | | | |
| Project Manager | | | |
| Business Owner | | | |

---

## Appendix A: Test Tools

| Tool | Version | Purpose | License |
|------|---------|---------|---------|
| JUnit 5 | 5.10.1 | Unit testing | EPL 2.0 |
| Mockito | 5.8.0 | Mocking | MIT |
| JaCoCo | 0.8.11 | Code coverage | EPL 2.0 |
| Testcontainers | 1.19.3 | Integration testing | MIT |
| JMeter | 5.6.2 | Performance testing | Apache 2.0 |
| OWASP ZAP | 2.14.0 | Security testing | Apache 2.0 |
| SQLMap | 1.7 | SQL injection testing | GPL |

---

## Appendix B: Test Environment Setup

```bash
# Install Java 17
sudo apt install openjdk-17-jdk

# Install Maven
sudo apt install maven

# Install Docker (for Testcontainers)
sudo apt install docker.io

# Clone repository
git clone https://github.com/Cognition-Partner-Workshops/Online-Banking-System-using-Java.git

# Run unit tests
mvn test

# Run with coverage
mvn verify

# View coverage report
open target/site/jacoco/index.html
```

---

**Document Control:**
- Version: 1.0
- Created: January 30, 2026
- Last Updated: January 30, 2026
- Next Review: After Phase 1 completion

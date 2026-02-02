# Incident Reports

## Online Banking System - Java Modernization Project

**Project:** Online Banking System Java Upgrade  
**Document Version:** 1.0  
**Date:** February 2, 2026

---

## Overview

This document provides incident report templates and records for the Online Banking System. It includes incident classification, response procedures, post-incident analysis, and historical incident records from the modernization project.

---

## Incident Classification

### Severity Levels

| Level | Name | Description | Response Time | Resolution Time |
|-------|------|-------------|---------------|-----------------|
| SEV-1 | Critical | Complete system outage, data breach, financial loss | 15 minutes | 1 hour |
| SEV-2 | High | Major feature unavailable, significant performance degradation | 30 minutes | 4 hours |
| SEV-3 | Medium | Minor feature unavailable, moderate performance impact | 2 hours | 24 hours |
| SEV-4 | Low | Cosmetic issues, minor inconvenience | 24 hours | 1 week |

### Incident Categories

| Category | Examples |
|----------|----------|
| Security | Data breach, unauthorized access, SQL injection attempt |
| Availability | System outage, service unavailable, database down |
| Performance | Slow response times, high latency, resource exhaustion |
| Data | Data corruption, data loss, incorrect calculations |
| Integration | Third-party service failure, API errors |
| Infrastructure | Server failure, network issues, disk full |

---

## Incident Response Procedure

### Phase 1: Detection & Triage (0-15 minutes)

1. **Alert Received**
   - Automated monitoring alert
   - User report
   - Internal discovery

2. **Initial Assessment**
   - Identify affected systems
   - Determine severity level
   - Assign incident commander

3. **Communication**
   - Create incident channel
   - Notify stakeholders
   - Update status page

### Phase 2: Investigation (15-60 minutes)

1. **Gather Information**
   - Review logs and metrics
   - Identify timeline of events
   - Determine root cause hypothesis

2. **Impact Assessment**
   - Number of affected users
   - Business impact
   - Data integrity status

### Phase 3: Resolution (Ongoing)

1. **Implement Fix**
   - Apply immediate mitigation
   - Deploy permanent fix
   - Verify resolution

2. **Recovery**
   - Restore normal operations
   - Verify data integrity
   - Monitor for recurrence

### Phase 4: Post-Incident (Within 48 hours)

1. **Post-Mortem**
   - Document timeline
   - Identify root cause
   - Define action items

2. **Follow-Up**
   - Implement preventive measures
   - Update runbooks
   - Share learnings

---

## Incident Report Template

```
================================================================================
INCIDENT REPORT
================================================================================

Incident ID:        INC-YYYY-NNNN
Title:              [Brief description]
Severity:           SEV-[1-4]
Status:             [Open | Investigating | Resolved | Closed]

--------------------------------------------------------------------------------
TIMELINE
--------------------------------------------------------------------------------
Detected:           YYYY-MM-DD HH:MM UTC
Acknowledged:       YYYY-MM-DD HH:MM UTC
Mitigated:          YYYY-MM-DD HH:MM UTC
Resolved:           YYYY-MM-DD HH:MM UTC
Duration:           X hours Y minutes

--------------------------------------------------------------------------------
IMPACT
--------------------------------------------------------------------------------
Affected Systems:   [List of systems]
Affected Users:     [Number or percentage]
Business Impact:    [Description]
Data Impact:        [None | Partial | Complete]

--------------------------------------------------------------------------------
SUMMARY
--------------------------------------------------------------------------------
[Brief description of what happened]

--------------------------------------------------------------------------------
ROOT CAUSE
--------------------------------------------------------------------------------
[Detailed explanation of why the incident occurred]

--------------------------------------------------------------------------------
RESOLUTION
--------------------------------------------------------------------------------
[Steps taken to resolve the incident]

--------------------------------------------------------------------------------
ACTION ITEMS
--------------------------------------------------------------------------------
[ ] Action item 1 - Owner - Due date
[ ] Action item 2 - Owner - Due date
[ ] Action item 3 - Owner - Due date

--------------------------------------------------------------------------------
LESSONS LEARNED
--------------------------------------------------------------------------------
[What we learned from this incident]

--------------------------------------------------------------------------------
APPROVALS
--------------------------------------------------------------------------------
Incident Commander: _________________ Date: _________
Engineering Lead:   _________________ Date: _________
Security Lead:      _________________ Date: _________
================================================================================
```

---

## Historical Incident Records

### INC-2026-001: SQL Injection Vulnerability Discovery

```
================================================================================
INCIDENT REPORT
================================================================================

Incident ID:        INC-2026-001
Title:              SQL Injection Vulnerability in Login Function
Severity:           SEV-1 (Critical)
Status:             Closed

--------------------------------------------------------------------------------
TIMELINE
--------------------------------------------------------------------------------
Detected:           2026-01-15 09:00 UTC (Security Assessment)
Acknowledged:       2026-01-15 09:15 UTC
Mitigated:          2026-01-15 14:00 UTC (Temporary WAF rules)
Resolved:           2026-01-30 16:00 UTC (PreparedStatement implementation)
Duration:           15 days (full remediation)

--------------------------------------------------------------------------------
IMPACT
--------------------------------------------------------------------------------
Affected Systems:   Account.java, CheckingAccount.java, SavingAccount.java,
                    Transaction.java, EnquireTransaction.java, LoginServlet.java
Affected Users:     All users (potential)
Business Impact:    Critical - Full database access possible
Data Impact:        Potential complete data breach

--------------------------------------------------------------------------------
SUMMARY
--------------------------------------------------------------------------------
During the Java modernization security assessment, critical SQL injection 
vulnerabilities were discovered in all database query operations. The legacy 
code used string concatenation to build SQL queries, allowing attackers to 
inject malicious SQL code through user inputs.

Example vulnerable code:
String query = "SELECT * FROM Account WHERE username='" + username + "'";

An attacker could bypass authentication using: admin' OR '1'='1

--------------------------------------------------------------------------------
ROOT CAUSE
--------------------------------------------------------------------------------
1. Original code written without security awareness
2. No code review process in place
3. Educational project focus on functionality over security
4. Lack of input validation
5. No security testing in development process

--------------------------------------------------------------------------------
RESOLUTION
--------------------------------------------------------------------------------
1. Immediate: Deployed WAF rules to block common SQL injection patterns
2. Short-term: Implemented PreparedStatement for all 24 SQL queries
3. Long-term: Added InputValidator utility for defense in depth
4. Verification: Conducted penetration testing to confirm fix

Code fix example:
String query = "SELECT * FROM Account WHERE username = ?";
try (PreparedStatement pstmt = conn.prepareStatement(query)) {
    pstmt.setString(1, username);
    // Execute query
}

--------------------------------------------------------------------------------
ACTION ITEMS
--------------------------------------------------------------------------------
[x] Replace all string concatenation with PreparedStatement - Dev Team - Done
[x] Add input validation utility - Dev Team - Done
[x] Conduct security penetration test - Security Team - Done
[x] Update security training materials - Security Team - Done
[x] Add SQL injection tests to CI pipeline - DevOps - Done

--------------------------------------------------------------------------------
LESSONS LEARNED
--------------------------------------------------------------------------------
1. Security must be built in from the start, not added later
2. All SQL queries must use parameterized queries without exception
3. Regular security assessments are essential
4. Input validation provides defense in depth
5. Legacy code requires thorough security review before modernization

--------------------------------------------------------------------------------
APPROVALS
--------------------------------------------------------------------------------
Incident Commander: [Name]              Date: 2026-01-30
Engineering Lead:   [Name]              Date: 2026-01-30
Security Lead:      [Name]              Date: 2026-01-30
================================================================================
```

---

### INC-2026-002: Plaintext Password Storage

```
================================================================================
INCIDENT REPORT
================================================================================

Incident ID:        INC-2026-002
Title:              Passwords Stored in Plaintext in Database
Severity:           SEV-1 (Critical)
Status:             Closed

--------------------------------------------------------------------------------
TIMELINE
--------------------------------------------------------------------------------
Detected:           2026-01-15 10:30 UTC (Security Assessment)
Acknowledged:       2026-01-15 10:45 UTC
Mitigated:          2026-01-30 12:00 UTC (BCrypt implementation)
Resolved:           2026-01-30 16:00 UTC (Migration complete)
Duration:           15 days

--------------------------------------------------------------------------------
IMPACT
--------------------------------------------------------------------------------
Affected Systems:   Account.java, database password column
Affected Users:     All registered users
Business Impact:    Critical - All user credentials exposed
Data Impact:        Complete credential exposure in case of breach

--------------------------------------------------------------------------------
SUMMARY
--------------------------------------------------------------------------------
Security assessment revealed that user passwords were stored in plaintext in 
the database. Any database breach would expose all user credentials, and 
database administrators had direct access to user passwords.

--------------------------------------------------------------------------------
ROOT CAUSE
--------------------------------------------------------------------------------
1. Lack of security knowledge in original development
2. No security requirements defined
3. Educational project shortcuts
4. No compliance requirements enforced

--------------------------------------------------------------------------------
RESOLUTION
--------------------------------------------------------------------------------
1. Implemented BCrypt password hashing with cost factor 12
2. Created PasswordUtils utility class
3. Implemented automatic legacy password migration on first login
4. Updated signup to hash passwords before storage

Migration approach:
- New passwords: Hashed with BCrypt on registration
- Existing passwords: Migrated to BCrypt on next successful login
- Hash detection: Check for $2a$ prefix to identify BCrypt hashes

--------------------------------------------------------------------------------
ACTION ITEMS
--------------------------------------------------------------------------------
[x] Implement BCrypt hashing - Dev Team - Done
[x] Create password migration logic - Dev Team - Done
[x] Update password verification - Dev Team - Done
[x] Monitor migration progress - Ops Team - Ongoing
[ ] Force password reset for remaining legacy accounts - Security - Week 4

--------------------------------------------------------------------------------
LESSONS LEARNED
--------------------------------------------------------------------------------
1. Never store passwords in plaintext
2. Use industry-standard hashing algorithms (BCrypt, Argon2)
3. Plan for credential migration in legacy systems
4. Regular security audits catch critical issues

--------------------------------------------------------------------------------
APPROVALS
--------------------------------------------------------------------------------
Incident Commander: [Name]              Date: 2026-01-30
Engineering Lead:   [Name]              Date: 2026-01-30
Security Lead:      [Name]              Date: 2026-01-30
================================================================================
```

---

### INC-2026-003: Credentials Exposed in URL Parameters

```
================================================================================
INCIDENT REPORT
================================================================================

Incident ID:        INC-2026-003
Title:              User Credentials Passed in URL Parameters
Severity:           SEV-2 (High)
Status:             Closed

--------------------------------------------------------------------------------
TIMELINE
--------------------------------------------------------------------------------
Detected:           2026-01-15 11:00 UTC (Security Assessment)
Acknowledged:       2026-01-15 11:15 UTC
Mitigated:          2026-01-30 14:00 UTC (Session management)
Resolved:           2026-01-30 16:00 UTC
Duration:           15 days

--------------------------------------------------------------------------------
IMPACT
--------------------------------------------------------------------------------
Affected Systems:   LoginServlet.java, all JSP pages
Affected Users:     All users
Business Impact:    High - Credentials in browser history and logs
Data Impact:        Credential exposure through multiple vectors

--------------------------------------------------------------------------------
SUMMARY
--------------------------------------------------------------------------------
After successful login, the application redirected users with credentials in 
URL parameters:

response.sendRedirect("AccountOverview.jsp?username=" + username + 
                      "&password=" + password);

This exposed credentials in:
- Browser history
- Browser bookmarks
- Server access logs
- Proxy logs
- Referrer headers to third-party sites

--------------------------------------------------------------------------------
ROOT CAUSE
--------------------------------------------------------------------------------
1. Misunderstanding of web security principles
2. No knowledge of HTTP session management
3. Convenience over security in original design

--------------------------------------------------------------------------------
RESOLUTION
--------------------------------------------------------------------------------
1. Implemented HTTP session-based authentication
2. Added session fixation protection
3. Configured session timeout (30 minutes)
4. Removed all credential URL parameters

New implementation:
HttpSession oldSession = request.getSession(false);
if (oldSession != null) {
    oldSession.invalidate(); // Prevent session fixation
}
HttpSession session = request.getSession(true);
session.setAttribute("username", username);
session.setMaxInactiveInterval(30 * 60);
response.sendRedirect("AccountOverview.jsp");

--------------------------------------------------------------------------------
ACTION ITEMS
--------------------------------------------------------------------------------
[x] Implement HTTP session management - Dev Team - Done
[x] Add session fixation protection - Dev Team - Done
[x] Configure session timeout - Dev Team - Done
[x] Remove URL parameter credentials - Dev Team - Done
[x] Clear server logs containing credentials - Ops Team - Done

--------------------------------------------------------------------------------
LESSONS LEARNED
--------------------------------------------------------------------------------
1. Never pass sensitive data in URLs
2. Use HTTP sessions for authentication state
3. Implement session fixation protection
4. Review all redirect patterns for security issues

--------------------------------------------------------------------------------
APPROVALS
--------------------------------------------------------------------------------
Incident Commander: [Name]              Date: 2026-01-30
Engineering Lead:   [Name]              Date: 2026-01-30
Security Lead:      [Name]              Date: 2026-01-30
================================================================================
```

---

### INC-2026-004: Hardcoded Database Credentials

```
================================================================================
INCIDENT REPORT
================================================================================

Incident ID:        INC-2026-004
Title:              Database Credentials Hardcoded in Source Code
Severity:           SEV-2 (High)
Status:             Closed

--------------------------------------------------------------------------------
TIMELINE
--------------------------------------------------------------------------------
Detected:           2026-01-15 14:00 UTC (Code Review)
Acknowledged:       2026-01-15 14:15 UTC
Mitigated:          2026-01-30 10:00 UTC (Environment variables)
Resolved:           2026-01-30 10:30 UTC
Duration:           15 days

--------------------------------------------------------------------------------
IMPACT
--------------------------------------------------------------------------------
Affected Systems:   DBConnection.java
Affected Users:     N/A (infrastructure issue)
Business Impact:    High - Database credentials in version control
Data Impact:        Potential unauthorized database access

--------------------------------------------------------------------------------
SUMMARY
--------------------------------------------------------------------------------
Database connection credentials were hardcoded in DBConnection.java:

private static final String URL = "jdbc:sqlserver://localhost:1433;...";
private static final String USER = "sa";
private static final String PASSWORD = "password123";

This exposed credentials in:
- Source code repository
- All developer machines
- Build artifacts
- Backup systems

--------------------------------------------------------------------------------
ROOT CAUSE
--------------------------------------------------------------------------------
1. Development convenience prioritized over security
2. No secrets management process
3. Lack of environment-specific configuration

--------------------------------------------------------------------------------
RESOLUTION
--------------------------------------------------------------------------------
1. Moved credentials to environment variables
2. Added validation for required environment variables
3. Documented required configuration

New implementation:
private static final String URL = System.getenv("DB_URL");
private static final String USER = System.getenv("DB_USERNAME");
private static final String PASSWORD = System.getenv("DB_PASSWORD");

--------------------------------------------------------------------------------
ACTION ITEMS
--------------------------------------------------------------------------------
[x] Move credentials to environment variables - Dev Team - Done
[x] Document environment configuration - Dev Team - Done
[x] Rotate database credentials - DBA Team - Done
[x] Scan repository history for credentials - Security Team - Done
[ ] Implement secrets management (Vault) - DevOps - Sprint 3

--------------------------------------------------------------------------------
LESSONS LEARNED
--------------------------------------------------------------------------------
1. Never hardcode credentials in source code
2. Use environment variables or secrets management
3. Scan repositories for accidentally committed secrets
4. Rotate credentials after exposure

--------------------------------------------------------------------------------
APPROVALS
--------------------------------------------------------------------------------
Incident Commander: [Name]              Date: 2026-01-30
Engineering Lead:   [Name]              Date: 2026-01-30
Security Lead:      [Name]              Date: 2026-01-30
================================================================================
```

---

### INC-2026-005: Build Failure Due to Missing Dependencies

```
================================================================================
INCIDENT REPORT
================================================================================

Incident ID:        INC-2026-005
Title:              Build Failure - Missing Maven Dependencies
Severity:           SEV-3 (Medium)
Status:             Closed

--------------------------------------------------------------------------------
TIMELINE
--------------------------------------------------------------------------------
Detected:           2026-01-28 09:00 UTC (CI Pipeline)
Acknowledged:       2026-01-28 09:05 UTC
Mitigated:          2026-01-28 09:30 UTC
Resolved:           2026-01-28 09:30 UTC
Duration:           30 minutes

--------------------------------------------------------------------------------
IMPACT
--------------------------------------------------------------------------------
Affected Systems:   CI/CD Pipeline
Affected Users:     Development team
Business Impact:    Low - Development blocked temporarily
Data Impact:        None

--------------------------------------------------------------------------------
SUMMARY
--------------------------------------------------------------------------------
The CI build failed due to missing BCrypt dependency in pom.xml. The 
PasswordUtils class could not compile because the at.favre.lib:bcrypt 
dependency was not declared.

Error:
package at.favre.lib.crypto.bcrypt does not exist

--------------------------------------------------------------------------------
ROOT CAUSE
--------------------------------------------------------------------------------
1. Dependency added locally but not committed to pom.xml
2. No local build verification before commit
3. Missing pre-commit hook for build verification

--------------------------------------------------------------------------------
RESOLUTION
--------------------------------------------------------------------------------
1. Added missing dependency to pom.xml:
   <dependency>
       <groupId>at.favre.lib</groupId>
       <artifactId>bcrypt</artifactId>
       <version>0.10.2</version>
   </dependency>

2. Verified build locally before commit
3. Added pre-commit hook for build verification

--------------------------------------------------------------------------------
ACTION ITEMS
--------------------------------------------------------------------------------
[x] Add BCrypt dependency to pom.xml - Dev Team - Done
[x] Verify build locally - Dev Team - Done
[x] Add pre-commit build hook - DevOps - Done

--------------------------------------------------------------------------------
LESSONS LEARNED
--------------------------------------------------------------------------------
1. Always verify build locally before committing
2. Use pre-commit hooks to catch issues early
3. Document all dependencies in build configuration

--------------------------------------------------------------------------------
APPROVALS
--------------------------------------------------------------------------------
Incident Commander: [Name]              Date: 2026-01-28
Engineering Lead:   [Name]              Date: 2026-01-28
================================================================================
```

---

## Incident Metrics Summary

### Incidents by Severity

| Severity | Count | MTTR |
|----------|-------|------|
| SEV-1 | 2 | 15 days |
| SEV-2 | 2 | 15 days |
| SEV-3 | 1 | 30 minutes |
| SEV-4 | 0 | N/A |
| **Total** | **5** | - |

### Incidents by Category

| Category | Count | Percentage |
|----------|-------|------------|
| Security | 4 | 80% |
| Infrastructure | 1 | 20% |
| Availability | 0 | 0% |
| Performance | 0 | 0% |
| Data | 0 | 0% |

### Resolution Status

| Status | Count |
|--------|-------|
| Closed | 5 |
| Open | 0 |
| Investigating | 0 |

### Trend Analysis

```
Incidents Over Time:
Jan Week 1: ░░░░░░░░░░  0
Jan Week 2: ░░░░░░░░░░  0
Jan Week 3: ████████░░  4 (Security assessment)
Jan Week 4: ██░░░░░░░░  1 (Build issue)
Feb Week 1: ░░░░░░░░░░  0

All security incidents were discovered during planned assessment,
not from production exploitation.
```

---

## Runbook References

| Incident Type | Runbook |
|---------------|---------|
| Database Outage | RUNBOOK-DB-001 |
| Application Crash | RUNBOOK-APP-001 |
| Security Breach | RUNBOOK-SEC-001 |
| Performance Degradation | RUNBOOK-PERF-001 |
| Deployment Failure | RUNBOOK-DEPLOY-001 |

---

## Contact Information

### On-Call Rotation

| Role | Primary | Secondary |
|------|---------|-----------|
| Incident Commander | [Name] | [Name] |
| Engineering | [Name] | [Name] |
| Security | [Name] | [Name] |
| DBA | [Name] | [Name] |
| DevOps | [Name] | [Name] |

### Escalation Path

```
Level 1: On-call Engineer (15 min response)
    ↓
Level 2: Team Lead (30 min response)
    ↓
Level 3: Engineering Manager (1 hour response)
    ↓
Level 4: VP Engineering (2 hour response)
    ↓
Level 5: CTO (4 hour response)
```

---

**Document Control:**
- Version: 1.0
- Created: February 2, 2026
- Last Updated: February 2, 2026
- Next Review: Monthly or after each incident

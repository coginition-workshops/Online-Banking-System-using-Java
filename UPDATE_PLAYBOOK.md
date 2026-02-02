# Update Playbook

## Online Banking System - Java Modernization Project

**Project:** Online Banking System Java Upgrade  
**Document Version:** 1.0  
**Date:** February 2, 2026

---

## Overview

This playbook provides step-by-step procedures for updating, deploying, and maintaining the Online Banking System. It covers routine updates, emergency patches, version upgrades, and rollback procedures.

---

## Table of Contents

1. [Pre-Update Checklist](#1-pre-update-checklist)
2. [Routine Update Procedure](#2-routine-update-procedure)
3. [Security Patch Procedure](#3-security-patch-procedure)
4. [Major Version Upgrade](#4-major-version-upgrade)
5. [Database Update Procedure](#5-database-update-procedure)
6. [Rollback Procedures](#6-rollback-procedures)
7. [Post-Update Verification](#7-post-update-verification)
8. [Emergency Procedures](#8-emergency-procedures)
9. [Maintenance Windows](#9-maintenance-windows)
10. [Communication Templates](#10-communication-templates)

---

## 1. Pre-Update Checklist

### 1.1 Environment Verification

```
[ ] Verify current application version
    Command: cat pom.xml | grep "<version>"
    
[ ] Check current Java version
    Command: java -version
    Expected: openjdk version "17.x.x"
    
[ ] Verify database connectivity
    Command: Check application logs for "Database connection established"
    
[ ] Confirm backup status
    Command: Verify latest backup timestamp < 24 hours
    
[ ] Check disk space
    Command: df -h
    Required: > 20% free space
    
[ ] Verify monitoring is active
    Command: Check Grafana dashboard for active metrics
```

### 1.2 Change Approval

```
[ ] Change request approved (CR-XXXX)
[ ] Security review completed (if applicable)
[ ] QA sign-off obtained
[ ] Rollback plan documented
[ ] Communication sent to stakeholders
[ ] Maintenance window scheduled
```

### 1.3 Team Readiness

```
[ ] Primary engineer available
[ ] Secondary engineer on standby
[ ] DBA available (for database changes)
[ ] Security team notified (for security updates)
[ ] Support team briefed
```

---

## 2. Routine Update Procedure

### 2.1 Application Update (Non-Breaking Changes)

**Duration:** 15-30 minutes  
**Downtime:** None (rolling deployment)  
**Risk Level:** Low

#### Step 1: Prepare Update

```bash
# Clone repository and checkout release branch
git clone https://github.com/Cognition-Partner-Workshops/Online-Banking-System-using-Java.git
cd Online-Banking-System-using-Java
git checkout release/v2.x.x

# Verify changes
git log --oneline -10
git diff HEAD~1
```

#### Step 2: Build Application

```bash
# Clean and build
mvn clean package -DskipTests=false

# Verify build success
ls -la target/*.war

# Run security scan
mvn spotbugs:check
mvn checkstyle:check
```

#### Step 3: Deploy to Staging

```bash
# Copy to staging server
scp target/online-banking.war staging:/opt/tomcat/webapps/

# Restart staging Tomcat
ssh staging "sudo systemctl restart tomcat"

# Wait for startup
sleep 30

# Verify deployment
curl -s http://staging:8080/online-banking/health | grep "UP"
```

#### Step 4: Run Smoke Tests

```bash
# Execute smoke test suite
./scripts/smoke-tests.sh staging

# Expected output:
# [PASS] Login page accessible
# [PASS] Database connectivity OK
# [PASS] Session management working
# [PASS] All endpoints responding
```

#### Step 5: Deploy to Production

```bash
# Blue-Green Deployment
# Route traffic to blue environment
./scripts/switch-traffic.sh blue

# Deploy to green environment
scp target/online-banking.war green:/opt/tomcat/webapps/
ssh green "sudo systemctl restart tomcat"

# Verify green environment
curl -s http://green:8080/online-banking/health | grep "UP"

# Switch traffic to green
./scripts/switch-traffic.sh green

# Monitor for 15 minutes
./scripts/monitor-deployment.sh --duration 15m
```

#### Step 6: Post-Deployment Verification

```bash
# Run production smoke tests
./scripts/smoke-tests.sh production

# Check error rates
./scripts/check-error-rate.sh --threshold 1%

# Verify metrics
./scripts/verify-metrics.sh
```

---

## 3. Security Patch Procedure

### 3.1 Critical Security Patch

**Duration:** 30-60 minutes  
**Downtime:** Minimal (rolling deployment)  
**Risk Level:** Medium-High

#### Immediate Actions (0-15 minutes)

```bash
# 1. Assess vulnerability
# Review CVE details and affected components

# 2. Check if exploit is active
grep -r "suspicious_pattern" /var/log/tomcat/

# 3. Apply temporary mitigation (if available)
# Example: WAF rule to block attack pattern
./scripts/apply-waf-rule.sh CVE-XXXX-XXXX
```

#### Patch Application (15-45 minutes)

```bash
# 1. Get patched version
git fetch origin
git checkout security/CVE-XXXX-XXXX

# 2. Review security fix
git diff main..security/CVE-XXXX-XXXX

# 3. Build with security fix
mvn clean package -Psecurity

# 4. Run security tests
mvn verify -Psecurity-tests

# 5. Deploy immediately (skip staging for critical)
# Note: Only for SEV-1 security issues
./scripts/emergency-deploy.sh --skip-staging
```

#### Verification (45-60 minutes)

```bash
# 1. Verify patch applied
./scripts/verify-security-patch.sh CVE-XXXX-XXXX

# 2. Run penetration test
./scripts/security-scan.sh --quick

# 3. Monitor for attack attempts
tail -f /var/log/tomcat/security.log
```

### 3.2 Security Update Checklist

```
[ ] CVE identified and documented
[ ] Patch available and tested
[ ] Security team approved deployment
[ ] Temporary mitigation in place (if needed)
[ ] Patch deployed to all environments
[ ] Penetration test passed
[ ] Security advisory published (if public)
[ ] Incident report filed
```

---

## 4. Major Version Upgrade

### 4.1 Java Version Upgrade (e.g., 17 → 21)

**Duration:** 4-8 hours  
**Downtime:** 1-2 hours (planned maintenance)  
**Risk Level:** High

#### Phase 1: Preparation (Week -2)

```bash
# 1. Update pom.xml for new Java version
<properties>
    <java.version>21</java.version>
    <maven.compiler.source>21</maven.compiler.source>
    <maven.compiler.target>21</maven.compiler.target>
</properties>

# 2. Check for deprecated APIs
jdeprscan --release 21 target/classes

# 3. Run compatibility tests
mvn verify -Pjava21-compat
```

#### Phase 2: Staging Deployment (Week -1)

```bash
# 1. Install Java 21 on staging
ssh staging "sudo apt install openjdk-21-jdk"

# 2. Update JAVA_HOME
ssh staging "echo 'export JAVA_HOME=/usr/lib/jvm/java-21-openjdk' >> /etc/profile.d/java.sh"

# 3. Deploy to staging
./scripts/deploy.sh staging

# 4. Run full regression suite
./scripts/regression-tests.sh staging --full

# 5. Performance comparison
./scripts/performance-test.sh staging --compare-baseline
```

#### Phase 3: Production Deployment (Maintenance Window)

```bash
# T-60 minutes: Final preparation
[ ] Backup database
[ ] Notify users of maintenance
[ ] Prepare rollback scripts

# T-30 minutes: Begin maintenance
[ ] Enable maintenance mode
[ ] Stop application servers
[ ] Backup current deployment

# T-0: Upgrade
[ ] Install Java 21 on production servers
[ ] Update environment variables
[ ] Deploy new application version
[ ] Start application servers

# T+30 minutes: Verification
[ ] Run smoke tests
[ ] Verify database connectivity
[ ] Check error rates
[ ] Disable maintenance mode

# T+60 minutes: Monitoring
[ ] Monitor for 1 hour
[ ] Compare metrics to baseline
[ ] Confirm stable operation
```

### 4.2 Spring Boot Migration

**Duration:** 2-4 weeks (phased)  
**Downtime:** Minimal per phase  
**Risk Level:** High

#### Migration Phases

```
Phase 1: Core Infrastructure (Week 1)
- Add Spring Boot dependencies
- Configure application.properties
- Migrate DBConnection to Spring DataSource

Phase 2: Service Layer (Week 2)
- Convert Account to Spring Service
- Add Spring Security
- Migrate session management

Phase 3: Web Layer (Week 3)
- Convert Servlets to Controllers
- Migrate JSP to Thymeleaf
- Update routing

Phase 4: Testing & Cutover (Week 4)
- Full regression testing
- Performance testing
- Production deployment
```

---

## 5. Database Update Procedure

### 5.1 Schema Migration

**Duration:** 30-60 minutes  
**Downtime:** Varies (see below)  
**Risk Level:** Medium-High

#### Non-Breaking Schema Changes (No Downtime)

```sql
-- Adding nullable column
ALTER TABLE Account ADD COLUMN last_login DATETIME NULL;

-- Adding index
CREATE INDEX idx_account_username ON Account(username);

-- Procedure:
-- 1. Apply to replica first
-- 2. Verify replication
-- 3. Apply to primary
-- 4. Update application (if needed)
```

#### Breaking Schema Changes (Requires Downtime)

```sql
-- Renaming column (breaking)
-- Requires application update

-- Procedure:
-- 1. Enable maintenance mode
-- 2. Stop application
-- 3. Backup database
-- 4. Apply schema change
-- 5. Deploy updated application
-- 6. Verify data integrity
-- 7. Disable maintenance mode
```

### 5.2 Data Migration

```bash
# 1. Backup current data
mysqldump -u $DB_USER -p$DB_PASS OnlineBanking > backup_$(date +%Y%m%d).sql

# 2. Run migration script
mysql -u $DB_USER -p$DB_PASS OnlineBanking < migrations/v2.0.0.sql

# 3. Verify migration
./scripts/verify-migration.sh v2.0.0

# 4. Update application
./scripts/deploy.sh production
```

---

## 6. Rollback Procedures

### 6.1 Application Rollback

**Duration:** 5-15 minutes  
**Trigger:** Error rate > 5% or critical functionality broken

```bash
# Immediate rollback (Blue-Green)
./scripts/switch-traffic.sh blue  # Switch back to previous version

# Or manual rollback
ssh production "cp /opt/backup/online-banking-previous.war /opt/tomcat/webapps/online-banking.war"
ssh production "sudo systemctl restart tomcat"

# Verify rollback
curl -s http://production:8080/online-banking/health
./scripts/smoke-tests.sh production
```

### 6.2 Database Rollback

```bash
# 1. Stop application
ssh production "sudo systemctl stop tomcat"

# 2. Restore database
mysql -u $DB_USER -p$DB_PASS OnlineBanking < backup_YYYYMMDD.sql

# 3. Deploy previous application version
./scripts/deploy.sh production --version v1.x.x

# 4. Start application
ssh production "sudo systemctl start tomcat"

# 5. Verify
./scripts/smoke-tests.sh production
```

### 6.3 Rollback Decision Matrix

| Condition | Action | Timeout |
|-----------|--------|---------|
| Error rate > 10% | Immediate rollback | 5 minutes |
| Error rate > 5% | Investigate, rollback if not resolved | 15 minutes |
| Critical feature broken | Immediate rollback | 5 minutes |
| Performance degradation > 50% | Rollback | 30 minutes |
| Minor issues | Fix forward | N/A |

---

## 7. Post-Update Verification

### 7.1 Automated Verification Script

```bash
#!/bin/bash
# post-update-verification.sh

echo "=== Post-Update Verification ==="

# 1. Health Check
echo "Checking application health..."
HEALTH=$(curl -s http://localhost:8080/online-banking/health)
if [[ $HEALTH != *"UP"* ]]; then
    echo "[FAIL] Health check failed"
    exit 1
fi
echo "[PASS] Health check"

# 2. Database Connectivity
echo "Checking database connectivity..."
DB_STATUS=$(curl -s http://localhost:8080/online-banking/actuator/health/db)
if [[ $DB_STATUS != *"UP"* ]]; then
    echo "[FAIL] Database connectivity failed"
    exit 1
fi
echo "[PASS] Database connectivity"

# 3. Login Functionality
echo "Testing login functionality..."
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/online-banking/login \
    -d "username=testuser&password=testpass")
if [[ $LOGIN_RESPONSE != *"success"* ]]; then
    echo "[FAIL] Login functionality failed"
    exit 1
fi
echo "[PASS] Login functionality"

# 4. Error Rate Check
echo "Checking error rate..."
ERROR_RATE=$(curl -s http://localhost:9090/api/v1/query?query=http_server_requests_error_rate | jq '.data.result[0].value[1]')
if (( $(echo "$ERROR_RATE > 0.01" | bc -l) )); then
    echo "[WARN] Error rate elevated: $ERROR_RATE"
fi
echo "[PASS] Error rate acceptable"

# 5. Response Time Check
echo "Checking response times..."
P95=$(curl -s http://localhost:9090/api/v1/query?query=http_server_requests_duration_p95 | jq '.data.result[0].value[1]')
if (( $(echo "$P95 > 0.5" | bc -l) )); then
    echo "[WARN] P95 response time elevated: ${P95}s"
fi
echo "[PASS] Response times acceptable"

echo "=== Verification Complete ==="
```

### 7.2 Manual Verification Checklist

```
[ ] Application accessible via browser
[ ] Login/logout working
[ ] Account balance displays correctly
[ ] Transactions can be performed
[ ] Transaction history loads
[ ] Session timeout working
[ ] Error pages display correctly
[ ] Logs showing normal activity
[ ] Metrics being collected
[ ] Alerts not firing
```

---

## 8. Emergency Procedures

### 8.1 Application Crash

```bash
# 1. Check application status
ssh production "sudo systemctl status tomcat"

# 2. Check logs for errors
ssh production "tail -100 /var/log/tomcat/catalina.out"

# 3. Check system resources
ssh production "free -m && df -h && top -bn1 | head -20"

# 4. Restart application
ssh production "sudo systemctl restart tomcat"

# 5. If restart fails, rollback
./scripts/rollback.sh production
```

### 8.2 Database Connection Failure

```bash
# 1. Check database status
ssh db-server "sudo systemctl status mssql-server"

# 2. Check connection from app server
ssh production "nc -zv db-server 1433"

# 3. Check connection pool
curl -s http://production:8080/online-banking/actuator/metrics/hikaricp.connections

# 4. Restart connection pool (if supported)
curl -X POST http://production:8080/online-banking/actuator/restart

# 5. If database down, failover to replica
./scripts/database-failover.sh
```

### 8.3 Security Breach Response

```bash
# 1. Isolate affected systems
./scripts/isolate-server.sh production

# 2. Preserve evidence
./scripts/capture-forensics.sh production

# 3. Block attacker IP (if known)
./scripts/block-ip.sh 192.168.x.x

# 4. Rotate credentials
./scripts/rotate-credentials.sh --all

# 5. Notify security team
./scripts/alert-security.sh --severity critical

# 6. Follow incident response plan
# See INCIDENT_REPORTS.md
```

---

## 9. Maintenance Windows

### 9.1 Standard Maintenance Schedule

| Window | Day | Time (UTC) | Duration | Type |
|--------|-----|------------|----------|------|
| Weekly | Sunday | 02:00-04:00 | 2 hours | Routine updates |
| Monthly | First Sunday | 00:00-06:00 | 6 hours | Major updates |
| Quarterly | As scheduled | 00:00-12:00 | 12 hours | Version upgrades |

### 9.2 Maintenance Window Procedure

```
T-7 days:  Schedule maintenance, notify stakeholders
T-3 days:  Send reminder, prepare deployment
T-1 day:   Final testing in staging
T-2 hours: Final backup, team standup
T-0:       Begin maintenance window
T+X:       Complete maintenance
T+1 hour:  Monitoring period
T+2 hours: Close maintenance window
```

### 9.3 Emergency Maintenance

```
Criteria for emergency maintenance:
- SEV-1 security vulnerability
- Critical functionality broken
- Data integrity at risk

Procedure:
1. Get emergency approval (VP Engineering or above)
2. Notify stakeholders immediately
3. Execute minimal fix
4. Extended monitoring
5. Post-incident review within 24 hours
```

---

## 10. Communication Templates

### 10.1 Planned Maintenance Notification

```
Subject: [Planned Maintenance] Online Banking System - [DATE]

Dear Users,

We will be performing scheduled maintenance on the Online Banking System.

Maintenance Window:
- Start: [DATE] [TIME] UTC
- End: [DATE] [TIME] UTC
- Duration: [X] hours

Impact:
- The system will be unavailable during this window
- All pending transactions will be processed after maintenance

What's Being Updated:
- [Brief description of updates]

Actions Required:
- Please complete any urgent transactions before the maintenance window
- Save any work in progress

We apologize for any inconvenience.

Best regards,
Online Banking Team
```

### 10.2 Emergency Maintenance Notification

```
Subject: [URGENT] Emergency Maintenance - Online Banking System

Dear Users,

We are performing emergency maintenance on the Online Banking System.

Status: System currently unavailable
Estimated Resolution: [TIME] UTC

Reason: [Brief, non-technical description]

We are working to restore service as quickly as possible.

Updates will be posted to [status page URL].

We apologize for the inconvenience.

Best regards,
Online Banking Team
```

### 10.3 Maintenance Complete Notification

```
Subject: [Resolved] Maintenance Complete - Online Banking System

Dear Users,

The scheduled maintenance has been completed successfully.

Maintenance Window:
- Start: [DATE] [TIME] UTC
- End: [DATE] [TIME] UTC

What Was Updated:
- [List of updates]

The system is now fully operational.

If you experience any issues, please contact support at [email].

Thank you for your patience.

Best regards,
Online Banking Team
```

---

## Appendix A: Quick Reference Commands

### Application Management

```bash
# Start/Stop/Restart
sudo systemctl start tomcat
sudo systemctl stop tomcat
sudo systemctl restart tomcat
sudo systemctl status tomcat

# View logs
tail -f /var/log/tomcat/catalina.out
tail -f /var/log/tomcat/online-banking.log

# Check application version
curl http://localhost:8080/online-banking/actuator/info
```

### Database Management

```bash
# Backup
mysqldump -u $DB_USER -p$DB_PASS OnlineBanking > backup.sql

# Restore
mysql -u $DB_USER -p$DB_PASS OnlineBanking < backup.sql

# Check connections
mysql -u $DB_USER -p$DB_PASS -e "SHOW PROCESSLIST"
```

### Monitoring

```bash
# Check metrics
curl http://localhost:8080/online-banking/actuator/metrics

# Check health
curl http://localhost:8080/online-banking/actuator/health

# Check Prometheus targets
curl http://localhost:9090/api/v1/targets
```

---

## Appendix B: Environment Configuration

### Production Environment Variables

```bash
# Database
export DB_URL="jdbc:sqlserver://db-prod:1433;databaseName=OnlineBanking"
export DB_USERNAME="app_user"
export DB_PASSWORD="[from secrets manager]"

# Application
export JAVA_HOME="/usr/lib/jvm/java-17-openjdk"
export CATALINA_HOME="/opt/tomcat"
export CATALINA_OPTS="-Xms512m -Xmx2048m -XX:+UseG1GC"

# Logging
export LOG_LEVEL="INFO"
export LOG_PATH="/var/log/online-banking"
```

### Server Inventory

| Server | Role | IP | Specs |
|--------|------|-----|-------|
| app-prod-1 | Application | 10.0.1.10 | 4 CPU, 8GB RAM |
| app-prod-2 | Application | 10.0.1.11 | 4 CPU, 8GB RAM |
| db-prod | Database | 10.0.2.10 | 8 CPU, 32GB RAM |
| db-replica | DB Replica | 10.0.2.11 | 8 CPU, 32GB RAM |

---

**Document Control:**
- Version: 1.0
- Created: February 2, 2026
- Last Updated: February 2, 2026
- Owner: DevOps Team
- Review Cycle: Quarterly

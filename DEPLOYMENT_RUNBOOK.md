# Deployment Runbook

## Online Banking System - Java Modernization Project

**Project:** Online Banking System Java Upgrade  
**Document Version:** 1.0  
**Date:** February 2, 2026

---

## Overview

This runbook provides comprehensive step-by-step procedures for deploying, maintaining, and troubleshooting the Online Banking System. It serves as the authoritative guide for all deployment activities.

---

## Table of Contents

1. [Pre-Deployment Requirements](#1-pre-deployment-requirements)
2. [Environment Setup](#2-environment-setup)
3. [Standard Deployment Procedure](#3-standard-deployment-procedure)
4. [Blue-Green Deployment](#4-blue-green-deployment)
5. [Database Deployment](#5-database-deployment)
6. [Rollback Procedures](#6-rollback-procedures)
7. [Troubleshooting Guide](#7-troubleshooting-guide)
8. [Emergency Procedures](#8-emergency-procedures)
9. [Post-Deployment Verification](#9-post-deployment-verification)
10. [Appendices](#10-appendices)

---

## 1. Pre-Deployment Requirements

### 1.1 System Requirements

| Component | Minimum | Recommended |
|-----------|---------|-------------|
| Java | JDK 17 | JDK 21 |
| Servlet Container | Tomcat 10.1 | Tomcat 10.1.18+ |
| Database | SQL Server 2019 | SQL Server 2022 |
| Memory | 2 GB | 4 GB |
| Disk Space | 10 GB | 20 GB |
| CPU | 2 cores | 4 cores |

### 1.2 Network Requirements

| Port | Service | Direction |
|------|---------|-----------|
| 8080 | HTTP | Inbound |
| 8443 | HTTPS | Inbound |
| 1433 | SQL Server | Outbound |
| 22 | SSH | Inbound (admin) |

### 1.3 Required Credentials

```
[ ] SSH access to target servers
[ ] Database credentials (DB_URL, DB_USERNAME, DB_PASSWORD)
[ ] Load balancer API access (for blue-green)
[ ] Monitoring system access
[ ] Alerting system access
```

### 1.4 Pre-Deployment Checklist

```
BEFORE STARTING DEPLOYMENT:

[ ] Change request approved (CR-XXXX)
[ ] Deployment window scheduled
[ ] Stakeholders notified
[ ] Rollback plan reviewed
[ ] Backup verified (< 24 hours old)
[ ] Monitoring dashboards accessible
[ ] On-call team notified
[ ] WAR file built and tested
[ ] Release notes prepared
```

---

## 2. Environment Setup

### 2.1 Server Inventory

#### Production Environment

| Server | Role | IP Address | Specs |
|--------|------|------------|-------|
| app-prod-1 | Application (Blue) | 10.0.1.10 | 4 CPU, 8GB RAM |
| app-prod-2 | Application (Green) | 10.0.1.11 | 4 CPU, 8GB RAM |
| db-prod-1 | Database Primary | 10.0.2.10 | 8 CPU, 32GB RAM |
| db-prod-2 | Database Replica | 10.0.2.11 | 8 CPU, 32GB RAM |
| lb-prod | Load Balancer | 10.0.0.10 | 2 CPU, 4GB RAM |

#### Staging Environment

| Server | Role | IP Address | Specs |
|--------|------|------------|-------|
| app-staging | Application | 10.1.1.10 | 2 CPU, 4GB RAM |
| db-staging | Database | 10.1.2.10 | 4 CPU, 16GB RAM |

### 2.2 Environment Variables

Set these environment variables on all application servers:

```bash
# Database Configuration
export DB_URL="jdbc:sqlserver://db-prod-1:1433;databaseName=OnlineBanking;encrypt=true;trustServerCertificate=false"
export DB_USERNAME="app_user"
export DB_PASSWORD="<from-secrets-manager>"

# Application Configuration
export JAVA_HOME="/usr/lib/jvm/java-17-openjdk"
export CATALINA_HOME="/opt/tomcat"
export CATALINA_OPTS="-Xms512m -Xmx2048m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# Logging
export LOG_LEVEL="INFO"
export LOG_PATH="/var/log/online-banking"

# Feature Flags
export FEATURE_BCRYPT_MIGRATION="true"
export FEATURE_NEW_UI="false"
```

### 2.3 Tomcat Configuration

**File:** `/opt/tomcat/conf/server.xml`

```xml
<Server port="8005" shutdown="SHUTDOWN">
  <Service name="Catalina">
    <Connector port="8080" protocol="HTTP/1.1"
               connectionTimeout="20000"
               redirectPort="8443"
               maxThreads="200"
               minSpareThreads="10"
               acceptCount="100"
               enableLookups="false"
               compression="on"
               compressionMinSize="2048"
               compressibleMimeType="text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json"/>
    
    <Engine name="Catalina" defaultHost="localhost">
      <Host name="localhost" appBase="webapps"
            unpackWARs="true" autoDeploy="false">
        <Context path="/online-banking" docBase="online-banking" reloadable="false"/>
      </Host>
    </Engine>
  </Service>
</Server>
```

### 2.4 Directory Structure

```
/opt/
├── tomcat/
│   ├── bin/
│   ├── conf/
│   ├── lib/
│   ├── logs/
│   ├── webapps/
│   │   └── online-banking.war
│   └── work/
├── backup/
│   └── online-banking-YYYYMMDD.war
└── scripts/
    ├── deploy.sh
    ├── rollback.sh
    └── health-check.sh

/var/log/
└── online-banking/
    ├── application.log
    ├── security.log
    └── audit.log
```

---

## 3. Standard Deployment Procedure

### 3.1 Deployment Overview

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Build     │───▶│   Deploy    │───▶│   Verify    │───▶│   Monitor   │
│   (5 min)   │    │   (10 min)  │    │   (5 min)   │    │   (30 min)  │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
```

### 3.2 Step-by-Step Deployment

#### Step 1: Build Application (5 minutes)

```bash
# 1.1 Clone/pull latest code
cd /path/to/Online-Banking-System-using-Java
git pull origin main

# 1.2 Verify version
cat pom.xml | grep "<version>"

# 1.3 Run build with lint checks
./scripts/build.sh

# Expected output:
# [PASS] Compilation successful
# [PASS] Checkstyle
# [PASS] SpotBugs
# [PASS] All tests passed
# [PASS] Package created

# 1.4 Verify WAR file
ls -la target/online-banking.war
```

#### Step 2: Pre-Deployment Backup (2 minutes)

```bash
# 2.1 SSH to target server
ssh deploy@app-prod-1

# 2.2 Create backup of current deployment
TIMESTAMP=$(date +%Y%m%d%H%M%S)
cp /opt/tomcat/webapps/online-banking.war /opt/backup/online-banking-${TIMESTAMP}.war

# 2.3 Verify backup
ls -la /opt/backup/online-banking-${TIMESTAMP}.war
```

#### Step 3: Deploy Application (5 minutes)

```bash
# 3.1 Copy WAR file to server
scp target/online-banking.war deploy@app-prod-1:/tmp/

# 3.2 SSH to server
ssh deploy@app-prod-1

# 3.3 Stop Tomcat
sudo systemctl stop tomcat

# 3.4 Remove old deployment
rm -rf /opt/tomcat/webapps/online-banking
rm -f /opt/tomcat/webapps/online-banking.war

# 3.5 Deploy new WAR
cp /tmp/online-banking.war /opt/tomcat/webapps/

# 3.6 Start Tomcat
sudo systemctl start tomcat

# 3.7 Monitor startup logs
tail -f /opt/tomcat/logs/catalina.out
# Wait for: "Server startup in [X] milliseconds"
```

#### Step 4: Verify Deployment (5 minutes)

```bash
# 4.1 Health check
curl -s http://localhost:8080/online-banking/health
# Expected: {"status":"UP"}

# 4.2 Run smoke tests
./scripts/smoke-tests.sh localhost

# Expected output:
# [PASS] Health Check
# [PASS] Login Page
# [PASS] Signup Page
# [PASS] Static Resources

# 4.3 Check logs for errors
grep -i "error\|exception" /opt/tomcat/logs/catalina.out | tail -20
```

#### Step 5: Post-Deployment Monitoring (30 minutes)

```bash
# 5.1 Monitor error rate
watch -n 10 'curl -s http://prometheus:9090/api/v1/query?query=http_server_requests_error_rate | jq ".data.result[0].value[1]"'

# 5.2 Monitor response time
watch -n 10 'curl -s http://prometheus:9090/api/v1/query?query=http_server_requests_duration_p95 | jq ".data.result[0].value[1]"'

# 5.3 Check Grafana dashboard
# URL: http://grafana:3000/d/online-banking

# Success criteria:
# - Error rate < 1%
# - P95 response time < 500ms
# - No critical alerts
```

### 3.3 Deployment Completion

```bash
# Update deployment log
echo "$(date) - Deployed version X.Y.Z to production - Success" >> /var/log/deployments.log

# Notify stakeholders
./scripts/notify.sh "Deployment complete: Online Banking v${VERSION}"

# Close change request
# Update CR-XXXX status to "Completed"
```

---

## 4. Blue-Green Deployment

### 4.1 Blue-Green Overview

```
                    ┌─────────────────┐
                    │  Load Balancer  │
                    └────────┬────────┘
                             │
              ┌──────────────┴──────────────┐
              │                             │
              ▼                             ▼
    ┌─────────────────┐           ┌─────────────────┐
    │   Blue (Active) │           │  Green (Standby)│
    │   app-prod-1    │           │   app-prod-2    │
    │   v2.0.0        │           │   v2.1.0 (new)  │
    └─────────────────┘           └─────────────────┘
```

### 4.2 Blue-Green Deployment Steps

#### Phase 1: Preparation

```bash
# 1.1 Identify current active environment
CURRENT_ACTIVE=$(curl -s http://lb-prod/api/active)
echo "Current active: $CURRENT_ACTIVE"

# 1.2 Determine target environment
if [ "$CURRENT_ACTIVE" == "blue" ]; then
    TARGET="green"
    TARGET_HOST="app-prod-2"
else
    TARGET="blue"
    TARGET_HOST="app-prod-1"
fi
echo "Deploying to: $TARGET ($TARGET_HOST)"
```

#### Phase 2: Deploy to Inactive Environment

```bash
# 2.1 Copy WAR to target
scp target/online-banking.war deploy@${TARGET_HOST}:/tmp/

# 2.2 Deploy on target
ssh deploy@${TARGET_HOST} << 'EOF'
    sudo systemctl stop tomcat
    rm -rf /opt/tomcat/webapps/online-banking*
    cp /tmp/online-banking.war /opt/tomcat/webapps/
    sudo systemctl start tomcat
EOF

# 2.3 Wait for startup
sleep 30
```

#### Phase 3: Verify Target Environment

```bash
# 3.1 Health check on target
curl -s http://${TARGET_HOST}:8080/online-banking/health
# Expected: {"status":"UP"}

# 3.2 Run smoke tests on target
./scripts/smoke-tests.sh ${TARGET_HOST}

# 3.3 Run integration tests on target (optional)
./scripts/integration-tests.sh ${TARGET_HOST}
```

#### Phase 4: Switch Traffic

```bash
# 4.1 Switch load balancer to target
curl -X POST "http://lb-prod/api/switch/${TARGET}"

# 4.2 Verify switch
sleep 5
NEW_ACTIVE=$(curl -s http://lb-prod/api/active)
if [ "$NEW_ACTIVE" != "$TARGET" ]; then
    echo "ERROR: Traffic switch failed!"
    exit 1
fi
echo "Traffic switched to: $NEW_ACTIVE"
```

#### Phase 5: Monitor and Validate

```bash
# 5.1 Monitor for 15 minutes
for i in {1..15}; do
    sleep 60
    
    # Check error rate
    ERROR_RATE=$(curl -s "http://prometheus:9090/api/v1/query?query=http_server_requests_error_rate" | jq -r '.data.result[0].value[1]')
    
    # Check response time
    P95=$(curl -s "http://prometheus:9090/api/v1/query?query=http_server_requests_duration_p95" | jq -r '.data.result[0].value[1]')
    
    echo "Minute $i: Error rate=$ERROR_RATE, P95=${P95}s"
    
    # Automatic rollback if error rate > 5%
    if (( $(echo "$ERROR_RATE > 0.05" | bc -l) )); then
        echo "ERROR: High error rate detected! Rolling back..."
        curl -X POST "http://lb-prod/api/switch/${CURRENT_ACTIVE}"
        exit 1
    fi
done

echo "Deployment successful!"
```

### 4.3 Blue-Green Rollback

```bash
# Immediate rollback - switch traffic back
curl -X POST "http://lb-prod/api/switch/${CURRENT_ACTIVE}"

# Verify rollback
sleep 5
ACTIVE=$(curl -s http://lb-prod/api/active)
echo "Rolled back to: $ACTIVE"
```

---

## 5. Database Deployment

### 5.1 Database Migration Procedure

#### Pre-Migration Checklist

```
[ ] Migration scripts reviewed and tested in staging
[ ] Backup completed (< 1 hour old)
[ ] Rollback scripts prepared
[ ] Maintenance window scheduled (if needed)
[ ] DBA available
```

#### Migration Steps

```bash
# 1. Create backup
sqlcmd -S db-prod-1 -U admin -P $DB_ADMIN_PASS -Q "
BACKUP DATABASE [OnlineBanking] 
TO DISK='/backup/OnlineBanking_$(date +%Y%m%d%H%M%S).bak'
WITH FORMAT, COMPRESSION"

# 2. Verify backup
sqlcmd -S db-prod-1 -U admin -P $DB_ADMIN_PASS -Q "
RESTORE VERIFYONLY FROM DISK='/backup/OnlineBanking_latest.bak'"

# 3. Apply migrations
for script in migrations/*.sql; do
    echo "Applying: $script"
    sqlcmd -S db-prod-1 -U admin -P $DB_ADMIN_PASS -d OnlineBanking -i "$script"
    if [ $? -ne 0 ]; then
        echo "ERROR: Migration failed at $script"
        exit 1
    fi
done

# 4. Verify migration
sqlcmd -S db-prod-1 -U admin -P $DB_ADMIN_PASS -d OnlineBanking -Q "
SELECT * FROM schema_version ORDER BY installed_on DESC"
```

### 5.2 Database Rollback

```bash
# 1. Stop application
ssh deploy@app-prod-1 "sudo systemctl stop tomcat"
ssh deploy@app-prod-2 "sudo systemctl stop tomcat"

# 2. Restore database
sqlcmd -S db-prod-1 -U admin -P $DB_ADMIN_PASS -Q "
ALTER DATABASE [OnlineBanking] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
RESTORE DATABASE [OnlineBanking] FROM DISK='/backup/OnlineBanking_pre_migration.bak'
WITH REPLACE;
ALTER DATABASE [OnlineBanking] SET MULTI_USER;"

# 3. Deploy previous application version
./scripts/deploy.sh production --version previous

# 4. Start application
ssh deploy@app-prod-1 "sudo systemctl start tomcat"
ssh deploy@app-prod-2 "sudo systemctl start tomcat"

# 5. Verify
./scripts/smoke-tests.sh production
```

---

## 6. Rollback Procedures

### 6.1 Rollback Decision Matrix

| Condition | Action | Time Limit |
|-----------|--------|------------|
| Error rate > 10% | Immediate rollback | 5 minutes |
| Error rate > 5% | Investigate, then rollback | 15 minutes |
| Critical feature broken | Immediate rollback | 5 minutes |
| Performance degradation > 50% | Rollback | 30 minutes |
| Security vulnerability | Immediate rollback | 5 minutes |
| Minor issues | Fix forward | N/A |

### 6.2 Standard Rollback Procedure

```bash
#!/bin/bash
# rollback.sh - Standard rollback procedure

echo "=== ROLLBACK INITIATED ==="
echo "Time: $(date)"
echo "Reason: $1"

# 1. Get latest backup
BACKUP=$(ls -t /opt/backup/online-banking-*.war | head -1)
echo "Rolling back to: $BACKUP"

# 2. Stop Tomcat
echo "Stopping Tomcat..."
sudo systemctl stop tomcat

# 3. Remove current deployment
echo "Removing current deployment..."
rm -rf /opt/tomcat/webapps/online-banking*

# 4. Restore backup
echo "Restoring backup..."
cp $BACKUP /opt/tomcat/webapps/online-banking.war

# 5. Start Tomcat
echo "Starting Tomcat..."
sudo systemctl start tomcat

# 6. Wait for startup
echo "Waiting for startup..."
sleep 30

# 7. Verify
echo "Verifying rollback..."
HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/online-banking/health)

if [ "$HTTP_STATUS" == "200" ]; then
    echo "=== ROLLBACK SUCCESSFUL ==="
else
    echo "=== ROLLBACK FAILED - MANUAL INTERVENTION REQUIRED ==="
    exit 1
fi
```

### 6.3 Emergency Rollback (Blue-Green)

```bash
# Immediate traffic switch (< 30 seconds)
curl -X POST "http://lb-prod/api/switch/blue"  # or green

# Verify
curl -s http://lb-prod/api/active
```

---

## 7. Troubleshooting Guide

### 7.1 Application Won't Start

**Symptoms:** Tomcat starts but application doesn't deploy

**Diagnosis:**
```bash
# Check Tomcat logs
tail -100 /opt/tomcat/logs/catalina.out

# Check for deployment errors
grep -i "error\|exception\|failed" /opt/tomcat/logs/catalina.out

# Check WAR file
ls -la /opt/tomcat/webapps/online-banking.war
unzip -t /opt/tomcat/webapps/online-banking.war
```

**Common Causes & Solutions:**

| Cause | Solution |
|-------|----------|
| Corrupted WAR file | Re-download/rebuild WAR |
| Missing dependencies | Check pom.xml, rebuild |
| Java version mismatch | Verify JAVA_HOME |
| Port already in use | `netstat -tlnp | grep 8080` |
| Insufficient memory | Increase CATALINA_OPTS heap |

### 7.2 Database Connection Failures

**Symptoms:** Application starts but can't connect to database

**Diagnosis:**
```bash
# Test database connectivity
nc -zv db-prod-1 1433

# Check environment variables
echo $DB_URL
echo $DB_USERNAME

# Check application logs
grep -i "database\|connection\|sql" /var/log/online-banking/application.log
```

**Common Causes & Solutions:**

| Cause | Solution |
|-------|----------|
| Wrong credentials | Verify DB_USERNAME/DB_PASSWORD |
| Network issue | Check firewall rules |
| Database down | Contact DBA |
| Connection pool exhausted | Restart application |
| SSL/TLS issue | Check certificate configuration |

### 7.3 High Error Rate

**Symptoms:** Error rate > 1% after deployment

**Diagnosis:**
```bash
# Check error logs
grep "ERROR" /var/log/online-banking/application.log | tail -50

# Check specific error types
grep "SQLException" /var/log/online-banking/application.log | wc -l
grep "NullPointerException" /var/log/online-banking/application.log | wc -l

# Check Prometheus metrics
curl -s "http://prometheus:9090/api/v1/query?query=http_server_requests_total{status=~'5..'}"
```

**Common Causes & Solutions:**

| Cause | Solution |
|-------|----------|
| Database errors | Check DB connectivity |
| Code bug | Rollback, fix, redeploy |
| Resource exhaustion | Scale up or optimize |
| Configuration error | Verify environment variables |

### 7.4 Performance Degradation

**Symptoms:** Response times > 500ms

**Diagnosis:**
```bash
# Check JVM memory
curl -s http://localhost:8080/online-banking/actuator/metrics/jvm.memory.used

# Check GC activity
curl -s http://localhost:8080/online-banking/actuator/metrics/jvm.gc.pause

# Check database query times
grep "duration=" /var/log/online-banking/application.log | awk -F'duration=' '{print $2}' | sort -n | tail -20

# Check system resources
top -bn1 | head -20
free -m
iostat -x 1 5
```

**Common Causes & Solutions:**

| Cause | Solution |
|-------|----------|
| Memory pressure | Increase heap, check for leaks |
| GC pauses | Tune GC parameters |
| Slow queries | Add indexes, optimize queries |
| CPU saturation | Scale horizontally |
| Disk I/O | Move to SSD, optimize logging |

### 7.5 Session Issues

**Symptoms:** Users getting logged out unexpectedly

**Diagnosis:**
```bash
# Check session count
curl -s http://localhost:8080/online-banking/actuator/metrics/http.sessions.active

# Check session timeout configuration
grep -i "session" /opt/tomcat/conf/web.xml

# Check for session errors
grep -i "session" /var/log/online-banking/application.log | tail -20
```

**Common Causes & Solutions:**

| Cause | Solution |
|-------|----------|
| Session timeout too short | Increase timeout |
| Load balancer not sticky | Enable sticky sessions |
| Session storage issue | Check session replication |
| Memory pressure | Increase heap |

---

## 8. Emergency Procedures

### 8.1 Complete System Outage

```bash
# 1. Assess situation
ping app-prod-1
ping db-prod-1
curl -s http://lb-prod/health

# 2. Check server status
ssh deploy@app-prod-1 "sudo systemctl status tomcat"
ssh deploy@db-prod-1 "sudo systemctl status mssql-server"

# 3. Restart services in order
# a. Database first
ssh deploy@db-prod-1 "sudo systemctl restart mssql-server"
sleep 30

# b. Application servers
ssh deploy@app-prod-1 "sudo systemctl restart tomcat"
ssh deploy@app-prod-2 "sudo systemctl restart tomcat"
sleep 30

# c. Load balancer
ssh deploy@lb-prod "sudo systemctl restart nginx"

# 4. Verify recovery
./scripts/smoke-tests.sh production
```

### 8.2 Security Incident Response

```bash
# 1. Isolate affected systems
ssh deploy@app-prod-1 "sudo iptables -A INPUT -j DROP"

# 2. Preserve evidence
ssh deploy@app-prod-1 "tar -czf /tmp/evidence-$(date +%Y%m%d%H%M%S).tar.gz /var/log/online-banking /opt/tomcat/logs"

# 3. Notify security team
./scripts/alert-security.sh "Security incident detected"

# 4. Block suspicious IPs
./scripts/block-ip.sh 192.168.x.x

# 5. Rotate credentials
./scripts/rotate-credentials.sh --all

# 6. Follow incident response plan
# See INCIDENT_REPORTS.md
```

### 8.3 Data Corruption

```bash
# 1. Stop all application servers immediately
ssh deploy@app-prod-1 "sudo systemctl stop tomcat"
ssh deploy@app-prod-2 "sudo systemctl stop tomcat"

# 2. Assess damage
sqlcmd -S db-prod-1 -U admin -P $DB_ADMIN_PASS -d OnlineBanking -Q "
DBCC CHECKDB ('OnlineBanking') WITH NO_INFOMSGS"

# 3. Determine restore point
ls -la /backup/OnlineBanking_*.bak

# 4. Restore from backup
# See Section 5.2 Database Rollback

# 5. Notify stakeholders
./scripts/notify.sh "Data restoration in progress"
```

---

## 9. Post-Deployment Verification

### 9.1 Verification Checklist

```
FUNCTIONAL VERIFICATION:
[ ] Health endpoint returns 200
[ ] Login page loads
[ ] User can log in
[ ] Account balance displays
[ ] Transactions can be performed
[ ] Transaction history loads
[ ] User can log out

SECURITY VERIFICATION:
[ ] HTTPS working (if configured)
[ ] Session management working
[ ] Invalid login attempts blocked
[ ] SQL injection protection verified

PERFORMANCE VERIFICATION:
[ ] Response time < 500ms (P95)
[ ] Error rate < 1%
[ ] No memory leaks detected
[ ] Database connections stable

MONITORING VERIFICATION:
[ ] Metrics being collected
[ ] Logs being generated
[ ] Alerts configured
[ ] Dashboards showing data
```

### 9.2 Automated Verification Script

```bash
#!/bin/bash
# verify-deployment.sh

echo "=== Post-Deployment Verification ==="
echo "Time: $(date)"
echo ""

PASSED=0
FAILED=0

# Function to run test
run_test() {
    local name=$1
    local command=$2
    local expected=$3
    
    result=$(eval $command 2>/dev/null)
    if [[ "$result" == *"$expected"* ]]; then
        echo "[PASS] $name"
        ((PASSED++))
    else
        echo "[FAIL] $name (got: $result)"
        ((FAILED++))
    fi
}

# Health checks
run_test "Health endpoint" "curl -s http://localhost:8080/online-banking/health" "UP"
run_test "Database connectivity" "curl -s http://localhost:8080/online-banking/actuator/health/db" "UP"

# Functional checks
run_test "Login page" "curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/online-banking/Login.html" "200"
run_test "Signup page" "curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/online-banking/SignUp.html" "200"

# Performance checks
P95=$(curl -s "http://prometheus:9090/api/v1/query?query=http_server_requests_duration_p95" | jq -r '.data.result[0].value[1]')
if (( $(echo "$P95 < 0.5" | bc -l) )); then
    echo "[PASS] Response time P95 (${P95}s)"
    ((PASSED++))
else
    echo "[FAIL] Response time P95 (${P95}s > 0.5s)"
    ((FAILED++))
fi

# Error rate check
ERROR_RATE=$(curl -s "http://prometheus:9090/api/v1/query?query=http_server_requests_error_rate" | jq -r '.data.result[0].value[1]')
if (( $(echo "$ERROR_RATE < 0.01" | bc -l) )); then
    echo "[PASS] Error rate (${ERROR_RATE})"
    ((PASSED++))
else
    echo "[FAIL] Error rate (${ERROR_RATE} > 1%)"
    ((FAILED++))
fi

# Summary
echo ""
echo "=== Verification Summary ==="
echo "Passed: $PASSED"
echo "Failed: $FAILED"

if [ $FAILED -gt 0 ]; then
    echo ""
    echo "VERIFICATION FAILED - Review issues above"
    exit 1
else
    echo ""
    echo "VERIFICATION PASSED"
    exit 0
fi
```

---

## 10. Appendices

### 10.1 Quick Reference Commands

```bash
# Application Management
sudo systemctl start tomcat
sudo systemctl stop tomcat
sudo systemctl restart tomcat
sudo systemctl status tomcat

# Log Viewing
tail -f /opt/tomcat/logs/catalina.out
tail -f /var/log/online-banking/application.log
grep ERROR /var/log/online-banking/application.log | tail -20

# Health Checks
curl http://localhost:8080/online-banking/health
curl http://localhost:8080/online-banking/actuator/metrics

# Database
sqlcmd -S db-prod-1 -U admin -P $DB_ADMIN_PASS -d OnlineBanking

# Load Balancer
curl http://lb-prod/api/active
curl -X POST http://lb-prod/api/switch/blue
curl -X POST http://lb-prod/api/switch/green
```

### 10.2 Contact Information

| Role | Name | Phone | Email |
|------|------|-------|-------|
| On-Call Engineer | Rotation | +1-xxx-xxx-xxxx | oncall@example.com |
| Team Lead | [Name] | +1-xxx-xxx-xxxx | lead@example.com |
| DBA | [Name] | +1-xxx-xxx-xxxx | dba@example.com |
| Security | [Name] | +1-xxx-xxx-xxxx | security@example.com |
| VP Engineering | [Name] | +1-xxx-xxx-xxxx | vp@example.com |

### 10.3 Escalation Path

```
Level 1: On-Call Engineer
    ↓ (15 min no resolution)
Level 2: Team Lead
    ↓ (30 min no resolution)
Level 3: Engineering Manager
    ↓ (1 hour no resolution)
Level 4: VP Engineering
    ↓ (2 hours no resolution)
Level 5: CTO
```

### 10.4 Maintenance Windows

| Window | Day | Time (UTC) | Duration |
|--------|-----|------------|----------|
| Weekly | Sunday | 02:00-04:00 | 2 hours |
| Monthly | First Sunday | 00:00-06:00 | 6 hours |
| Quarterly | As scheduled | 00:00-12:00 | 12 hours |

### 10.5 Document History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | 2026-02-02 | DevOps Team | Initial version |

---

**Document Control:**
- Version: 1.0
- Created: February 2, 2026
- Last Updated: February 2, 2026
- Owner: DevOps Team
- Review Cycle: Quarterly
- Classification: Internal

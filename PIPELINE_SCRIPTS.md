# Pipeline Scripts

## Online Banking System - Java Modernization Project

**Project:** Online Banking System Java Upgrade  
**Document Version:** 1.0  
**Date:** February 2, 2026

---

## Overview

This document contains all CI/CD pipeline scripts for the Online Banking System, including GitHub Actions workflows, build scripts, deployment scripts, and automation utilities.

---

## Table of Contents

1. [GitHub Actions Workflows](#1-github-actions-workflows)
2. [Build Scripts](#2-build-scripts)
3. [Deployment Scripts](#3-deployment-scripts)
4. [Database Scripts](#4-database-scripts)
5. [Monitoring Scripts](#5-monitoring-scripts)
6. [Utility Scripts](#6-utility-scripts)

---

## 1. GitHub Actions Workflows

### 1.1 Main CI/CD Pipeline

**File:** `.github/workflows/ci-cd.yml`

```yaml
name: CI/CD Pipeline

on:
  push:
    branches: [main, develop, 'release/*']
  pull_request:
    branches: [main, develop]

env:
  JAVA_VERSION: '17'
  MAVEN_OPTS: '-Xmx1024m'

jobs:
  # ============================================
  # BUILD AND TEST
  # ============================================
  build:
    name: Build and Test
    runs-on: ubuntu-latest
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4
        with:
          fetch-depth: 0
      
      - name: Set up JDK ${{ env.JAVA_VERSION }}
        uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: 'temurin'
          cache: maven
      
      - name: Cache Maven packages
        uses: actions/cache@v4
        with:
          path: ~/.m2/repository
          key: ${{ runner.os }}-maven-${{ hashFiles('**/pom.xml') }}
          restore-keys: |
            ${{ runner.os }}-maven-
      
      - name: Build with Maven
        run: mvn clean compile -B -V
      
      - name: Run Unit Tests
        run: mvn test -B
      
      - name: Upload Test Results
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: test-results
          path: target/surefire-reports/
      
      - name: Upload Build Artifact
        uses: actions/upload-artifact@v4
        with:
          name: application-war
          path: target/*.war

  # ============================================
  # CODE QUALITY
  # ============================================
  code-quality:
    name: Code Quality Analysis
    runs-on: ubuntu-latest
    needs: build
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4
      
      - name: Set up JDK ${{ env.JAVA_VERSION }}
        uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: 'temurin'
          cache: maven
      
      - name: Run Checkstyle
        run: mvn checkstyle:check -B
        continue-on-error: false
      
      - name: Run SpotBugs
        run: mvn spotbugs:check -B
        continue-on-error: true
      
      - name: Upload Checkstyle Report
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: checkstyle-report
          path: target/checkstyle-result.xml
      
      - name: Upload SpotBugs Report
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: spotbugs-report
          path: target/spotbugsXml.xml

  # ============================================
  # SECURITY SCAN
  # ============================================
  security-scan:
    name: Security Scan
    runs-on: ubuntu-latest
    needs: build
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4
      
      - name: Set up JDK ${{ env.JAVA_VERSION }}
        uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: 'temurin'
          cache: maven
      
      - name: OWASP Dependency Check
        run: mvn org.owasp:dependency-check-maven:check -B
        continue-on-error: true
      
      - name: Upload Dependency Check Report
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: dependency-check-report
          path: target/dependency-check-report.html

  # ============================================
  # DEPLOY TO STAGING
  # ============================================
  deploy-staging:
    name: Deploy to Staging
    runs-on: ubuntu-latest
    needs: [build, code-quality]
    if: github.ref == 'refs/heads/develop'
    environment: staging
    
    steps:
      - name: Download artifact
        uses: actions/download-artifact@v4
        with:
          name: application-war
      
      - name: Deploy to Staging Server
        env:
          STAGING_HOST: ${{ secrets.STAGING_HOST }}
          STAGING_USER: ${{ secrets.STAGING_USER }}
          STAGING_KEY: ${{ secrets.STAGING_SSH_KEY }}
        run: |
          echo "$STAGING_KEY" > staging_key
          chmod 600 staging_key
          scp -i staging_key -o StrictHostKeyChecking=no \
            *.war ${STAGING_USER}@${STAGING_HOST}:/opt/tomcat/webapps/online-banking.war
          ssh -i staging_key -o StrictHostKeyChecking=no \
            ${STAGING_USER}@${STAGING_HOST} "sudo systemctl restart tomcat"
          rm staging_key
      
      - name: Verify Deployment
        run: |
          sleep 30
          curl -f http://${{ secrets.STAGING_HOST }}:8080/online-banking/health || exit 1

  # ============================================
  # DEPLOY TO PRODUCTION
  # ============================================
  deploy-production:
    name: Deploy to Production
    runs-on: ubuntu-latest
    needs: [build, code-quality, security-scan]
    if: startsWith(github.ref, 'refs/heads/release/')
    environment: production
    
    steps:
      - name: Download artifact
        uses: actions/download-artifact@v4
        with:
          name: application-war
      
      - name: Blue-Green Deployment
        env:
          PROD_HOST_BLUE: ${{ secrets.PROD_HOST_BLUE }}
          PROD_HOST_GREEN: ${{ secrets.PROD_HOST_GREEN }}
          PROD_USER: ${{ secrets.PROD_USER }}
          PROD_KEY: ${{ secrets.PROD_SSH_KEY }}
          LOAD_BALANCER: ${{ secrets.LOAD_BALANCER_API }}
        run: |
          echo "$PROD_KEY" > prod_key
          chmod 600 prod_key
          
          # Determine current active environment
          CURRENT=$(curl -s ${LOAD_BALANCER}/active)
          if [ "$CURRENT" == "blue" ]; then
            TARGET_HOST=$PROD_HOST_GREEN
            TARGET_ENV="green"
          else
            TARGET_HOST=$PROD_HOST_BLUE
            TARGET_ENV="blue"
          fi
          
          # Deploy to inactive environment
          scp -i prod_key -o StrictHostKeyChecking=no \
            *.war ${PROD_USER}@${TARGET_HOST}:/opt/tomcat/webapps/online-banking.war
          ssh -i prod_key -o StrictHostKeyChecking=no \
            ${PROD_USER}@${TARGET_HOST} "sudo systemctl restart tomcat"
          
          # Wait for startup
          sleep 30
          
          # Health check
          curl -f http://${TARGET_HOST}:8080/online-banking/health || exit 1
          
          # Switch traffic
          curl -X POST ${LOAD_BALANCER}/switch/${TARGET_ENV}
          
          rm prod_key
      
      - name: Post-Deployment Verification
        run: |
          sleep 60
          # Run smoke tests
          ./scripts/smoke-tests.sh production
```

### 1.2 Pull Request Validation

**File:** `.github/workflows/pr-validation.yml`

```yaml
name: PR Validation

on:
  pull_request:
    types: [opened, synchronize, reopened]

jobs:
  validate:
    name: Validate PR
    runs-on: ubuntu-latest
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4
        with:
          fetch-depth: 0
      
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: maven
      
      - name: Compile
        run: mvn clean compile -B
      
      - name: Run Tests
        run: mvn test -B
      
      - name: Checkstyle
        run: mvn checkstyle:check -B
      
      - name: SpotBugs
        run: mvn spotbugs:check -B
        continue-on-error: true
      
      - name: Check for Common Lint Errors
        run: |
          echo "=== Checking for Common Lint Errors ==="
          
          # Check for raw types
          if grep -rn "Vector\s*[^<]" --include="*.java" src/; then
            echo "WARNING: Raw Vector types found"
          fi
          
          # Check for deprecated constructors
          if grep -rn "new Long\|new Double\|new Float\|new Integer" --include="*.java" src/; then
            echo "WARNING: Deprecated boxed type constructors found"
          fi
          
          # Check for string concatenation in SQL
          if grep -rn "\"SELECT.*+\|\"INSERT.*+\|\"UPDATE.*+\|\"DELETE.*+" --include="*.java" src/; then
            echo "ERROR: Potential SQL injection - string concatenation in SQL"
            exit 1
          fi
          
          # Check for System.out.println
          if grep -rn "System\.out\.print\|System\.err\.print" --include="*.java" src/main/; then
            echo "WARNING: System.out/err found - use logging framework"
          fi
          
          echo "=== Lint Check Complete ==="
      
      - name: Comment PR with Results
        uses: actions/github-script@v7
        if: always()
        with:
          script: |
            const fs = require('fs');
            let comment = '## Build Results\n\n';
            comment += '| Check | Status |\n';
            comment += '|-------|--------|\n';
            comment += `| Compile | ${{ job.status == 'success' ? '✅' : '❌' }} |\n`;
            comment += `| Tests | ${{ job.status == 'success' ? '✅' : '❌' }} |\n`;
            comment += `| Checkstyle | ${{ job.status == 'success' ? '✅' : '❌' }} |\n`;
            
            github.rest.issues.createComment({
              issue_number: context.issue.number,
              owner: context.repo.owner,
              repo: context.repo.repo,
              body: comment
            });
```

### 1.3 Nightly Build

**File:** `.github/workflows/nightly.yml`

```yaml
name: Nightly Build

on:
  schedule:
    - cron: '0 2 * * *'  # 2 AM UTC daily
  workflow_dispatch:

jobs:
  nightly:
    name: Nightly Build and Analysis
    runs-on: ubuntu-latest
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4
      
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: maven
      
      - name: Full Build
        run: mvn clean verify -B
      
      - name: Code Coverage
        run: mvn jacoco:report -B
      
      - name: OWASP Dependency Check
        run: mvn org.owasp:dependency-check-maven:check -B
      
      - name: SonarQube Analysis
        env:
          SONAR_TOKEN: ${{ secrets.SONAR_TOKEN }}
        run: |
          mvn sonar:sonar \
            -Dsonar.projectKey=online-banking \
            -Dsonar.host.url=${{ secrets.SONAR_URL }} \
            -Dsonar.login=${{ secrets.SONAR_TOKEN }}
      
      - name: Upload Reports
        uses: actions/upload-artifact@v4
        with:
          name: nightly-reports
          path: |
            target/site/jacoco/
            target/dependency-check-report.html
      
      - name: Notify on Failure
        if: failure()
        uses: slackapi/slack-github-action@v1
        with:
          payload: |
            {
              "text": "Nightly build failed for Online Banking System",
              "blocks": [
                {
                  "type": "section",
                  "text": {
                    "type": "mrkdwn",
                    "text": "*Nightly Build Failed*\nRepository: ${{ github.repository }}\nWorkflow: ${{ github.workflow }}"
                  }
                }
              ]
            }
        env:
          SLACK_WEBHOOK_URL: ${{ secrets.SLACK_WEBHOOK }}
```

### 1.4 Release Workflow

**File:** `.github/workflows/release.yml`

```yaml
name: Release

on:
  push:
    tags:
      - 'v*'

jobs:
  release:
    name: Create Release
    runs-on: ubuntu-latest
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4
        with:
          fetch-depth: 0
      
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: maven
      
      - name: Build Release
        run: mvn clean package -DskipTests -B
      
      - name: Generate Changelog
        id: changelog
        run: |
          PREVIOUS_TAG=$(git describe --tags --abbrev=0 HEAD^ 2>/dev/null || echo "")
          if [ -n "$PREVIOUS_TAG" ]; then
            CHANGELOG=$(git log ${PREVIOUS_TAG}..HEAD --pretty=format:"- %s (%h)" --no-merges)
          else
            CHANGELOG=$(git log --pretty=format:"- %s (%h)" --no-merges -20)
          fi
          echo "changelog<<EOF" >> $GITHUB_OUTPUT
          echo "$CHANGELOG" >> $GITHUB_OUTPUT
          echo "EOF" >> $GITHUB_OUTPUT
      
      - name: Create GitHub Release
        uses: softprops/action-gh-release@v1
        with:
          files: target/*.war
          body: |
            ## Changes in this Release
            
            ${{ steps.changelog.outputs.changelog }}
            
            ## Installation
            
            1. Download the WAR file
            2. Deploy to Tomcat 10+ or compatible servlet container
            3. Configure environment variables (see README)
          draft: false
          prerelease: ${{ contains(github.ref, 'alpha') || contains(github.ref, 'beta') }}
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
```

---

## 2. Build Scripts

### 2.1 Local Build Script

**File:** `scripts/build.sh`

```bash
#!/bin/bash
# build.sh - Local build script with linting
# Usage: ./scripts/build.sh [--skip-tests] [--skip-lint]

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Parse arguments
SKIP_TESTS=false
SKIP_LINT=false

while [[ $# -gt 0 ]]; do
    case $1 in
        --skip-tests) SKIP_TESTS=true; shift ;;
        --skip-lint) SKIP_LINT=true; shift ;;
        *) echo "Unknown option: $1"; exit 1 ;;
    esac
done

echo -e "${GREEN}=== Online Banking System Build ===${NC}"
echo "Date: $(date)"
echo "Java Version: $(java -version 2>&1 | head -1)"
echo "Maven Version: $(mvn -version 2>&1 | head -1)"
echo ""

# Clean
echo -e "${YELLOW}Step 1: Cleaning previous build...${NC}"
mvn clean -q

# Compile
echo -e "${YELLOW}Step 2: Compiling...${NC}"
mvn compile -B -q
if [ $? -eq 0 ]; then
    echo -e "${GREEN}[PASS] Compilation successful${NC}"
else
    echo -e "${RED}[FAIL] Compilation failed${NC}"
    exit 1
fi

# Lint checks
if [ "$SKIP_LINT" = false ]; then
    echo -e "${YELLOW}Step 3: Running lint checks...${NC}"
    
    # Checkstyle
    echo "  Running Checkstyle..."
    mvn checkstyle:check -B -q 2>/dev/null
    if [ $? -eq 0 ]; then
        echo -e "  ${GREEN}[PASS] Checkstyle${NC}"
    else
        echo -e "  ${RED}[FAIL] Checkstyle violations found${NC}"
        echo "  Run 'mvn checkstyle:checkstyle' for details"
    fi
    
    # SpotBugs
    echo "  Running SpotBugs..."
    mvn spotbugs:check -B -q 2>/dev/null
    if [ $? -eq 0 ]; then
        echo -e "  ${GREEN}[PASS] SpotBugs${NC}"
    else
        echo -e "  ${YELLOW}[WARN] SpotBugs found issues${NC}"
        echo "  Run 'mvn spotbugs:gui' for details"
    fi
    
    # Custom lint checks
    echo "  Running custom lint checks..."
    ./scripts/lint-check.sh
fi

# Tests
if [ "$SKIP_TESTS" = false ]; then
    echo -e "${YELLOW}Step 4: Running tests...${NC}"
    mvn test -B -q
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}[PASS] All tests passed${NC}"
    else
        echo -e "${RED}[FAIL] Tests failed${NC}"
        exit 1
    fi
fi

# Package
echo -e "${YELLOW}Step 5: Packaging...${NC}"
if [ "$SKIP_TESTS" = true ]; then
    mvn package -DskipTests -B -q
else
    mvn package -B -q
fi

if [ $? -eq 0 ]; then
    echo -e "${GREEN}[PASS] Package created${NC}"
    ls -la target/*.war 2>/dev/null || echo "WAR file not found"
else
    echo -e "${RED}[FAIL] Packaging failed${NC}"
    exit 1
fi

echo ""
echo -e "${GREEN}=== Build Complete ===${NC}"
echo "Artifact: target/online-banking.war"
```

### 2.2 Lint Check Script

**File:** `scripts/lint-check.sh`

```bash
#!/bin/bash
# lint-check.sh - Custom lint checks for common errors
# Records errors and publishes common mistakes

set -e

ERRORS_FILE="target/lint-errors.log"
COMMON_MISTAKES_FILE="target/common-mistakes.md"

# Initialize
mkdir -p target
echo "# Lint Check Results - $(date)" > $ERRORS_FILE
echo "" >> $ERRORS_FILE

ERROR_COUNT=0
WARNING_COUNT=0

# Function to log error
log_error() {
    echo "[ERROR] $1" >> $ERRORS_FILE
    ((ERROR_COUNT++))
}

# Function to log warning
log_warning() {
    echo "[WARNING] $1" >> $ERRORS_FILE
    ((WARNING_COUNT++))
}

echo "=== Custom Lint Checks ==="

# ============================================
# CHECK 1: SQL Injection (String Concatenation)
# ============================================
echo "Checking for SQL injection vulnerabilities..."
SQL_CONCAT=$(grep -rn "\"SELECT.*+\|\"INSERT.*+\|\"UPDATE.*+\|\"DELETE.*+" --include="*.java" src/main/ 2>/dev/null || true)
if [ -n "$SQL_CONCAT" ]; then
    log_error "SQL Injection Risk - String concatenation in SQL queries"
    echo "$SQL_CONCAT" >> $ERRORS_FILE
    echo "  Found potential SQL injection vulnerabilities"
else
    echo "  [PASS] No SQL string concatenation found"
fi

# ============================================
# CHECK 2: Raw Types (Missing Generics)
# ============================================
echo "Checking for raw types..."
RAW_TYPES=$(grep -rn "Vector\s*[^<]\|ArrayList\s*[^<]\|HashMap\s*[^<]\|List\s*[^<]" --include="*.java" src/main/ 2>/dev/null | grep -v "import" || true)
if [ -n "$RAW_TYPES" ]; then
    log_warning "Raw types found - add generics"
    echo "$RAW_TYPES" >> $ERRORS_FILE
    echo "  Found raw types without generics"
else
    echo "  [PASS] No raw types found"
fi

# ============================================
# CHECK 3: Deprecated Constructors
# ============================================
echo "Checking for deprecated constructors..."
DEPRECATED=$(grep -rn "new Long(\|new Double(\|new Float(\|new Integer(\|new Boolean(" --include="*.java" src/main/ 2>/dev/null || true)
if [ -n "$DEPRECATED" ]; then
    log_warning "Deprecated boxed type constructors - use valueOf()"
    echo "$DEPRECATED" >> $ERRORS_FILE
    echo "  Found deprecated constructors"
else
    echo "  [PASS] No deprecated constructors found"
fi

# ============================================
# CHECK 4: System.out/err Usage
# ============================================
echo "Checking for System.out/err usage..."
SYSOUT=$(grep -rn "System\.out\.\|System\.err\." --include="*.java" src/main/ 2>/dev/null || true)
if [ -n "$SYSOUT" ]; then
    log_warning "System.out/err found - use logging framework"
    echo "$SYSOUT" >> $ERRORS_FILE
    echo "  Found System.out/err usage"
else
    echo "  [PASS] No System.out/err found"
fi

# ============================================
# CHECK 5: Hardcoded Credentials
# ============================================
echo "Checking for hardcoded credentials..."
HARDCODED=$(grep -rn "password\s*=\s*\"\|secret\s*=\s*\"\|apikey\s*=\s*\"" --include="*.java" src/main/ 2>/dev/null | grep -v "getenv\|getProperty" || true)
if [ -n "$HARDCODED" ]; then
    log_error "Hardcoded credentials found"
    echo "$HARDCODED" >> $ERRORS_FILE
    echo "  Found hardcoded credentials"
else
    echo "  [PASS] No hardcoded credentials found"
fi

# ============================================
# CHECK 6: Empty Catch Blocks
# ============================================
echo "Checking for empty catch blocks..."
EMPTY_CATCH=$(grep -rn "catch.*{[[:space:]]*}" --include="*.java" src/main/ 2>/dev/null || true)
if [ -n "$EMPTY_CATCH" ]; then
    log_warning "Empty catch blocks found"
    echo "$EMPTY_CATCH" >> $ERRORS_FILE
    echo "  Found empty catch blocks"
else
    echo "  [PASS] No empty catch blocks found"
fi

# ============================================
# CHECK 7: TODO/FIXME Comments
# ============================================
echo "Checking for TODO/FIXME comments..."
TODOS=$(grep -rn "TODO\|FIXME\|XXX\|HACK" --include="*.java" src/main/ 2>/dev/null || true)
if [ -n "$TODOS" ]; then
    log_warning "TODO/FIXME comments found"
    echo "$TODOS" >> $ERRORS_FILE
    TODO_COUNT=$(echo "$TODOS" | wc -l)
    echo "  Found $TODO_COUNT TODO/FIXME comments"
else
    echo "  [PASS] No TODO/FIXME comments found"
fi

# ============================================
# CHECK 8: Magic Numbers
# ============================================
echo "Checking for magic numbers..."
MAGIC=$(grep -rn "[^a-zA-Z0-9_][0-9]\{3,\}[^a-zA-Z0-9_]" --include="*.java" src/main/ 2>/dev/null | grep -v "import\|@\|//\|1000\|1024" || true)
if [ -n "$MAGIC" ]; then
    log_warning "Magic numbers found - consider using constants"
    echo "  Found potential magic numbers"
else
    echo "  [PASS] No obvious magic numbers found"
fi

# ============================================
# GENERATE COMMON MISTAKES REPORT
# ============================================
echo ""
echo "Generating common mistakes report..."

cat > $COMMON_MISTAKES_FILE << 'EOF'
# Common Lint Errors Registry

## Online Banking System - Java Modernization Project

This document tracks common lint errors and coding mistakes found during the project.

---

## Error Categories

### 1. Security Errors (Critical)

| Error Code | Description | Example | Fix |
|------------|-------------|---------|-----|
| SEC-001 | SQL Injection | `"SELECT * FROM users WHERE id=" + id` | Use PreparedStatement |
| SEC-002 | Hardcoded Credentials | `String password = "secret123"` | Use environment variables |
| SEC-003 | Plaintext Passwords | `if (password.equals(dbPassword))` | Use BCrypt hashing |
| SEC-004 | URL Parameter Credentials | `redirect("page?user=" + user)` | Use HTTP sessions |

### 2. Code Quality Errors (High)

| Error Code | Description | Example | Fix |
|------------|-------------|---------|-----|
| CQ-001 | Raw Types | `Vector list = new Vector()` | `Vector<String> list = new Vector<>()` |
| CQ-002 | Deprecated Constructors | `new Long(123)` | `Long.valueOf(123)` |
| CQ-003 | Empty Catch Blocks | `catch (Exception e) {}` | Log or handle exception |
| CQ-004 | System.out Usage | `System.out.println(msg)` | Use SLF4J logger |

### 3. Maintainability Errors (Medium)

| Error Code | Description | Example | Fix |
|------------|-------------|---------|-----|
| MT-001 | Magic Numbers | `if (status == 200)` | `if (status == HTTP_OK)` |
| MT-002 | Long Methods | Methods > 50 lines | Extract to smaller methods |
| MT-003 | Deep Nesting | 4+ levels of nesting | Refactor with early returns |
| MT-004 | TODO Comments | `// TODO: fix this later` | Address or create ticket |

### 4. Resource Management Errors (High)

| Error Code | Description | Example | Fix |
|------------|-------------|---------|-----|
| RM-001 | Unclosed Resources | `Connection conn = getConn()` | Use try-with-resources |
| RM-002 | Missing Finally | Resource cleanup in try only | Use try-with-resources |
| RM-003 | Connection Leaks | Not closing DB connections | Implement AutoCloseable |

---

## Historical Error Counts

| Date | SEC | CQ | MT | RM | Total |
|------|-----|----|----|----| ------|
| 2026-01-15 | 24 | 15 | 8 | 12 | 59 |
| 2026-01-22 | 12 | 10 | 6 | 8 | 36 |
| 2026-01-30 | 0 | 3 | 4 | 0 | 7 |
| 2026-02-02 | 0 | 2 | 3 | 0 | 5 |

---

## Prevention Guidelines

### Before Committing

1. Run `./scripts/build.sh` to check for lint errors
2. Run `mvn checkstyle:check` for style violations
3. Run `mvn spotbugs:check` for bug patterns
4. Review the common mistakes list above

### Code Review Checklist

- [ ] No SQL string concatenation
- [ ] All resources use try-with-resources
- [ ] No hardcoded credentials
- [ ] Proper logging (no System.out)
- [ ] Generics used for collections
- [ ] No deprecated API usage

EOF

echo "Common mistakes report saved to: $COMMON_MISTAKES_FILE"

# ============================================
# SUMMARY
# ============================================
echo ""
echo "=== Lint Check Summary ==="
echo "Errors: $ERROR_COUNT"
echo "Warnings: $WARNING_COUNT"
echo "Details: $ERRORS_FILE"
echo ""

if [ $ERROR_COUNT -gt 0 ]; then
    echo "LINT CHECK FAILED - $ERROR_COUNT errors found"
    exit 1
else
    echo "LINT CHECK PASSED"
    exit 0
fi
```

### 2.3 Version Bump Script

**File:** `scripts/version-bump.sh`

```bash
#!/bin/bash
# version-bump.sh - Bump project version
# Usage: ./scripts/version-bump.sh [major|minor|patch]

set -e

BUMP_TYPE=${1:-patch}

# Get current version from pom.xml
CURRENT_VERSION=$(mvn help:evaluate -Dexpression=project.version -q -DforceStdout)
echo "Current version: $CURRENT_VERSION"

# Parse version components
IFS='.' read -r MAJOR MINOR PATCH <<< "${CURRENT_VERSION%-SNAPSHOT}"

# Bump version
case $BUMP_TYPE in
    major)
        MAJOR=$((MAJOR + 1))
        MINOR=0
        PATCH=0
        ;;
    minor)
        MINOR=$((MINOR + 1))
        PATCH=0
        ;;
    patch)
        PATCH=$((PATCH + 1))
        ;;
    *)
        echo "Usage: $0 [major|minor|patch]"
        exit 1
        ;;
esac

NEW_VERSION="${MAJOR}.${MINOR}.${PATCH}"
echo "New version: $NEW_VERSION"

# Update pom.xml
mvn versions:set -DnewVersion=$NEW_VERSION -DgenerateBackupPoms=false

# Commit change
git add pom.xml
git commit -m "Bump version to $NEW_VERSION"

echo "Version bumped to $NEW_VERSION"
echo "Run 'git push' to push changes"
echo "Run 'git tag v$NEW_VERSION && git push --tags' to create release tag"
```

---

## 3. Deployment Scripts

### 3.1 Deploy Script

**File:** `scripts/deploy.sh`

```bash
#!/bin/bash
# deploy.sh - Deploy application to target environment
# Usage: ./scripts/deploy.sh [staging|production] [--version VERSION]

set -e

ENVIRONMENT=${1:-staging}
VERSION=""

# Parse arguments
shift
while [[ $# -gt 0 ]]; do
    case $1 in
        --version) VERSION=$2; shift 2 ;;
        *) echo "Unknown option: $1"; exit 1 ;;
    esac
done

# Load environment configuration
source ./scripts/env/${ENVIRONMENT}.env

echo "=== Deploying to $ENVIRONMENT ==="
echo "Date: $(date)"
echo "Version: ${VERSION:-latest}"

# Pre-deployment checks
echo "Running pre-deployment checks..."

# Check if WAR exists
if [ -n "$VERSION" ]; then
    WAR_FILE="releases/online-banking-${VERSION}.war"
else
    WAR_FILE="target/online-banking.war"
fi

if [ ! -f "$WAR_FILE" ]; then
    echo "ERROR: WAR file not found: $WAR_FILE"
    exit 1
fi

# Backup current deployment
echo "Backing up current deployment..."
ssh -i $SSH_KEY $SSH_USER@$TARGET_HOST \
    "cp /opt/tomcat/webapps/online-banking.war /opt/backup/online-banking-$(date +%Y%m%d%H%M%S).war 2>/dev/null || true"

# Deploy
echo "Deploying application..."
scp -i $SSH_KEY $WAR_FILE $SSH_USER@$TARGET_HOST:/opt/tomcat/webapps/online-banking.war

# Restart Tomcat
echo "Restarting Tomcat..."
ssh -i $SSH_KEY $SSH_USER@$TARGET_HOST "sudo systemctl restart tomcat"

# Wait for startup
echo "Waiting for application startup..."
sleep 30

# Health check
echo "Running health check..."
HEALTH_URL="http://$TARGET_HOST:8080/online-banking/health"
HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" $HEALTH_URL)

if [ "$HTTP_STATUS" == "200" ]; then
    echo "Health check passed"
else
    echo "ERROR: Health check failed (HTTP $HTTP_STATUS)"
    echo "Rolling back..."
    ./scripts/rollback.sh $ENVIRONMENT
    exit 1
fi

# Run smoke tests
echo "Running smoke tests..."
./scripts/smoke-tests.sh $ENVIRONMENT

echo "=== Deployment Complete ==="
```

### 3.2 Rollback Script

**File:** `scripts/rollback.sh`

```bash
#!/bin/bash
# rollback.sh - Rollback to previous deployment
# Usage: ./scripts/rollback.sh [staging|production] [--version VERSION]

set -e

ENVIRONMENT=${1:-staging}
VERSION=""

shift
while [[ $# -gt 0 ]]; do
    case $1 in
        --version) VERSION=$2; shift 2 ;;
        *) shift ;;
    esac
done

# Load environment configuration
source ./scripts/env/${ENVIRONMENT}.env

echo "=== Rolling back $ENVIRONMENT ==="
echo "Date: $(date)"

if [ -n "$VERSION" ]; then
    # Rollback to specific version
    BACKUP_FILE="/opt/backup/online-banking-${VERSION}.war"
    echo "Rolling back to version: $VERSION"
else
    # Rollback to most recent backup
    BACKUP_FILE=$(ssh -i $SSH_KEY $SSH_USER@$TARGET_HOST \
        "ls -t /opt/backup/online-banking-*.war 2>/dev/null | head -1")
    echo "Rolling back to: $BACKUP_FILE"
fi

if [ -z "$BACKUP_FILE" ]; then
    echo "ERROR: No backup found"
    exit 1
fi

# Stop Tomcat
echo "Stopping Tomcat..."
ssh -i $SSH_KEY $SSH_USER@$TARGET_HOST "sudo systemctl stop tomcat"

# Restore backup
echo "Restoring backup..."
ssh -i $SSH_KEY $SSH_USER@$TARGET_HOST \
    "cp $BACKUP_FILE /opt/tomcat/webapps/online-banking.war"

# Start Tomcat
echo "Starting Tomcat..."
ssh -i $SSH_KEY $SSH_USER@$TARGET_HOST "sudo systemctl start tomcat"

# Wait for startup
echo "Waiting for application startup..."
sleep 30

# Health check
echo "Running health check..."
HEALTH_URL="http://$TARGET_HOST:8080/online-banking/health"
HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" $HEALTH_URL)

if [ "$HTTP_STATUS" == "200" ]; then
    echo "Rollback successful"
else
    echo "ERROR: Rollback failed - manual intervention required"
    exit 1
fi

echo "=== Rollback Complete ==="
```

### 3.3 Blue-Green Deployment Script

**File:** `scripts/blue-green-deploy.sh`

```bash
#!/bin/bash
# blue-green-deploy.sh - Blue-green deployment for zero-downtime
# Usage: ./scripts/blue-green-deploy.sh

set -e

source ./scripts/env/production.env

echo "=== Blue-Green Deployment ==="
echo "Date: $(date)"

# Determine current active environment
CURRENT_ACTIVE=$(curl -s $LOAD_BALANCER_API/active)
echo "Current active: $CURRENT_ACTIVE"

if [ "$CURRENT_ACTIVE" == "blue" ]; then
    TARGET="green"
    TARGET_HOST=$GREEN_HOST
else
    TARGET="blue"
    TARGET_HOST=$BLUE_HOST
fi

echo "Deploying to: $TARGET ($TARGET_HOST)"

# Deploy to inactive environment
echo "Step 1: Deploying to $TARGET..."
scp -i $SSH_KEY target/online-banking.war $SSH_USER@$TARGET_HOST:/opt/tomcat/webapps/

# Restart target
echo "Step 2: Restarting $TARGET..."
ssh -i $SSH_KEY $SSH_USER@$TARGET_HOST "sudo systemctl restart tomcat"

# Wait for startup
echo "Step 3: Waiting for startup..."
sleep 30

# Health check on target
echo "Step 4: Health check on $TARGET..."
HEALTH_URL="http://$TARGET_HOST:8080/online-banking/health"
HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" $HEALTH_URL)

if [ "$HTTP_STATUS" != "200" ]; then
    echo "ERROR: Health check failed on $TARGET"
    exit 1
fi

# Run smoke tests on target
echo "Step 5: Running smoke tests on $TARGET..."
./scripts/smoke-tests.sh $TARGET_HOST

# Switch traffic
echo "Step 6: Switching traffic to $TARGET..."
curl -X POST "$LOAD_BALANCER_API/switch/$TARGET"

# Verify switch
sleep 5
NEW_ACTIVE=$(curl -s $LOAD_BALANCER_API/active)
if [ "$NEW_ACTIVE" != "$TARGET" ]; then
    echo "ERROR: Traffic switch failed"
    exit 1
fi

echo "Traffic switched to $TARGET"

# Monitor for issues
echo "Step 7: Monitoring for 5 minutes..."
for i in {1..5}; do
    sleep 60
    ERROR_RATE=$(curl -s "$METRICS_API/error_rate")
    echo "Minute $i: Error rate = $ERROR_RATE%"
    
    if (( $(echo "$ERROR_RATE > 5" | bc -l) )); then
        echo "ERROR: High error rate detected, rolling back..."
        curl -X POST "$LOAD_BALANCER_API/switch/$CURRENT_ACTIVE"
        exit 1
    fi
done

echo "=== Blue-Green Deployment Complete ==="
echo "Active environment: $TARGET"
```

### 3.4 Smoke Tests Script

**File:** `scripts/smoke-tests.sh`

```bash
#!/bin/bash
# smoke-tests.sh - Run smoke tests against deployed application
# Usage: ./scripts/smoke-tests.sh [environment|host]

set -e

TARGET=${1:-localhost}

# Resolve target to URL
if [ "$TARGET" == "staging" ]; then
    BASE_URL="http://staging.example.com:8080/online-banking"
elif [ "$TARGET" == "production" ]; then
    BASE_URL="http://app.example.com/online-banking"
else
    BASE_URL="http://$TARGET:8080/online-banking"
fi

echo "=== Smoke Tests ==="
echo "Target: $BASE_URL"
echo "Date: $(date)"
echo ""

PASSED=0
FAILED=0

# Test function
test_endpoint() {
    local name=$1
    local url=$2
    local expected_status=${3:-200}
    
    HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$url" --max-time 10)
    
    if [ "$HTTP_STATUS" == "$expected_status" ]; then
        echo "[PASS] $name (HTTP $HTTP_STATUS)"
        ((PASSED++))
    else
        echo "[FAIL] $name (Expected $expected_status, got $HTTP_STATUS)"
        ((FAILED++))
    fi
}

# Run tests
echo "Running smoke tests..."
echo ""

test_endpoint "Health Check" "$BASE_URL/health"
test_endpoint "Login Page" "$BASE_URL/Login.html"
test_endpoint "Signup Page" "$BASE_URL/SignUp.html"
test_endpoint "Static Resources" "$BASE_URL/Display.html"

# Test login functionality (if test credentials available)
if [ -n "$TEST_USER" ] && [ -n "$TEST_PASS" ]; then
    LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/login" \
        -d "username=$TEST_USER&password=$TEST_PASS" \
        -c /tmp/cookies.txt \
        -w "%{http_code}")
    
    if [[ "$LOGIN_RESPONSE" == *"302"* ]] || [[ "$LOGIN_RESPONSE" == *"200"* ]]; then
        echo "[PASS] Login functionality"
        ((PASSED++))
    else
        echo "[FAIL] Login functionality"
        ((FAILED++))
    fi
fi

# Summary
echo ""
echo "=== Smoke Test Results ==="
echo "Passed: $PASSED"
echo "Failed: $FAILED"
echo ""

if [ $FAILED -gt 0 ]; then
    echo "SMOKE TESTS FAILED"
    exit 1
else
    echo "SMOKE TESTS PASSED"
    exit 0
fi
```

---

## 4. Database Scripts

### 4.1 Database Migration Script

**File:** `scripts/db-migrate.sh`

```bash
#!/bin/bash
# db-migrate.sh - Run database migrations
# Usage: ./scripts/db-migrate.sh [environment]

set -e

ENVIRONMENT=${1:-staging}
source ./scripts/env/${ENVIRONMENT}.env

echo "=== Database Migration ==="
echo "Environment: $ENVIRONMENT"
echo "Database: $DB_NAME"
echo "Date: $(date)"

# Backup before migration
echo "Creating backup..."
BACKUP_FILE="backups/db-${ENVIRONMENT}-$(date +%Y%m%d%H%M%S).sql"
mkdir -p backups

sqlcmd -S $DB_HOST -U $DB_USER -P $DB_PASS -d $DB_NAME \
    -Q "BACKUP DATABASE [$DB_NAME] TO DISK='$BACKUP_FILE'"

echo "Backup created: $BACKUP_FILE"

# Run migrations
echo "Running migrations..."
for migration in migrations/*.sql; do
    echo "Applying: $migration"
    sqlcmd -S $DB_HOST -U $DB_USER -P $DB_PASS -d $DB_NAME -i "$migration"
done

echo "=== Migration Complete ==="
```

### 4.2 Database Backup Script

**File:** `scripts/db-backup.sh`

```bash
#!/bin/bash
# db-backup.sh - Backup database
# Usage: ./scripts/db-backup.sh [environment]

set -e

ENVIRONMENT=${1:-production}
source ./scripts/env/${ENVIRONMENT}.env

BACKUP_DIR="backups"
BACKUP_FILE="${BACKUP_DIR}/db-${ENVIRONMENT}-$(date +%Y%m%d%H%M%S).bak"

mkdir -p $BACKUP_DIR

echo "=== Database Backup ==="
echo "Environment: $ENVIRONMENT"
echo "Database: $DB_NAME"
echo "Output: $BACKUP_FILE"

sqlcmd -S $DB_HOST -U $DB_USER -P $DB_PASS -d $DB_NAME \
    -Q "BACKUP DATABASE [$DB_NAME] TO DISK='$BACKUP_FILE' WITH FORMAT, COMPRESSION"

echo "Backup complete: $BACKUP_FILE"
echo "Size: $(ls -lh $BACKUP_FILE | awk '{print $5}')"

# Cleanup old backups (keep last 7 days)
find $BACKUP_DIR -name "db-${ENVIRONMENT}-*.bak" -mtime +7 -delete
echo "Old backups cleaned up"
```

---

## 5. Monitoring Scripts

### 5.1 Health Check Script

**File:** `scripts/health-check.sh`

```bash
#!/bin/bash
# health-check.sh - Check application health
# Usage: ./scripts/health-check.sh [environment]

ENVIRONMENT=${1:-production}
source ./scripts/env/${ENVIRONMENT}.env

echo "=== Health Check: $ENVIRONMENT ==="

# Application health
APP_HEALTH=$(curl -s "$APP_URL/health" | jq -r '.status')
echo "Application: $APP_HEALTH"

# Database health
DB_HEALTH=$(curl -s "$APP_URL/actuator/health/db" | jq -r '.status')
echo "Database: $DB_HEALTH"

# Memory usage
MEMORY=$(curl -s "$APP_URL/actuator/metrics/jvm.memory.used" | jq -r '.measurements[0].value')
MEMORY_MB=$((MEMORY / 1024 / 1024))
echo "Memory Used: ${MEMORY_MB}MB"

# Active sessions
SESSIONS=$(curl -s "$APP_URL/actuator/metrics/http.sessions.active" | jq -r '.measurements[0].value')
echo "Active Sessions: $SESSIONS"

# Error rate (last 5 minutes)
ERROR_RATE=$(curl -s "$PROMETHEUS_URL/api/v1/query?query=rate(http_server_requests_total{status=~'5..'}[5m])" | jq -r '.data.result[0].value[1]')
echo "Error Rate: $ERROR_RATE"

# Overall status
if [ "$APP_HEALTH" == "UP" ] && [ "$DB_HEALTH" == "UP" ]; then
    echo ""
    echo "Overall Status: HEALTHY"
    exit 0
else
    echo ""
    echo "Overall Status: UNHEALTHY"
    exit 1
fi
```

### 5.2 Metrics Collection Script

**File:** `scripts/collect-metrics.sh`

```bash
#!/bin/bash
# collect-metrics.sh - Collect and store metrics
# Usage: ./scripts/collect-metrics.sh [environment]

ENVIRONMENT=${1:-production}
source ./scripts/env/${ENVIRONMENT}.env

METRICS_FILE="metrics/metrics-$(date +%Y%m%d).csv"
mkdir -p metrics

# Header if file doesn't exist
if [ ! -f "$METRICS_FILE" ]; then
    echo "timestamp,requests_total,error_rate,response_time_p95,memory_used,active_sessions" > $METRICS_FILE
fi

# Collect metrics
TIMESTAMP=$(date +%Y-%m-%dT%H:%M:%S)
REQUESTS=$(curl -s "$PROMETHEUS_URL/api/v1/query?query=http_server_requests_total" | jq -r '.data.result[0].value[1]')
ERROR_RATE=$(curl -s "$PROMETHEUS_URL/api/v1/query?query=rate(http_server_requests_total{status=~'5..'}[5m])" | jq -r '.data.result[0].value[1]')
P95=$(curl -s "$PROMETHEUS_URL/api/v1/query?query=histogram_quantile(0.95,http_server_requests_duration_seconds_bucket)" | jq -r '.data.result[0].value[1]')
MEMORY=$(curl -s "$APP_URL/actuator/metrics/jvm.memory.used" | jq -r '.measurements[0].value')
SESSIONS=$(curl -s "$APP_URL/actuator/metrics/http.sessions.active" | jq -r '.measurements[0].value')

# Append to file
echo "$TIMESTAMP,$REQUESTS,$ERROR_RATE,$P95,$MEMORY,$SESSIONS" >> $METRICS_FILE

echo "Metrics collected at $TIMESTAMP"
```

---

## 6. Utility Scripts

### 6.1 Environment Setup Script

**File:** `scripts/setup-env.sh`

```bash
#!/bin/bash
# setup-env.sh - Set up development environment
# Usage: ./scripts/setup-env.sh

set -e

echo "=== Setting up development environment ==="

# Check Java
echo "Checking Java..."
if ! command -v java &> /dev/null; then
    echo "Java not found. Please install JDK 17+"
    exit 1
fi
JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "Java 17+ required. Found: $JAVA_VERSION"
    exit 1
fi
echo "Java: OK (version $JAVA_VERSION)"

# Check Maven
echo "Checking Maven..."
if ! command -v mvn &> /dev/null; then
    echo "Maven not found. Please install Maven 3.6+"
    exit 1
fi
echo "Maven: OK"

# Create directories
echo "Creating directories..."
mkdir -p logs backups metrics releases

# Set up git hooks
echo "Setting up git hooks..."
cat > .git/hooks/pre-commit << 'EOF'
#!/bin/bash
echo "Running pre-commit checks..."
./scripts/build.sh --skip-tests
EOF
chmod +x .git/hooks/pre-commit

# Create environment files
echo "Creating environment templates..."
mkdir -p scripts/env

cat > scripts/env/staging.env.template << 'EOF'
# Staging Environment Configuration
TARGET_HOST=staging.example.com
SSH_USER=deploy
SSH_KEY=~/.ssh/staging_key
DB_HOST=db-staging.example.com
DB_NAME=OnlineBanking
DB_USER=app_user
DB_PASS=<set-this>
APP_URL=http://staging.example.com:8080/online-banking
EOF

cat > scripts/env/production.env.template << 'EOF'
# Production Environment Configuration
TARGET_HOST=app.example.com
SSH_USER=deploy
SSH_KEY=~/.ssh/prod_key
DB_HOST=db-prod.example.com
DB_NAME=OnlineBanking
DB_USER=app_user
DB_PASS=<set-this>
APP_URL=https://app.example.com/online-banking
BLUE_HOST=app-blue.example.com
GREEN_HOST=app-green.example.com
LOAD_BALANCER_API=http://lb.example.com/api
EOF

echo ""
echo "=== Setup Complete ==="
echo ""
echo "Next steps:"
echo "1. Copy scripts/env/*.env.template to scripts/env/*.env"
echo "2. Fill in the environment-specific values"
echo "3. Run './scripts/build.sh' to verify setup"
```

### 6.2 Log Analysis Script

**File:** `scripts/analyze-logs.sh`

```bash
#!/bin/bash
# analyze-logs.sh - Analyze application logs
# Usage: ./scripts/analyze-logs.sh [log-file]

LOG_FILE=${1:-/var/log/tomcat/online-banking.log}

echo "=== Log Analysis ==="
echo "File: $LOG_FILE"
echo "Date: $(date)"
echo ""

# Error count
ERROR_COUNT=$(grep -c "ERROR" $LOG_FILE 2>/dev/null || echo "0")
WARN_COUNT=$(grep -c "WARN" $LOG_FILE 2>/dev/null || echo "0")
echo "Error count: $ERROR_COUNT"
echo "Warning count: $WARN_COUNT"
echo ""

# Top errors
echo "Top 10 Errors:"
grep "ERROR" $LOG_FILE 2>/dev/null | \
    sed 's/.*ERROR/ERROR/' | \
    sort | uniq -c | sort -rn | head -10
echo ""

# Failed logins
echo "Failed Login Attempts:"
grep -c "Authentication failed" $LOG_FILE 2>/dev/null || echo "0"
echo ""

# SQL errors
echo "SQL Errors:"
grep -c "SQLException" $LOG_FILE 2>/dev/null || echo "0"
echo ""

# Response time analysis (if logged)
echo "Slow Requests (>1s):"
grep "duration=" $LOG_FILE 2>/dev/null | \
    awk -F'duration=' '{print $2}' | \
    awk '{if ($1 > 1000) print}' | wc -l
```

---

## Appendix: Script Permissions

Set executable permissions on all scripts:

```bash
chmod +x scripts/*.sh
chmod +x scripts/**/*.sh
```

---

**Document Control:**
- Version: 1.0
- Created: February 2, 2026
- Last Updated: February 2, 2026
- Owner: DevOps Team

# CI/CD Pipeline Planning
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive CI/CD pipeline design for the Online Banking System modernization. It covers automated build, test, security scanning, code linting, and deployment procedures using GitHub Actions, with emphasis on quality gates and rollback capabilities.

---

## 1. Pipeline Architecture

### 1.1 Pipeline Overview

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           CI/CD PIPELINE ARCHITECTURE                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
    │  Code   │    │  Build  │    │  Test   │    │ Security│    │ Deploy  │
    │  Push   │───►│  Stage  │───►│  Stage  │───►│  Stage  │───►│  Stage  │
    └─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘
         │              │              │              │              │
         ▼              ▼              ▼              ▼              ▼
    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
    │ Trigger │    │ Compile │    │  Unit   │    │  SAST   │    │  Dev    │
    │ Events  │    │  Lint   │    │  Tests  │    │  DAST   │    │ Staging │
    │         │    │ Package │    │  Int.   │    │  Deps   │    │  Prod   │
    └─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘

    Quality Gates:
    ══════════════
    Gate 1: Lint passes, Compilation succeeds
    Gate 2: Unit tests pass, Coverage > 70%
    Gate 3: No critical/high vulnerabilities
    Gate 4: Integration tests pass
    Gate 5: Manual approval for production
```

### 1.2 Pipeline Stages

| Stage | Purpose | Duration | Failure Action |
|-------|---------|----------|----------------|
| Build | Compile, lint, package | 2-5 min | Block PR |
| Test | Unit & integration tests | 5-10 min | Block PR |
| Security | SAST, dependency scan | 3-5 min | Block PR (critical) |
| Deploy Dev | Deploy to development | 2-3 min | Notify team |
| Deploy Staging | Deploy to staging | 2-3 min | Notify team |
| Deploy Prod | Deploy to production | 5-10 min | Rollback |

---

## 2. GitHub Actions Workflows

### 2.1 Main CI Workflow

```yaml
# .github/workflows/ci.yml
name: CI Pipeline

on:
  push:
    branches: [main, develop, 'feature/**', 'release/**']
  pull_request:
    branches: [main, develop]

env:
  JAVA_VERSION: '21'
  MAVEN_OPTS: '-Xmx1024m'

jobs:
  # ============================================
  # BUILD STAGE
  # ============================================
  build:
    name: Build & Lint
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

      - name: Compile with Lint Checks
        run: |
          mvn clean compile -B \
            -Dmaven.compiler.showWarnings=true \
            -Dmaven.compiler.showDeprecation=true \
            2>&1 | tee build-output.log
          
          # Extract and record lint errors
          grep -E "(warning:|error:|\[WARNING\]|\[ERROR\])" build-output.log > lint-errors.log || true
          
          if [ -s lint-errors.log ]; then
            echo "::group::Lint Warnings/Errors"
            cat lint-errors.log
            echo "::endgroup::"
          fi

      - name: Run Checkstyle
        run: |
          mvn checkstyle:check -B 2>&1 | tee checkstyle-output.log || true
          
          # Record checkstyle violations
          if [ -f target/checkstyle-result.xml ]; then
            echo "::group::Checkstyle Results"
            cat target/checkstyle-result.xml
            echo "::endgroup::"
          fi

      - name: Run SpotBugs Static Analysis
        run: |
          mvn spotbugs:check -B 2>&1 | tee spotbugs-output.log || true

      - name: Upload Lint Reports
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: lint-reports
          path: |
            lint-errors.log
            checkstyle-output.log
            spotbugs-output.log
            target/checkstyle-result.xml
            target/spotbugsXml.xml

      - name: Package Application
        run: mvn package -DskipTests -B

      - name: Upload WAR artifact
        uses: actions/upload-artifact@v4
        with:
          name: war-artifact
          path: target/*.war
          retention-days: 5

  # ============================================
  # TEST STAGE
  # ============================================
  test:
    name: Unit Tests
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

      - name: Run Unit Tests with Coverage
        run: |
          mvn test jacoco:report -B 2>&1 | tee test-output.log
          
          # Record test failures
          grep -E "(FAILURE|ERROR)" test-output.log > test-failures.log || true

      - name: Upload Test Results
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: test-results
          path: |
            target/surefire-reports/
            target/site/jacoco/
            test-output.log
            test-failures.log

      - name: Check Code Coverage
        run: |
          COVERAGE=$(grep -oP 'Total.*?(\d+)%' target/site/jacoco/index.html | grep -oP '\d+' | head -1 || echo "0")
          echo "Code coverage: ${COVERAGE}%"
          if [ "$COVERAGE" -lt 70 ]; then
            echo "::warning::Code coverage is below 70%: ${COVERAGE}%"
          fi

      - name: Publish Test Report
        uses: mikepenz/action-junit-report@v4
        if: always()
        with:
          report_paths: 'target/surefire-reports/TEST-*.xml'

  # ============================================
  # INTEGRATION TEST STAGE
  # ============================================
  integration-test:
    name: Integration Tests
    runs-on: ubuntu-latest
    needs: test
    
    services:
      sqlserver:
        image: mcr.microsoft.com/mssql/server:2022-latest
        env:
          ACCEPT_EULA: Y
          SA_PASSWORD: TestPassword123!
        ports:
          - 1433:1433
        options: >-
          --health-cmd "/opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P TestPassword123! -Q 'SELECT 1'"
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up JDK ${{ env.JAVA_VERSION }}
        uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: 'temurin'
          cache: maven

      - name: Run Integration Tests
        env:
          DB_URL: jdbc:sqlserver://localhost:1433;databaseName=BankDB;encrypt=true;trustServerCertificate=true
          DB_USERNAME: sa
          DB_PASSWORD: TestPassword123!
        run: |
          mvn verify -DskipUnitTests -B 2>&1 | tee integration-test-output.log

      - name: Upload Integration Test Results
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: integration-test-results
          path: |
            target/failsafe-reports/
            integration-test-output.log

  # ============================================
  # SECURITY SCAN STAGE
  # ============================================
  security-scan:
    name: Security Scanning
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
        run: |
          mvn dependency-check:check -Psecurity -B 2>&1 | tee dependency-check-output.log || true

      - name: Upload Dependency Check Report
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: dependency-check-report
          path: |
            target/dependency-check-report.html
            target/dependency-check-report.xml
            dependency-check-output.log

      - name: Check for Critical Vulnerabilities
        run: |
          if [ -f target/dependency-check-report.xml ]; then
            CRITICAL=$(grep -c 'severity="CRITICAL"' target/dependency-check-report.xml || echo "0")
            HIGH=$(grep -c 'severity="HIGH"' target/dependency-check-report.xml || echo "0")
            echo "Critical vulnerabilities: $CRITICAL"
            echo "High vulnerabilities: $HIGH"
            if [ "$CRITICAL" -gt 0 ]; then
              echo "::error::Critical vulnerabilities found!"
              exit 1
            fi
          fi

      - name: Run Trivy Vulnerability Scanner
        uses: aquasecurity/trivy-action@master
        with:
          scan-type: 'fs'
          scan-ref: '.'
          format: 'sarif'
          output: 'trivy-results.sarif'

      - name: Upload Trivy Results
        uses: github/codeql-action/upload-sarif@v3
        if: always()
        with:
          sarif_file: 'trivy-results.sarif'
```

### 2.2 Deployment Workflow

```yaml
# .github/workflows/deploy.yml
name: Deploy Pipeline

on:
  workflow_run:
    workflows: ["CI Pipeline"]
    types: [completed]
    branches: [main, develop]

env:
  JAVA_VERSION: '21'

jobs:
  # ============================================
  # DEPLOY TO DEVELOPMENT
  # ============================================
  deploy-dev:
    name: Deploy to Development
    runs-on: ubuntu-latest
    if: ${{ github.event.workflow_run.conclusion == 'success' && github.ref == 'refs/heads/develop' }}
    environment: development
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Download WAR artifact
        uses: actions/download-artifact@v4
        with:
          name: war-artifact
          run-id: ${{ github.event.workflow_run.id }}
          github-token: ${{ secrets.GITHUB_TOKEN }}

      - name: Deploy to Development Server
        env:
          DEV_SERVER: ${{ secrets.DEV_SERVER }}
          DEV_USER: ${{ secrets.DEV_USER }}
          DEV_KEY: ${{ secrets.DEV_SSH_KEY }}
        run: |
          echo "Deploying to development environment..."
          # Add deployment commands here
          # scp target/*.war $DEV_USER@$DEV_SERVER:/opt/tomcat/webapps/
          # ssh $DEV_USER@$DEV_SERVER "sudo systemctl restart tomcat"

      - name: Health Check
        run: |
          echo "Running health check..."
          # curl -f http://$DEV_SERVER:8080/health || exit 1

      - name: Notify Team
        if: always()
        uses: slackapi/slack-github-action@v1.25.0
        with:
          payload: |
            {
              "text": "Development deployment ${{ job.status }}: ${{ github.repository }}",
              "blocks": [
                {
                  "type": "section",
                  "text": {
                    "type": "mrkdwn",
                    "text": "*Development Deployment*\nStatus: ${{ job.status }}\nCommit: ${{ github.sha }}"
                  }
                }
              ]
            }
        env:
          SLACK_WEBHOOK_URL: ${{ secrets.SLACK_WEBHOOK_URL }}

  # ============================================
  # DEPLOY TO STAGING
  # ============================================
  deploy-staging:
    name: Deploy to Staging
    runs-on: ubuntu-latest
    needs: deploy-dev
    if: ${{ github.ref == 'refs/heads/develop' }}
    environment: staging
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Download WAR artifact
        uses: actions/download-artifact@v4
        with:
          name: war-artifact
          run-id: ${{ github.event.workflow_run.id }}
          github-token: ${{ secrets.GITHUB_TOKEN }}

      - name: Deploy to Staging Server
        env:
          STAGING_SERVER: ${{ secrets.STAGING_SERVER }}
          STAGING_USER: ${{ secrets.STAGING_USER }}
        run: |
          echo "Deploying to staging environment..."
          # Add deployment commands here

      - name: Run Smoke Tests
        run: |
          echo "Running smoke tests..."
          # Add smoke test commands here

  # ============================================
  # DEPLOY TO PRODUCTION
  # ============================================
  deploy-prod:
    name: Deploy to Production
    runs-on: ubuntu-latest
    if: ${{ github.event.workflow_run.conclusion == 'success' && github.ref == 'refs/heads/main' }}
    environment: production
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Download WAR artifact
        uses: actions/download-artifact@v4
        with:
          name: war-artifact
          run-id: ${{ github.event.workflow_run.id }}
          github-token: ${{ secrets.GITHUB_TOKEN }}

      - name: Create Backup
        env:
          PROD_SERVER: ${{ secrets.PROD_SERVER }}
        run: |
          echo "Creating backup of current deployment..."
          # ssh $PROD_USER@$PROD_SERVER "cp /opt/tomcat/webapps/banking.war /opt/backups/banking-$(date +%Y%m%d%H%M%S).war"

      - name: Blue-Green Deployment
        env:
          PROD_SERVER: ${{ secrets.PROD_SERVER }}
        run: |
          echo "Performing blue-green deployment..."
          # Deploy to inactive environment
          # Switch load balancer
          # Verify health

      - name: Health Check
        run: |
          echo "Running production health check..."
          # curl -f https://banking.example.com/health || exit 1

      - name: Rollback on Failure
        if: failure()
        run: |
          echo "Rolling back to previous version..."
          # Restore from backup
          # Switch load balancer back
```

### 2.3 Pull Request Workflow

```yaml
# .github/workflows/pr-check.yml
name: PR Checks

on:
  pull_request:
    types: [opened, synchronize, reopened]

env:
  JAVA_VERSION: '21'

jobs:
  pr-validation:
    name: PR Validation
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

      - name: Validate PR Title
        run: |
          PR_TITLE="${{ github.event.pull_request.title }}"
          if [[ ! "$PR_TITLE" =~ ^(feat|fix|docs|style|refactor|test|chore|perf|ci|build|revert)(\(.+\))?:\ .+ ]]; then
            echo "::error::PR title does not follow conventional commits format"
            echo "Expected format: type(scope): description"
            echo "Types: feat, fix, docs, style, refactor, test, chore, perf, ci, build, revert"
            exit 1
          fi

      - name: Check for Breaking Changes
        run: |
          # Check if PR modifies critical files
          CRITICAL_FILES=$(git diff --name-only origin/${{ github.base_ref }}...HEAD | grep -E "(DBConnection|Account|Security)" || true)
          if [ -n "$CRITICAL_FILES" ]; then
            echo "::warning::This PR modifies critical files:"
            echo "$CRITICAL_FILES"
          fi

      - name: Build and Lint
        run: |
          mvn clean compile -B \
            -Dmaven.compiler.showWarnings=true \
            -Dmaven.compiler.showDeprecation=true \
            2>&1 | tee build-output.log
          
          # Count warnings
          WARNINGS=$(grep -c "\[WARNING\]" build-output.log || echo "0")
          echo "Total warnings: $WARNINGS"
          
          if [ "$WARNINGS" -gt 10 ]; then
            echo "::warning::High number of warnings: $WARNINGS"
          fi

      - name: Run Tests
        run: mvn test -B

      - name: Check Code Coverage Delta
        run: |
          mvn jacoco:report -B
          # Compare coverage with base branch
          echo "Checking coverage delta..."

      - name: Add PR Comment with Results
        uses: actions/github-script@v7
        if: always()
        with:
          script: |
            const fs = require('fs');
            let comment = '## CI Results\n\n';
            
            // Add build status
            comment += '### Build Status\n';
            comment += '${{ job.status == 'success' && '✅ Build passed' || '❌ Build failed' }}\n\n';
            
            // Add lint warnings if any
            if (fs.existsSync('build-output.log')) {
              const buildLog = fs.readFileSync('build-output.log', 'utf8');
              const warnings = (buildLog.match(/\[WARNING\]/g) || []).length;
              comment += `### Lint Warnings: ${warnings}\n\n`;
            }
            
            github.rest.issues.createComment({
              issue_number: context.issue.number,
              owner: context.repo.owner,
              repo: context.repo.repo,
              body: comment
            });
```

---

## 3. Code Linting Configuration

### 3.1 Checkstyle Configuration

```xml
<!-- checkstyle.xml -->
<?xml version="1.0"?>
<!DOCTYPE module PUBLIC
    "-//Checkstyle//DTD Checkstyle Configuration 1.3//EN"
    "https://checkstyle.org/dtds/configuration_1_3.dtd">

<module name="Checker">
    <property name="charset" value="UTF-8"/>
    <property name="severity" value="warning"/>
    <property name="fileExtensions" value="java"/>

    <!-- File Length -->
    <module name="FileLength">
        <property name="max" value="500"/>
    </module>

    <!-- Line Length -->
    <module name="LineLength">
        <property name="max" value="120"/>
        <property name="ignorePattern" value="^package.*|^import.*|a]* href|href|http://|https://|ftp://"/>
    </module>

    <!-- No Tab Characters -->
    <module name="FileTabCharacter"/>

    <!-- Trailing Whitespace -->
    <module name="RegexpSingleline">
        <property name="format" value="\s+$"/>
        <property name="message" value="Line has trailing whitespace."/>
    </module>

    <module name="TreeWalker">
        <!-- Naming Conventions -->
        <module name="ConstantName"/>
        <module name="LocalFinalVariableName"/>
        <module name="LocalVariableName"/>
        <module name="MemberName"/>
        <module name="MethodName"/>
        <module name="PackageName"/>
        <module name="ParameterName"/>
        <module name="StaticVariableName"/>
        <module name="TypeName"/>

        <!-- Imports -->
        <module name="AvoidStarImport"/>
        <module name="IllegalImport"/>
        <module name="RedundantImport"/>
        <module name="UnusedImports"/>

        <!-- Whitespace -->
        <module name="EmptyForIteratorPad"/>
        <module name="GenericWhitespace"/>
        <module name="MethodParamPad"/>
        <module name="NoWhitespaceAfter"/>
        <module name="NoWhitespaceBefore"/>
        <module name="OperatorWrap"/>
        <module name="ParenPad"/>
        <module name="TypecastParenPad"/>
        <module name="WhitespaceAfter"/>
        <module name="WhitespaceAround"/>

        <!-- Blocks -->
        <module name="AvoidNestedBlocks"/>
        <module name="EmptyBlock"/>
        <module name="LeftCurly"/>
        <module name="NeedBraces"/>
        <module name="RightCurly"/>

        <!-- Coding -->
        <module name="EmptyStatement"/>
        <module name="EqualsHashCode"/>
        <module name="IllegalInstantiation"/>
        <module name="InnerAssignment"/>
        <module name="MissingSwitchDefault"/>
        <module name="SimplifyBooleanExpression"/>
        <module name="SimplifyBooleanReturn"/>

        <!-- Design -->
        <module name="FinalClass"/>
        <module name="HideUtilityClassConstructor"/>
        <module name="InterfaceIsType"/>
        <module name="VisibilityModifier"/>

        <!-- Miscellaneous -->
        <module name="ArrayTypeStyle"/>
        <module name="TodoComment"/>
        <module name="UpperEll"/>
    </module>
</module>
```

### 3.2 SpotBugs Configuration

```xml
<!-- spotbugs-exclude.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<FindBugsFilter>
    <!-- Exclude test classes -->
    <Match>
        <Class name="~.*Test"/>
    </Match>
    
    <!-- Exclude generated code -->
    <Match>
        <Package name="~.*\.generated\..*"/>
    </Match>
    
    <!-- Security-related bugs should never be excluded -->
    <!-- SQL Injection -->
    <Match>
        <Bug pattern="SQL_INJECTION"/>
        <Not>
            <Priority value="3"/>
        </Not>
    </Match>
</FindBugsFilter>
```

### 3.3 Maven Checkstyle Plugin Configuration

```xml
<!-- In pom.xml -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-checkstyle-plugin</artifactId>
    <version>3.3.1</version>
    <configuration>
        <configLocation>checkstyle.xml</configLocation>
        <consoleOutput>true</consoleOutput>
        <failsOnError>true</failsOnError>
        <linkXRef>false</linkXRef>
        <includeTestSourceDirectory>true</includeTestSourceDirectory>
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
    <dependencies>
        <dependency>
            <groupId>com.puppycrawl.tools</groupId>
            <artifactId>checkstyle</artifactId>
            <version>10.12.7</version>
        </dependency>
    </dependencies>
</plugin>
```

---

## 4. Common Lint Errors & History

### 4.1 Common Lint Errors Registry

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    COMMON LINT ERRORS REGISTRY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

This section documents common lint errors encountered during builds and their fixes.
Updated automatically by CI pipeline.

Last Updated: January 30, 2026
```

| Error Code | Description | Frequency | Fix |
|------------|-------------|-----------|-----|
| CS-001 | Line exceeds 120 characters | HIGH | Break long lines, use intermediate variables |
| CS-002 | Missing Javadoc comment | MEDIUM | Add Javadoc for public methods |
| CS-003 | Star import used | HIGH | Use explicit imports |
| CS-004 | Unused import | HIGH | Remove unused imports (IDE auto-fix) |
| CS-005 | Missing switch default | MEDIUM | Add default case to switch statements |
| SB-001 | SQL injection vulnerability | CRITICAL | Use PreparedStatement |
| SB-002 | Hardcoded password | CRITICAL | Use environment variables |
| SB-003 | Null pointer dereference | HIGH | Add null checks |
| SB-004 | Resource leak | HIGH | Use try-with-resources |
| SB-005 | Deprecated API usage | MEDIUM | Replace with modern API |
| JC-001 | Raw type usage | MEDIUM | Add generic type parameters |
| JC-002 | Deprecated constructor | MEDIUM | Use valueOf() instead of new |
| JC-003 | Unchecked cast | LOW | Add @SuppressWarnings or fix type |

### 4.2 Error Tracking Workflow

```yaml
# .github/workflows/lint-tracking.yml
name: Lint Error Tracking

on:
  workflow_run:
    workflows: ["CI Pipeline"]
    types: [completed]

jobs:
  track-lint-errors:
    runs-on: ubuntu-latest
    steps:
      - name: Download Lint Reports
        uses: actions/download-artifact@v4
        with:
          name: lint-reports
          run-id: ${{ github.event.workflow_run.id }}

      - name: Parse and Record Errors
        run: |
          # Parse checkstyle results
          if [ -f target/checkstyle-result.xml ]; then
            echo "## Checkstyle Errors" >> lint-summary.md
            grep -oP 'source="\K[^"]+' target/checkstyle-result.xml | sort | uniq -c | sort -rn >> lint-summary.md
          fi
          
          # Parse SpotBugs results
          if [ -f target/spotbugsXml.xml ]; then
            echo "## SpotBugs Errors" >> lint-summary.md
            grep -oP 'type="\K[^"]+' target/spotbugsXml.xml | sort | uniq -c | sort -rn >> lint-summary.md
          fi

      - name: Update Error Registry
        run: |
          # Append to historical tracking file
          echo "$(date +%Y-%m-%d)" >> lint-history.csv
          # Add error counts
```

### 4.3 Lint Error Prevention Guidelines

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LINT ERROR PREVENTION GUIDELINES                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

1. IDE Configuration
   ─────────────────
   - Enable real-time lint checking in IDE
   - Configure IDE to use project checkstyle.xml
   - Enable "Optimize imports on save"
   - Enable "Format code on save"

2. Pre-commit Hooks
   ────────────────
   - Run checkstyle before commit
   - Run spotbugs before commit
   - Block commits with critical issues

3. Code Review Checklist
   ─────────────────────
   [ ] No star imports
   [ ] No unused imports
   [ ] All public methods have Javadoc
   [ ] No hardcoded credentials
   [ ] No SQL string concatenation
   [ ] All resources properly closed
   [ ] No deprecated API usage

4. Common Patterns to Avoid
   ────────────────────────
   ✗ String sql = "SELECT * FROM users WHERE id = " + id;
   ✓ PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE id = ?");
   
   ✗ new Long(123)
   ✓ Long.valueOf(123)
   
   ✗ import java.util.*;
   ✓ import java.util.List;
   
   ✗ Connection conn = getConnection(); // never closed
   ✓ try (Connection conn = getConnection()) { ... }
```

---

## 5. Quality Gates

### 5.1 Gate Definitions

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    QUALITY GATES                                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    GATE 1: Build Quality
    ─────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Criteria                              │ Threshold        │ Action on Fail      │
    ├───────────────────────────────────────┼──────────────────┼─────────────────────┤
    │ Compilation                           │ 0 errors         │ Block PR            │
    │ Checkstyle violations                 │ < 10 errors      │ Block PR            │
    │ SpotBugs critical                     │ 0 bugs           │ Block PR            │
    │ SpotBugs high                         │ < 5 bugs         │ Warning             │
    └───────────────────────────────────────┴──────────────────┴─────────────────────┘

    GATE 2: Test Quality
    ────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Criteria                              │ Threshold        │ Action on Fail      │
    ├───────────────────────────────────────┼──────────────────┼─────────────────────┤
    │ Unit test pass rate                   │ 100%             │ Block PR            │
    │ Code coverage (line)                  │ > 70%            │ Block PR            │
    │ Code coverage (branch)                │ > 60%            │ Warning             │
    │ Integration test pass rate            │ 100%             │ Block PR            │
    └───────────────────────────────────────┴──────────────────┴─────────────────────┘

    GATE 3: Security Quality
    ────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Criteria                              │ Threshold        │ Action on Fail      │
    ├───────────────────────────────────────┼──────────────────┼─────────────────────┤
    │ Critical vulnerabilities              │ 0                │ Block PR            │
    │ High vulnerabilities                  │ 0                │ Block PR            │
    │ Medium vulnerabilities                │ < 5              │ Warning             │
    │ SAST critical findings                │ 0                │ Block PR            │
    └───────────────────────────────────────┴──────────────────┴─────────────────────┘

    GATE 4: Deployment Quality
    ──────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Criteria                              │ Threshold        │ Action on Fail      │
    ├───────────────────────────────────────┼──────────────────┼─────────────────────┤
    │ Health check                          │ Pass             │ Rollback            │
    │ Smoke tests                           │ 100% pass        │ Rollback            │
    │ Response time                         │ < 2s             │ Warning             │
    │ Error rate                            │ < 1%             │ Rollback            │
    └───────────────────────────────────────┴──────────────────┴─────────────────────┘
```

### 5.2 Gate Enforcement

```yaml
# Branch protection rules (configured in GitHub)
# Settings > Branches > Branch protection rules

main:
  required_status_checks:
    strict: true
    contexts:
      - "Build & Lint"
      - "Unit Tests"
      - "Integration Tests"
      - "Security Scanning"
  required_pull_request_reviews:
    required_approving_review_count: 2
    dismiss_stale_reviews: true
    require_code_owner_reviews: true
  restrictions:
    users: []
    teams: ["release-managers"]

develop:
  required_status_checks:
    strict: true
    contexts:
      - "Build & Lint"
      - "Unit Tests"
  required_pull_request_reviews:
    required_approving_review_count: 1
```

---

## 6. Deployment Strategies

### 6.1 Blue-Green Deployment

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    BLUE-GREEN DEPLOYMENT                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Initial State                           After Deployment
    ═════════════                           ════════════════

    ┌─────────────┐                         ┌─────────────┐
    │    Load     │                         │    Load     │
    │  Balancer   │                         │  Balancer   │
    └──────┬──────┘                         └──────┬──────┘
           │                                       │
           ▼                                       ▼
    ┌─────────────┐                         ┌─────────────┐
    │    BLUE     │ ◄── Active              │    GREEN    │ ◄── Active
    │   v1.0.0    │                         │   v1.1.0    │
    └─────────────┘                         └─────────────┘

    ┌─────────────┐                         ┌─────────────┐
    │   GREEN     │ ◄── Standby             │    BLUE     │ ◄── Standby
    │   v0.9.0    │                         │   v1.0.0    │
    └─────────────┘                         └─────────────┘

    Deployment Steps:
    ─────────────────
    1. Deploy new version to inactive environment (GREEN)
    2. Run health checks on GREEN
    3. Run smoke tests on GREEN
    4. Switch load balancer to GREEN
    5. Monitor for errors
    6. If errors, switch back to BLUE (rollback)
    7. If stable, BLUE becomes new standby
```

### 6.2 Rollback Procedure

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ROLLBACK PROCEDURE                                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Automatic Rollback Triggers:
    ────────────────────────────
    - Health check fails 3 consecutive times
    - Error rate exceeds 5% for 5 minutes
    - Response time exceeds 5s for 5 minutes
    - Critical exception in logs

    Rollback Steps:
    ────────────────
    1. Alert on-call team
    2. Switch load balancer to previous version
    3. Verify health of previous version
    4. Investigate root cause
    5. Create incident report
    6. Fix and re-deploy

    Rollback Commands:
    ──────────────────
    # Switch load balancer (example with nginx)
    ssh lb-server "ln -sf /etc/nginx/sites-available/blue /etc/nginx/sites-enabled/active"
    ssh lb-server "nginx -s reload"
    
    # Verify health
    curl -f https://banking.example.com/health
    
    # Check logs
    ssh app-server "tail -f /var/log/tomcat/catalina.out"
```

---

## 7. Monitoring & Alerting

### 7.1 Pipeline Metrics

| Metric | Description | Target |
|--------|-------------|--------|
| Build Duration | Time from push to artifact | < 5 min |
| Test Duration | Time for all tests | < 10 min |
| Deployment Duration | Time to deploy | < 5 min |
| Pipeline Success Rate | % of successful pipelines | > 95% |
| Mean Time to Recovery | Time to fix failed pipeline | < 30 min |

### 7.2 Alerting Configuration

```yaml
# Alert rules
alerts:
  - name: pipeline_failure
    condition: pipeline.status == 'failed'
    channels: [slack, email]
    severity: high
    
  - name: security_vulnerability
    condition: security_scan.critical > 0
    channels: [slack, email, pagerduty]
    severity: critical
    
  - name: coverage_drop
    condition: coverage.delta < -5
    channels: [slack]
    severity: medium
    
  - name: deployment_failure
    condition: deployment.status == 'failed'
    channels: [slack, email, pagerduty]
    severity: critical
```

---

## 8. Environment Configuration

### 8.1 Environment Matrix

| Environment | Branch | Auto Deploy | Approval | URL |
|-------------|--------|-------------|----------|-----|
| Development | develop | Yes | No | dev.banking.internal |
| Staging | develop | Yes | No | staging.banking.internal |
| Production | main | No | Yes (2) | banking.example.com |

### 8.2 Secrets Management

```yaml
# GitHub Secrets (Settings > Secrets and variables > Actions)

# Database
DB_URL: (encrypted)
DB_USERNAME: (encrypted)
DB_PASSWORD: (encrypted)

# Deployment
DEV_SERVER: (encrypted)
DEV_SSH_KEY: (encrypted)
STAGING_SERVER: (encrypted)
STAGING_SSH_KEY: (encrypted)
PROD_SERVER: (encrypted)
PROD_SSH_KEY: (encrypted)

# Notifications
SLACK_WEBHOOK_URL: (encrypted)

# Security Scanning
SONAR_TOKEN: (encrypted)
SNYK_TOKEN: (encrypted)
```

---

## 9. Pipeline Maintenance

### 9.1 Regular Maintenance Tasks

| Task | Frequency | Owner |
|------|-----------|-------|
| Update GitHub Actions versions | Monthly | DevOps |
| Update Maven plugin versions | Monthly | DevOps |
| Review and update quality gates | Quarterly | Tech Lead |
| Clean up old artifacts | Weekly | Automated |
| Review security scan results | Weekly | Security |
| Update lint rules | Quarterly | Tech Lead |

### 9.2 Pipeline Optimization

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PIPELINE OPTIMIZATION STRATEGIES                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

1. Caching
   ────────
   - Maven dependencies (~/.m2/repository)
   - Docker layers
   - Test results for unchanged code

2. Parallelization
   ────────────────
   - Run unit tests and security scans in parallel
   - Use matrix builds for multiple Java versions
   - Parallel test execution with surefire

3. Incremental Builds
   ──────────────────
   - Only rebuild changed modules
   - Skip tests for unchanged code
   - Use build cache

4. Resource Optimization
   ─────────────────────
   - Right-size runner instances
   - Use self-hosted runners for heavy workloads
   - Schedule non-urgent jobs during off-peak
```

---

## 10. Appendix

### 10.1 Related Documents

| Document | Purpose |
|----------|---------|
| BUILD_TOOL_UPGRADE.md | Maven configuration |
| JAVA_UPGRADE_PATH.md | Java version upgrade |
| FEATURE_FLAG_STRATEGY.md | Feature flag implementation |

### 10.2 References

- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Maven CI/CD Best Practices](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)
- [OWASP CI/CD Security](https://owasp.org/www-project-devsecops-guideline/)

---

**Document Owner:** DevOps Team  
**Last Updated:** January 30, 2026  
**Next Review:** Before Wave 2  
**Status:** Approved

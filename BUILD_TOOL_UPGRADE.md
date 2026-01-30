# Build Tool Upgrade Planning
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive plan for introducing Maven as the build tool for the Online Banking System. The current codebase has no build tool configuration, relying on manual compilation. This upgrade will establish a standardized build process, dependency management, and integration with CI/CD pipelines.

---

## 1. Current State Analysis

### 1.1 Current Build Process

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           CURRENT BUILD PROCESS                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Source Files                    Manual Process                    Deployment
    ════════════                    ══════════════                    ══════════

    ┌─────────────┐                ┌─────────────┐                ┌─────────────┐
    │ *.java      │                │ Manual      │                │ Copy to     │
    │ *.jsp       │    ──────►     │ javac       │    ──────►     │ Tomcat      │
    │ *.html      │                │ compilation │                │ webapps/    │
    └─────────────┘                └─────────────┘                └─────────────┘

    Issues:
    ───────
    ✗ No dependency management
    ✗ No version control of dependencies
    ✗ No automated testing
    ✗ No reproducible builds
    ✗ No artifact versioning
    ✗ Manual deployment process
```

### 1.2 Current Project Structure

```
Online-Banking-System-using-Java/
├── Account.java
├── CheckingAccount.java
├── SavingsAccount.java
├── Transaction.java
├── EnquireTransaction.java
├── DBConnection.java
├── LoginServlet.java
├── SignUpServlet.java
├── *.jsp (10 files)
├── *.html (5 files)
└── README.md
```

### 1.3 Current Dependencies (Implicit)

| Dependency | Version | Source |
|------------|---------|--------|
| Java Runtime | 8+ | System |
| Servlet API | Unknown | Tomcat |
| SQL Server JDBC | Unknown | Manual download |

---

## 2. Target Build Configuration

### 2.1 Maven Project Structure

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           TARGET PROJECT STRUCTURE                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

    online-banking-system/
    ├── pom.xml                          # Maven configuration
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   │   └── com/
    │   │   │       └── banking/
    │   │   │           ├── entity/
    │   │   │           │   ├── Account.java
    │   │   │           │   ├── CheckingAccount.java
    │   │   │           │   ├── SavingsAccount.java
    │   │   │           │   └── Transaction.java
    │   │   │           ├── servlet/
    │   │   │           │   ├── LoginServlet.java
    │   │   │           │   └── SignUpServlet.java
    │   │   │           ├── dao/
    │   │   │           │   └── DBConnection.java
    │   │   │           └── util/
    │   │   │               └── EnquireTransaction.java
    │   │   ├── resources/
    │   │   │   ├── application.properties
    │   │   │   └── log4j2.xml
    │   │   └── webapp/
    │   │       ├── WEB-INF/
    │   │       │   └── web.xml
    │   │       ├── jsp/
    │   │       │   ├── AccountOverview.jsp
    │   │       │   ├── Deposit.jsp
    │   │       │   ├── Withdraw.jsp
    │   │       │   ├── Transfer.jsp
    │   │       │   └── ...
    │   │       ├── css/
    │   │       ├── js/
    │   │       └── *.html
    │   └── test/
    │       ├── java/
    │       │   └── com/
    │       │       └── banking/
    │       │           ├── entity/
    │       │           ├── servlet/
    │       │           └── dao/
    │       └── resources/
    │           └── test-application.properties
    ├── .gitignore
    ├── README.md
    └── docs/
        └── *.md (documentation)
```

### 2.2 Maven Configuration (pom.xml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- Project Coordinates -->
    <groupId>com.banking</groupId>
    <artifactId>online-banking-system</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>war</packaging>

    <name>Online Banking System</name>
    <description>Java-based Online Banking System</description>

    <!-- Properties -->
    <properties>
        <!-- Java Version -->
        <java.version>21</java.version>
        <maven.compiler.source>${java.version}</maven.compiler.source>
        <maven.compiler.target>${java.version}</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>

        <!-- Dependency Versions -->
        <jakarta.servlet.version>6.0.0</jakarta.servlet.version>
        <jakarta.servlet.jsp.version>3.1.1</jakarta.servlet.jsp.version>
        <mssql-jdbc.version>12.6.1.jre11</mssql-jdbc.version>
        <bcrypt.version>0.10.2</bcrypt.version>
        <slf4j.version>2.0.11</slf4j.version>
        <logback.version>1.4.14</logback.version>
        
        <!-- Test Dependency Versions -->
        <junit.version>5.10.1</junit.version>
        <mockito.version>5.8.0</mockito.version>
        <h2.version>2.2.224</h2.version>

        <!-- Plugin Versions -->
        <maven-compiler-plugin.version>3.12.1</maven-compiler-plugin.version>
        <maven-war-plugin.version>3.4.0</maven-war-plugin.version>
        <maven-surefire-plugin.version>3.2.3</maven-surefire-plugin.version>
        <maven-failsafe-plugin.version>3.2.3</maven-failsafe-plugin.version>
        <jacoco-plugin.version>0.8.11</jacoco-plugin.version>
        <spotbugs-plugin.version>4.8.3.0</spotbugs-plugin.version>
    </properties>

    <!-- Dependencies -->
    <dependencies>
        <!-- Jakarta Servlet API -->
        <dependency>
            <groupId>jakarta.servlet</groupId>
            <artifactId>jakarta.servlet-api</artifactId>
            <version>${jakarta.servlet.version}</version>
            <scope>provided</scope>
        </dependency>

        <!-- Jakarta JSP API -->
        <dependency>
            <groupId>jakarta.servlet.jsp</groupId>
            <artifactId>jakarta.servlet.jsp-api</artifactId>
            <version>${jakarta.servlet.jsp.version}</version>
            <scope>provided</scope>
        </dependency>

        <!-- JSTL -->
        <dependency>
            <groupId>jakarta.servlet.jsp.jstl</groupId>
            <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
            <version>3.0.0</version>
        </dependency>
        <dependency>
            <groupId>org.glassfish.web</groupId>
            <artifactId>jakarta.servlet.jsp.jstl</artifactId>
            <version>3.0.1</version>
        </dependency>

        <!-- SQL Server JDBC Driver -->
        <dependency>
            <groupId>com.microsoft.sqlserver</groupId>
            <artifactId>mssql-jdbc</artifactId>
            <version>${mssql-jdbc.version}</version>
        </dependency>

        <!-- Password Hashing -->
        <dependency>
            <groupId>at.favre.lib</groupId>
            <artifactId>bcrypt</artifactId>
            <version>${bcrypt.version}</version>
        </dependency>

        <!-- Logging -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
            <version>${slf4j.version}</version>
        </dependency>
        <dependency>
            <groupId>ch.qos.logback</groupId>
            <artifactId>logback-classic</artifactId>
            <version>${logback.version}</version>
        </dependency>

        <!-- Validation -->
        <dependency>
            <groupId>jakarta.validation</groupId>
            <artifactId>jakarta.validation-api</artifactId>
            <version>3.0.2</version>
        </dependency>
        <dependency>
            <groupId>org.hibernate.validator</groupId>
            <artifactId>hibernate-validator</artifactId>
            <version>8.0.1.Final</version>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <version>${mockito.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-junit-jupiter</artifactId>
            <version>${mockito.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <version>${h2.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <!-- Build Configuration -->
    <build>
        <finalName>${project.artifactId}</finalName>
        
        <plugins>
            <!-- Compiler Plugin -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>${maven-compiler-plugin.version}</version>
                <configuration>
                    <release>${java.version}</release>
                    <compilerArgs>
                        <arg>-Xlint:all</arg>
                        <arg>-Xlint:-processing</arg>
                    </compilerArgs>
                </configuration>
            </plugin>

            <!-- WAR Plugin -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>${maven-war-plugin.version}</version>
                <configuration>
                    <failOnMissingWebXml>false</failOnMissingWebXml>
                </configuration>
            </plugin>

            <!-- Surefire Plugin (Unit Tests) -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>${maven-surefire-plugin.version}</version>
                <configuration>
                    <includes>
                        <include>**/*Test.java</include>
                        <include>**/*Tests.java</include>
                    </includes>
                </configuration>
            </plugin>

            <!-- Failsafe Plugin (Integration Tests) -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-failsafe-plugin</artifactId>
                <version>${maven-failsafe-plugin.version}</version>
                <executions>
                    <execution>
                        <goals>
                            <goal>integration-test</goal>
                            <goal>verify</goal>
                        </goals>
                    </execution>
                </executions>
                <configuration>
                    <includes>
                        <include>**/*IT.java</include>
                        <include>**/*IntegrationTest.java</include>
                    </includes>
                </configuration>
            </plugin>

            <!-- JaCoCo Plugin (Code Coverage) -->
            <plugin>
                <groupId>org.jacoco</groupId>
                <artifactId>jacoco-maven-plugin</artifactId>
                <version>${jacoco-plugin.version}</version>
                <executions>
                    <execution>
                        <id>prepare-agent</id>
                        <goals>
                            <goal>prepare-agent</goal>
                        </goals>
                    </execution>
                    <execution>
                        <id>report</id>
                        <phase>test</phase>
                        <goals>
                            <goal>report</goal>
                        </goals>
                    </execution>
                    <execution>
                        <id>check</id>
                        <goals>
                            <goal>check</goal>
                        </goals>
                        <configuration>
                            <rules>
                                <rule>
                                    <element>BUNDLE</element>
                                    <limits>
                                        <limit>
                                            <counter>LINE</counter>
                                            <value>COVEREDRATIO</value>
                                            <minimum>0.70</minimum>
                                        </limit>
                                    </limits>
                                </rule>
                            </rules>
                        </configuration>
                    </execution>
                </executions>
            </plugin>

            <!-- SpotBugs Plugin (Static Analysis) -->
            <plugin>
                <groupId>com.github.spotbugs</groupId>
                <artifactId>spotbugs-maven-plugin</artifactId>
                <version>${spotbugs-plugin.version}</version>
                <configuration>
                    <effort>Max</effort>
                    <threshold>Medium</threshold>
                    <xmlOutput>true</xmlOutput>
                </configuration>
            </plugin>
        </plugins>
    </build>

    <!-- Profiles -->
    <profiles>
        <!-- Development Profile -->
        <profile>
            <id>dev</id>
            <activation>
                <activeByDefault>true</activeByDefault>
            </activation>
            <properties>
                <env>dev</env>
            </properties>
        </profile>

        <!-- Production Profile -->
        <profile>
            <id>prod</id>
            <properties>
                <env>prod</env>
            </properties>
            <build>
                <plugins>
                    <plugin>
                        <groupId>org.apache.maven.plugins</groupId>
                        <artifactId>maven-compiler-plugin</artifactId>
                        <configuration>
                            <debug>false</debug>
                            <optimize>true</optimize>
                        </configuration>
                    </plugin>
                </plugins>
            </build>
        </profile>

        <!-- Security Scan Profile -->
        <profile>
            <id>security</id>
            <build>
                <plugins>
                    <plugin>
                        <groupId>org.owasp</groupId>
                        <artifactId>dependency-check-maven</artifactId>
                        <version>9.0.7</version>
                        <executions>
                            <execution>
                                <goals>
                                    <goal>check</goal>
                                </goals>
                            </execution>
                        </executions>
                        <configuration>
                            <failBuildOnCVSS>7</failBuildOnCVSS>
                        </configuration>
                    </plugin>
                </plugins>
            </build>
        </profile>
    </profiles>

    <!-- Repositories -->
    <repositories>
        <repository>
            <id>central</id>
            <url>https://repo.maven.apache.org/maven2</url>
        </repository>
    </repositories>
</project>
```

---

## 3. Migration Steps

### 3.1 Phase 1: Project Structure Setup

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PHASE 1: PROJECT STRUCTURE SETUP                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Step 1: Create Maven Directory Structure
    ────────────────────────────────────────
    
    mkdir -p src/main/java/com/banking/{entity,servlet,dao,util}
    mkdir -p src/main/resources
    mkdir -p src/main/webapp/{WEB-INF,jsp,css,js}
    mkdir -p src/test/java/com/banking/{entity,servlet,dao}
    mkdir -p src/test/resources

    Step 2: Move Source Files
    ─────────────────────────
    
    # Entity classes
    mv Account.java src/main/java/com/banking/entity/
    mv CheckingAccount.java src/main/java/com/banking/entity/
    mv SavingsAccount.java src/main/java/com/banking/entity/
    mv Transaction.java src/main/java/com/banking/entity/
    
    # Servlet classes
    mv LoginServlet.java src/main/java/com/banking/servlet/
    mv SignUpServlet.java src/main/java/com/banking/servlet/
    
    # DAO classes
    mv DBConnection.java src/main/java/com/banking/dao/
    
    # Utility classes
    mv EnquireTransaction.java src/main/java/com/banking/util/
    
    # Web resources
    mv *.jsp src/main/webapp/jsp/
    mv *.html src/main/webapp/

    Step 3: Add Package Declarations
    ────────────────────────────────
    
    # Update each Java file with appropriate package declaration
    # Example for Account.java:
    package com.banking.entity;
```

### 3.2 Phase 2: Create Configuration Files

#### 3.2.1 web.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee
                             https://jakarta.ee/xml/ns/jakartaee/web-app_6_0.xsd"
         version="6.0">

    <display-name>Online Banking System</display-name>
    <description>Java-based Online Banking System</description>

    <!-- Welcome Files -->
    <welcome-file-list>
        <welcome-file>index.html</welcome-file>
        <welcome-file>index.jsp</welcome-file>
    </welcome-file-list>

    <!-- Servlet Mappings -->
    <servlet>
        <servlet-name>LoginServlet</servlet-name>
        <servlet-class>com.banking.servlet.LoginServlet</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>LoginServlet</servlet-name>
        <url-pattern>/login</url-pattern>
    </servlet-mapping>

    <servlet>
        <servlet-name>SignUpServlet</servlet-name>
        <servlet-class>com.banking.servlet.SignUpServlet</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>SignUpServlet</servlet-name>
        <url-pattern>/signup</url-pattern>
    </servlet-mapping>

    <!-- Session Configuration -->
    <session-config>
        <session-timeout>30</session-timeout>
        <cookie-config>
            <http-only>true</http-only>
            <secure>true</secure>
        </cookie-config>
        <tracking-mode>COOKIE</tracking-mode>
    </session-config>

    <!-- Error Pages -->
    <error-page>
        <error-code>404</error-code>
        <location>/error/404.html</location>
    </error-page>
    <error-page>
        <error-code>500</error-code>
        <location>/error/500.html</location>
    </error-page>
</web-app>
```

#### 3.2.2 application.properties

```properties
# Database Configuration
db.url=${DB_URL:jdbc:sqlserver://localhost:1433;databaseName=BankDB;encrypt=true;trustServerCertificate=true}
db.username=${DB_USERNAME}
db.password=${DB_PASSWORD}
db.driver=com.microsoft.sqlserver.jdbc.SQLServerDriver

# Connection Pool
db.pool.maxSize=10
db.pool.minIdle=5
db.pool.idleTimeout=300000
db.pool.connectionTimeout=20000

# Application Settings
app.name=Online Banking System
app.version=1.0.0

# Logging
logging.level.root=INFO
logging.level.com.banking=DEBUG
```

#### 3.2.3 logback.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/banking.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/banking.%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <logger name="com.banking" level="DEBUG"/>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

#### 3.2.4 .gitignore

```gitignore
# Maven
target/
pom.xml.tag
pom.xml.releaseBackup
pom.xml.versionsBackup
pom.xml.next
release.properties
dependency-reduced-pom.xml
buildNumber.properties
.mvn/timing.properties
.mvn/wrapper/maven-wrapper.jar

# IDE
.idea/
*.iml
*.ipr
*.iws
.project
.classpath
.settings/
.vscode/
*.swp
*.swo
*~

# Build
*.class
*.jar
*.war
*.ear

# Logs
logs/
*.log

# OS
.DS_Store
Thumbs.db

# Environment
.env
*.env.local

# Test
test-output/
```

---

## 4. Build Commands

### 4.1 Common Maven Commands

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MAVEN BUILD COMMANDS                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Development Commands:
    ─────────────────────
    
    # Clean and compile
    mvn clean compile
    
    # Run unit tests
    mvn test
    
    # Run integration tests
    mvn verify
    
    # Package as WAR
    mvn package
    
    # Install to local repository
    mvn install
    
    # Skip tests (not recommended)
    mvn package -DskipTests

    Quality Commands:
    ─────────────────
    
    # Generate code coverage report
    mvn jacoco:report
    
    # Run static analysis
    mvn spotbugs:check
    
    # Run security scan
    mvn dependency-check:check -Psecurity
    
    # Check for dependency updates
    mvn versions:display-dependency-updates
    mvn versions:display-plugin-updates

    Deployment Commands:
    ────────────────────
    
    # Build for production
    mvn clean package -Pprod
    
    # Deploy to Tomcat (with cargo plugin)
    mvn cargo:deploy
    
    # Generate site documentation
    mvn site
```

### 4.2 Build Lifecycle

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MAVEN BUILD LIFECYCLE                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    validate ──► compile ──► test ──► package ──► verify ──► install ──► deploy
        │           │          │         │          │           │          │
        ▼           ▼          ▼         ▼          ▼           ▼          ▼
    ┌───────┐  ┌───────┐  ┌───────┐  ┌───────┐  ┌───────┐  ┌───────┐  ┌───────┐
    │Validate│  │Compile│  │ Unit  │  │Package│  │ Int.  │  │Install│  │Deploy │
    │ POM   │  │ Java  │  │ Tests │  │ WAR   │  │ Tests │  │ Local │  │Remote │
    └───────┘  └───────┘  └───────┘  └───────┘  └───────┘  └───────┘  └───────┘

    Additional Phases:
    ──────────────────
    clean    - Remove target directory
    site     - Generate project documentation
```

---

## 5. Dependency Management

### 5.1 Dependency Hierarchy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY HIERARCHY                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    online-banking-system
    │
    ├── jakarta.servlet-api (provided)
    │   └── (No transitive dependencies)
    │
    ├── jakarta.servlet.jsp-api (provided)
    │   └── (No transitive dependencies)
    │
    ├── jakarta.servlet.jsp.jstl-api
    │   └── jakarta.el-api
    │
    ├── mssql-jdbc
    │   └── (No transitive dependencies)
    │
    ├── bcrypt
    │   └── (No transitive dependencies)
    │
    ├── slf4j-api
    │   └── (No transitive dependencies)
    │
    ├── logback-classic
    │   ├── logback-core
    │   └── slf4j-api
    │
    ├── hibernate-validator
    │   ├── jakarta.validation-api
    │   ├── jboss-logging
    │   └── classmate
    │
    └── [test scope]
        ├── junit-jupiter
        │   ├── junit-jupiter-api
        │   ├── junit-jupiter-engine
        │   └── junit-platform-*
        │
        ├── mockito-core
        │   ├── byte-buddy
        │   └── objenesis
        │
        └── h2
            └── (No transitive dependencies)
```

### 5.2 Dependency Version Management

```xml
<!-- Use dependencyManagement for version control -->
<dependencyManagement>
    <dependencies>
        <!-- BOM for Jakarta EE -->
        <dependency>
            <groupId>jakarta.platform</groupId>
            <artifactId>jakarta.jakartaee-bom</artifactId>
            <version>10.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        
        <!-- BOM for JUnit -->
        <dependency>
            <groupId>org.junit</groupId>
            <artifactId>junit-bom</artifactId>
            <version>5.10.1</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

---

## 6. Plugin Configuration

### 6.1 Essential Plugins

| Plugin | Purpose | Phase |
|--------|---------|-------|
| maven-compiler-plugin | Java compilation | compile |
| maven-war-plugin | WAR packaging | package |
| maven-surefire-plugin | Unit tests | test |
| maven-failsafe-plugin | Integration tests | verify |
| jacoco-maven-plugin | Code coverage | test |
| spotbugs-maven-plugin | Static analysis | verify |
| maven-dependency-plugin | Dependency analysis | - |
| versions-maven-plugin | Version management | - |

### 6.2 Additional Recommended Plugins

```xml
<!-- Enforcer Plugin - Ensure build environment -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-enforcer-plugin</artifactId>
    <version>3.4.1</version>
    <executions>
        <execution>
            <id>enforce</id>
            <goals>
                <goal>enforce</goal>
            </goals>
            <configuration>
                <rules>
                    <requireMavenVersion>
                        <version>3.9.0</version>
                    </requireMavenVersion>
                    <requireJavaVersion>
                        <version>21</version>
                    </requireJavaVersion>
                    <banDuplicatePomDependencyVersions/>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>

<!-- Source Plugin - Attach sources -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-source-plugin</artifactId>
    <version>3.3.0</version>
    <executions>
        <execution>
            <id>attach-sources</id>
            <goals>
                <goal>jar-no-fork</goal>
            </goals>
        </execution>
    </executions>
</plugin>

<!-- Javadoc Plugin - Generate documentation -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-javadoc-plugin</artifactId>
    <version>3.6.3</version>
    <executions>
        <execution>
            <id>attach-javadocs</id>
            <goals>
                <goal>jar</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

---

## 7. Testing Configuration

### 7.1 Test Structure

```
src/test/java/com/banking/
├── entity/
│   ├── AccountTest.java
│   ├── CheckingAccountTest.java
│   ├── SavingsAccountTest.java
│   └── TransactionTest.java
├── servlet/
│   ├── LoginServletTest.java
│   └── SignUpServletTest.java
├── dao/
│   └── DBConnectionTest.java
└── integration/
    ├── AccountIntegrationIT.java
    └── TransactionIntegrationIT.java
```

### 7.2 Sample Test Class

```java
package com.banking.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class CheckingAccountTest {

    private CheckingAccount account;

    @BeforeEach
    void setUp() {
        account = new CheckingAccount();
        account.setAccountNumber("CHK123456");
        account.setBalance(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Deposit should increase balance")
    void depositShouldIncreaseBalance() {
        BigDecimal depositAmount = new BigDecimal("500.00");
        account.deposit(depositAmount);
        assertEquals(new BigDecimal("1500.00"), account.getBalance());
    }

    @Test
    @DisplayName("Withdraw should decrease balance")
    void withdrawShouldDecreaseBalance() {
        BigDecimal withdrawAmount = new BigDecimal("300.00");
        account.withdraw(withdrawAmount);
        assertEquals(new BigDecimal("700.00"), account.getBalance());
    }

    @Test
    @DisplayName("Withdraw should throw exception for insufficient funds")
    void withdrawShouldThrowExceptionForInsufficientFunds() {
        BigDecimal withdrawAmount = new BigDecimal("2000.00");
        assertThrows(InsufficientFundsException.class, () -> {
            account.withdraw(withdrawAmount);
        });
    }
}
```

---

## 8. Migration Checklist

### 8.1 Pre-Migration Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PRE-MIGRATION CHECKLIST                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

Environment Setup:
[ ] Maven 3.9+ installed
[ ] JDK 21 installed
[ ] JAVA_HOME configured
[ ] MAVEN_HOME configured
[ ] IDE Maven plugin configured

Knowledge:
[ ] Team familiar with Maven basics
[ ] pom.xml structure understood
[ ] Build lifecycle understood
[ ] Dependency management understood
```

### 8.2 Migration Execution Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MIGRATION EXECUTION CHECKLIST                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

Phase 1 - Structure:
[ ] Create Maven directory structure
[ ] Move Java source files
[ ] Move web resources
[ ] Add package declarations
[ ] Create pom.xml

Phase 2 - Configuration:
[ ] Create web.xml
[ ] Create application.properties
[ ] Create logback.xml
[ ] Create .gitignore
[ ] Update import statements

Phase 3 - Verification:
[ ] mvn clean compile succeeds
[ ] mvn test succeeds
[ ] mvn package creates WAR
[ ] WAR deploys to Tomcat
[ ] Application functions correctly

Phase 4 - Quality:
[ ] Code coverage > 70%
[ ] No critical SpotBugs issues
[ ] No critical security vulnerabilities
[ ] All tests passing
```

---

## 9. Troubleshooting

### 9.1 Common Issues

| Issue | Cause | Solution |
|-------|-------|----------|
| Compilation fails | Wrong Java version | Check JAVA_HOME, pom.xml java.version |
| Dependencies not found | Repository issues | Check network, add repositories |
| Tests fail | Missing test resources | Check src/test/resources |
| WAR too large | Unnecessary dependencies | Use `mvn dependency:analyze` |
| Slow builds | No incremental compilation | Use `mvn compile -T 1C` |

### 9.2 Useful Diagnostic Commands

```bash
# Check effective POM
mvn help:effective-pom

# Check dependency tree
mvn dependency:tree

# Analyze unused/undeclared dependencies
mvn dependency:analyze

# Check for conflicts
mvn dependency:tree -Dverbose -Dincludes=groupId:artifactId

# Debug build
mvn -X clean compile
```

---

## 10. Timeline

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    BUILD TOOL UPGRADE TIMELINE                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Week 3              Week 4              Week 5              Week 6
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ Structure         │ Configuration     │ Testing           │ Quality         │
    │ Setup             │ & Migration       │ Infrastructure    │ Gates           │
    │                   │                   │                   │                 │
    │ ▪ Create dirs     │ ▪ pom.xml         │ ▪ Unit tests      │ ▪ Coverage      │
    │ ▪ Move files      │ ▪ web.xml         │ ▪ Integration     │ ▪ SpotBugs      │
    │ ▪ Add packages    │ ▪ Properties      │   tests           │ ▪ Security      │
    │                   │ ▪ Logging         │ ▪ CI integration  │ ▪ Release       │
    └───────────────────────────────────────────────────────────────────────────────┘
          │                   │                   │                   │
          ▼                   ▼                   ▼                   ▼
       Checkpoint          Checkpoint          Checkpoint          Release
         Gate 1              Gate 2              Gate 3             R2.0.0
```

---

## 11. Appendix

### 11.1 Maven Wrapper Setup

```bash
# Install Maven Wrapper
mvn wrapper:wrapper -Dmaven=3.9.6

# This creates:
# .mvn/wrapper/maven-wrapper.jar
# .mvn/wrapper/maven-wrapper.properties
# mvnw (Unix)
# mvnw.cmd (Windows)

# Use wrapper instead of mvn
./mvnw clean package
```

### 11.2 Related Documents

| Document | Purpose |
|----------|---------|
| JAVA_UPGRADE_PATH.md | Java version upgrade |
| CI_CD_PIPELINE.md | CI/CD configuration |
| LIBRARY_DEPENDENCY_GRAPH.md | Dependency analysis |

### 11.3 References

- [Maven Documentation](https://maven.apache.org/guides/)
- [Maven Central Repository](https://search.maven.org/)
- [Maven Plugins](https://maven.apache.org/plugins/)

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** Before Wave 2  
**Status:** Approved

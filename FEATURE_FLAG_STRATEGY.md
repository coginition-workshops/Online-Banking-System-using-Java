# Feature Flag Strategy for Gradual Rollout
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive feature flag strategy for the gradual rollout of the Online Banking System modernization. Feature flags enable controlled deployment of new features, safe rollback capabilities, and A/B testing during the migration from legacy Servlet/JSP to Spring Boot architecture.

---

## 1. Feature Flag Overview

### 1.1 What Are Feature Flags?

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    FEATURE FLAG CONCEPT                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Feature flags (also called feature toggles) are a software development technique
    that allows teams to enable or disable features without deploying new code.

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                                                                                 │
    │    if (featureFlags.isEnabled("new-login-page")) {                             │
    │        // Show new Spring Boot login page                                       │
    │        return "redirect:/spring/login";                                         │
    │    } else {                                                                     │
    │        // Show legacy JSP login page                                            │
    │        return "redirect:/legacy/login.html";                                    │
    │    }                                                                            │
    │                                                                                 │
    └─────────────────────────────────────────────────────────────────────────────────┘

    Benefits:
    ─────────
    ✓ Deploy code without releasing features
    ✓ Gradual rollout to percentage of users
    ✓ Instant rollback without deployment
    ✓ A/B testing capabilities
    ✓ Environment-specific configurations
    ✓ Reduced deployment risk
```

### 1.2 Feature Flag Types

| Type | Purpose | Lifespan | Example |
|------|---------|----------|---------|
| **Release Flag** | Control feature visibility | Short (days-weeks) | New login page |
| **Experiment Flag** | A/B testing | Medium (weeks-months) | UI variations |
| **Ops Flag** | Operational control | Long (permanent) | Maintenance mode |
| **Permission Flag** | User-based access | Long (permanent) | Admin features |

---

## 2. Feature Flag Framework Selection

### 2.1 Framework Comparison

| Framework | Type | Cost | Complexity | Features |
|-----------|------|------|------------|----------|
| **Togglz** | Java Library | Free | Low | Basic flags, Spring integration |
| **FF4J** | Java Library | Free | Medium | Feature store, audit, monitoring |
| **LaunchDarkly** | SaaS | Paid | Low | Full-featured, enterprise |
| **Unleash** | Self-hosted | Free | Medium | Open source, REST API |
| **Custom** | In-house | Free | High | Full control |

### 2.2 Recommended: Togglz + Custom Enhancement

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    RECOMMENDED ARCHITECTURE                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    For the Online Banking System modernization, we recommend:

    Primary: Togglz (Java library)
    ─────────────────────────────
    - Native Spring Boot integration
    - Simple configuration
    - No external dependencies
    - Suitable for migration phase

    Enhancement: Custom percentage rollout
    ──────────────────────────────────────
    - User-based percentage targeting
    - Gradual rollout capabilities
    - Database-backed state

    Future: Consider LaunchDarkly
    ─────────────────────────────
    - When team scales
    - For advanced A/B testing
    - Enterprise features needed
```

---

## 3. Implementation Architecture

### 3.1 Feature Flag Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    FEATURE FLAG ARCHITECTURE                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                           APPLICATION LAYER                                      │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
    │  │ Controllers │  │  Services   │  │    Views    │  │   Filters   │            │
    │  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘            │
    │         │                │                │                │                    │
    │         └────────────────┴────────────────┴────────────────┘                    │
    │                                   │                                             │
    │                                   ▼                                             │
    │                    ┌─────────────────────────────┐                              │
    │                    │    Feature Flag Service     │                              │
    │                    │    (FeatureFlagManager)     │                              │
    │                    └──────────────┬──────────────┘                              │
    │                                   │                                             │
    │         ┌─────────────────────────┼─────────────────────────┐                   │
    │         │                         │                         │                   │
    │         ▼                         ▼                         ▼                   │
    │  ┌─────────────┐          ┌─────────────┐          ┌─────────────┐             │
    │  │   Togglz    │          │  Database   │          │   Config    │             │
    │  │   Engine    │          │   Store     │          │   File      │             │
    │  └─────────────┘          └─────────────┘          └─────────────┘             │
    │                                                                                 │
    └─────────────────────────────────────────────────────────────────────────────────┘
```

### 3.2 Maven Dependencies

```xml
<!-- pom.xml -->
<dependencies>
    <!-- Togglz Core -->
    <dependency>
        <groupId>org.togglz</groupId>
        <artifactId>togglz-core</artifactId>
        <version>4.4.0</version>
    </dependency>
    
    <!-- Togglz Spring Boot Starter -->
    <dependency>
        <groupId>org.togglz</groupId>
        <artifactId>togglz-spring-boot-starter</artifactId>
        <version>4.4.0</version>
    </dependency>
    
    <!-- Togglz Console (Admin UI) -->
    <dependency>
        <groupId>org.togglz</groupId>
        <artifactId>togglz-console</artifactId>
        <version>4.4.0</version>
    </dependency>
    
    <!-- Togglz JDBC State Repository -->
    <dependency>
        <groupId>org.togglz</groupId>
        <artifactId>togglz-spring-jdbc</artifactId>
        <version>4.4.0</version>
    </dependency>
</dependencies>
```

### 3.3 Feature Flag Definition

```java
package com.banking.config;

import org.togglz.core.Feature;
import org.togglz.core.annotation.EnabledByDefault;
import org.togglz.core.annotation.Label;
import org.togglz.core.context.FeatureContext;

/**
 * Feature flags for Online Banking System modernization.
 * 
 * Naming Convention: CATEGORY_FEATURE_DESCRIPTION
 * Categories: AUTH, ACCOUNT, TRANSACTION, UI, SECURITY, INFRA
 */
public enum BankingFeatures implements Feature {

    // ========================================
    // AUTHENTICATION FEATURES
    // ========================================
    
    @Label("Spring Security Authentication")
    AUTH_SPRING_SECURITY,
    
    @Label("BCrypt Password Hashing")
    AUTH_BCRYPT_PASSWORDS,
    
    @Label("Session-based Authentication")
    AUTH_SESSION_MANAGEMENT,
    
    @Label("Remember Me Functionality")
    AUTH_REMEMBER_ME,
    
    // ========================================
    // ACCOUNT FEATURES
    // ========================================
    
    @Label("Spring Data JPA Repositories")
    ACCOUNT_JPA_REPOSITORIES,
    
    @Label("New Account Overview Page")
    ACCOUNT_NEW_OVERVIEW_UI,
    
    @Label("Account Balance Caching")
    ACCOUNT_BALANCE_CACHE,
    
    // ========================================
    // TRANSACTION FEATURES
    // ========================================
    
    @Label("New Transaction Processing")
    TRANSACTION_NEW_PROCESSOR,
    
    @Label("Transaction Audit Logging")
    TRANSACTION_AUDIT_LOG,
    
    @Label("Real-time Balance Updates")
    TRANSACTION_REALTIME_BALANCE,
    
    // ========================================
    // UI FEATURES
    // ========================================
    
    @Label("Thymeleaf Templates")
    UI_THYMELEAF_TEMPLATES,
    
    @Label("New Login Page")
    UI_NEW_LOGIN_PAGE,
    
    @Label("New Dashboard")
    UI_NEW_DASHBOARD,
    
    @Label("Responsive Design")
    UI_RESPONSIVE_DESIGN,
    
    // ========================================
    // SECURITY FEATURES
    // ========================================
    
    @Label("CSRF Protection")
    SECURITY_CSRF_PROTECTION,
    
    @Label("SQL Injection Prevention")
    SECURITY_PREPARED_STATEMENTS,
    
    @Label("Input Validation")
    SECURITY_INPUT_VALIDATION,
    
    @Label("Rate Limiting")
    SECURITY_RATE_LIMITING,
    
    // ========================================
    // INFRASTRUCTURE FEATURES
    // ========================================
    
    @Label("HikariCP Connection Pool")
    INFRA_CONNECTION_POOL,
    
    @Label("Structured Logging")
    INFRA_STRUCTURED_LOGGING,
    
    @Label("Health Check Endpoints")
    INFRA_HEALTH_CHECKS,
    
    @Label("Metrics Collection")
    INFRA_METRICS;

    /**
     * Check if this feature is active.
     */
    public boolean isActive() {
        return FeatureContext.getFeatureManager().isActive(this);
    }
}
```

### 3.4 Feature Flag Configuration

```java
package com.banking.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.togglz.core.manager.EnumBasedFeatureProvider;
import org.togglz.core.repository.StateRepository;
import org.togglz.core.repository.jdbc.JDBCStateRepository;
import org.togglz.core.spi.FeatureProvider;
import org.togglz.core.user.FeatureUser;
import org.togglz.core.user.SimpleFeatureUser;
import org.togglz.core.user.UserProvider;

import javax.sql.DataSource;

@Configuration
public class FeatureFlagConfig {

    @Autowired
    private DataSource dataSource;

    /**
     * Provides the feature enum class.
     */
    @Bean
    public FeatureProvider featureProvider() {
        return new EnumBasedFeatureProvider(BankingFeatures.class);
    }

    /**
     * JDBC-based state repository for persistent feature states.
     */
    @Bean
    public StateRepository stateRepository() {
        return JDBCStateRepository.newBuilder(dataSource)
                .tableName("FEATURE_FLAGS")
                .createTable(true)
                .build();
    }

    /**
     * User provider for feature flag context.
     */
    @Bean
    public UserProvider userProvider() {
        return () -> {
            // Get current user from security context
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                String username = auth.getName();
                boolean isAdmin = auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                return new SimpleFeatureUser(username, isAdmin);
            }
            return new SimpleFeatureUser("anonymous", false);
        };
    }
}
```

### 3.5 Application Properties

```yaml
# application.yml
togglz:
  enabled: true
  feature-enums: com.banking.config.BankingFeatures
  console:
    enabled: true
    path: /admin/features
    secured: true
    use-management-port: false
  
  # Default feature states (can be overridden in database)
  features:
    AUTH_SPRING_SECURITY:
      enabled: false
    AUTH_BCRYPT_PASSWORDS:
      enabled: false
    AUTH_SESSION_MANAGEMENT:
      enabled: false
    ACCOUNT_JPA_REPOSITORIES:
      enabled: false
    UI_THYMELEAF_TEMPLATES:
      enabled: false
    UI_NEW_LOGIN_PAGE:
      enabled: false
    SECURITY_CSRF_PROTECTION:
      enabled: false
    SECURITY_PREPARED_STATEMENTS:
      enabled: true  # Critical security - enabled by default
    INFRA_CONNECTION_POOL:
      enabled: false
    INFRA_STRUCTURED_LOGGING:
      enabled: true  # Low risk - enabled by default
```

---

## 4. Feature Flag Usage Patterns

### 4.1 Controller-Level Flag

```java
package com.banking.controller;

import com.banking.config.BankingFeatures;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        if (BankingFeatures.UI_NEW_LOGIN_PAGE.isActive()) {
            // Route to new Thymeleaf login page
            return "login";
        } else {
            // Route to legacy JSP login page
            return "redirect:/legacy/login.html";
        }
    }
}
```

### 4.2 Service-Level Flag

```java
package com.banking.service;

import com.banking.config.BankingFeatures;
import com.banking.entity.User;
import com.banking.repository.UserRepository;
import at.favre.lib.bcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private LegacyAccountDao legacyAccountDao;

    public boolean authenticate(String username, String password) {
        if (BankingFeatures.AUTH_BCRYPT_PASSWORDS.isActive()) {
            // New BCrypt authentication
            User user = userRepository.findByUsername(username)
                    .orElse(null);
            if (user == null) {
                return false;
            }
            BCrypt.Result result = BCrypt.verifyer()
                    .verify(password.toCharArray(), user.getPasswordHash());
            return result.verified;
        } else {
            // Legacy plaintext authentication
            return legacyAccountDao.signIn(username, password) != null;
        }
    }
}
```

### 4.3 Repository-Level Flag

```java
package com.banking.service;

import com.banking.config.BankingFeatures;
import com.banking.entity.CheckingAccount;
import com.banking.repository.CheckingAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AccountService {

    @Autowired
    private CheckingAccountRepository checkingAccountRepository;
    
    @Autowired
    private LegacyCheckingAccountDao legacyDao;

    public BigDecimal getBalance(String customerId) {
        if (BankingFeatures.ACCOUNT_JPA_REPOSITORIES.isActive()) {
            // New JPA repository
            return checkingAccountRepository.findByCustomerId(customerId)
                    .map(CheckingAccount::getBalance)
                    .orElse(BigDecimal.ZERO);
        } else {
            // Legacy DAO
            return legacyDao.getBalance(customerId);
        }
    }
}
```

### 4.4 View-Level Flag (Thymeleaf)

```html
<!-- templates/account-overview.html -->
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Account Overview</title>
</head>
<body>
    <!-- Feature flag in Thymeleaf -->
    <div th:if="${@featureManager.isActive(T(com.banking.config.BankingFeatures).UI_RESPONSIVE_DESIGN)}">
        <!-- New responsive design -->
        <div class="container-fluid">
            <div class="row">
                <div class="col-md-6">
                    <div class="card">
                        <h5>Checking Account</h5>
                        <p th:text="${checkingBalance}">$0.00</p>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card">
                        <h5>Savings Account</h5>
                        <p th:text="${savingsBalance}">$0.00</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
    
    <div th:unless="${@featureManager.isActive(T(com.banking.config.BankingFeatures).UI_RESPONSIVE_DESIGN)}">
        <!-- Legacy table-based layout -->
        <table border="1">
            <tr>
                <td>Checking Account</td>
                <td th:text="${checkingBalance}">$0.00</td>
            </tr>
            <tr>
                <td>Savings Account</td>
                <td th:text="${savingsBalance}">$0.00</td>
            </tr>
        </table>
    </div>
</body>
</html>
```

### 4.5 Filter-Level Flag

```java
package com.banking.filter;

import com.banking.config.BankingFeatures;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SecurityFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                         FilterChain chain) throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // CSRF Protection (feature flagged)
        if (BankingFeatures.SECURITY_CSRF_PROTECTION.isActive()) {
            String csrfToken = httpRequest.getHeader("X-CSRF-TOKEN");
            String sessionToken = (String) httpRequest.getSession()
                    .getAttribute("CSRF_TOKEN");
            
            if ("POST".equals(httpRequest.getMethod()) && 
                !csrfToken.equals(sessionToken)) {
                httpResponse.sendError(403, "CSRF token mismatch");
                return;
            }
        }
        
        // Rate Limiting (feature flagged)
        if (BankingFeatures.SECURITY_RATE_LIMITING.isActive()) {
            // Apply rate limiting logic
            if (isRateLimited(httpRequest)) {
                httpResponse.sendError(429, "Too many requests");
                return;
            }
        }
        
        chain.doFilter(request, response);
    }
    
    private boolean isRateLimited(HttpServletRequest request) {
        // Rate limiting implementation
        return false;
    }
}
```

---

## 5. Gradual Rollout Strategy

### 5.1 Percentage-Based Rollout

```java
package com.banking.config;

import org.togglz.core.activation.Parameter;
import org.togglz.core.activation.ParameterBuilder;
import org.togglz.core.repository.FeatureState;
import org.togglz.core.spi.ActivationStrategy;
import org.togglz.core.user.FeatureUser;

/**
 * Custom activation strategy for percentage-based rollout.
 */
public class GradualRolloutStrategy implements ActivationStrategy {

    public static final String ID = "gradual-rollout";
    public static final String PARAM_PERCENTAGE = "percentage";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "Gradual Rollout";
    }

    @Override
    public boolean isActive(FeatureState featureState, FeatureUser user) {
        String percentageParam = featureState.getParameter(PARAM_PERCENTAGE);
        if (percentageParam == null) {
            return false;
        }
        
        int percentage = Integer.parseInt(percentageParam);
        if (percentage >= 100) {
            return true;
        }
        if (percentage <= 0) {
            return false;
        }
        
        // Consistent hashing based on user ID
        String userId = user.getName();
        int hash = Math.abs(userId.hashCode());
        int bucket = hash % 100;
        
        return bucket < percentage;
    }

    @Override
    public Parameter[] getParameters() {
        return new Parameter[] {
            ParameterBuilder.create(PARAM_PERCENTAGE)
                .label("Percentage")
                .description("Percentage of users to enable feature for (0-100)")
        };
    }
}
```

### 5.2 Rollout Phases

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    GRADUAL ROLLOUT PHASES                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Phase 1: Internal Testing (0%)
    ══════════════════════════════
    
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Duration: 1 week                                                                │
    │ Audience: Development team only                                                 │
    │ Percentage: 0% (enabled via user whitelist)                                     │
    │                                                                                 │
    │ Criteria to proceed:                                                            │
    │ [ ] All unit tests pass                                                         │
    │ [ ] All integration tests pass                                                  │
    │ [ ] No critical bugs found                                                      │
    │ [ ] Performance baseline established                                            │
    └─────────────────────────────────────────────────────────────────────────────────┘

    Phase 2: Canary Release (5%)
    ════════════════════════════
    
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Duration: 1 week                                                                │
    │ Audience: 5% of production users                                                │
    │ Percentage: 5%                                                                  │
    │                                                                                 │
    │ Monitoring:                                                                     │
    │ - Error rates                                                                   │
    │ - Response times                                                                │
    │ - User feedback                                                                 │
    │                                                                                 │
    │ Criteria to proceed:                                                            │
    │ [ ] Error rate < 0.1%                                                           │
    │ [ ] Response time < 2s (p95)                                                    │
    │ [ ] No critical user complaints                                                 │
    └─────────────────────────────────────────────────────────────────────────────────┘

    Phase 3: Early Adopters (25%)
    ═════════════════════════════
    
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Duration: 1 week                                                                │
    │ Audience: 25% of production users                                               │
    │ Percentage: 25%                                                                 │
    │                                                                                 │
    │ Criteria to proceed:                                                            │
    │ [ ] Error rate < 0.1%                                                           │
    │ [ ] Response time < 2s (p95)                                                    │
    │ [ ] Positive user feedback trend                                                │
    └─────────────────────────────────────────────────────────────────────────────────┘

    Phase 4: Majority (50%)
    ═══════════════════════
    
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Duration: 1 week                                                                │
    │ Audience: 50% of production users                                               │
    │ Percentage: 50%                                                                 │
    │                                                                                 │
    │ Criteria to proceed:                                                            │
    │ [ ] Error rate < 0.1%                                                           │
    │ [ ] Response time < 2s (p95)                                                    │
    │ [ ] Support ticket volume normal                                                │
    └─────────────────────────────────────────────────────────────────────────────────┘

    Phase 5: Full Rollout (100%)
    ════════════════════════════
    
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Duration: Permanent                                                             │
    │ Audience: All users                                                             │
    │ Percentage: 100%                                                                │
    │                                                                                 │
    │ Post-rollout:                                                                   │
    │ [ ] Remove feature flag code                                                    │
    │ [ ] Remove legacy code path                                                     │
    │ [ ] Update documentation                                                        │
    └─────────────────────────────────────────────────────────────────────────────────┘
```

### 5.3 Rollout Timeline by Feature

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    FEATURE ROLLOUT TIMELINE                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Week    1    2    3    4    5    6    7    8    9   10   11   12
            │    │    │    │    │    │    │    │    │    │    │    │
            ▼    ▼    ▼    ▼    ▼    ▼    ▼    ▼    ▼    ▼    ▼    ▼
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ SECURITY_PREPARED_STATEMENTS                                                  │
    │ ████████████████████████████████████████████████████████████████ 100%        │
    │ (Enabled from start - critical security)                                      │
    └───────────────────────────────────────────────────────────────────────────────┘
    
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ INFRA_STRUCTURED_LOGGING                                                      │
    │ ████████████████████████████████████████████████████████████████ 100%        │
    │ (Enabled from start - low risk)                                               │
    └───────────────────────────────────────────────────────────────────────────────┘
    
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ INFRA_CONNECTION_POOL                                                         │
    │ ░░░░░░░░████████████████████████████████████████████████████████ 100%        │
    │      5%  25%  50%  100%                                                       │
    └───────────────────────────────────────────────────────────────────────────────┘
    
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ AUTH_BCRYPT_PASSWORDS                                                         │
    │ ░░░░░░░░░░░░████████████████████████████████████████████████████ 100%        │
    │           5%  25%  50%  100%                                                  │
    └───────────────────────────────────────────────────────────────────────────────┘
    
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ ACCOUNT_JPA_REPOSITORIES                                                      │
    │ ░░░░░░░░░░░░░░░░████████████████████████████████████████████████ 100%        │
    │                5%  25%  50%  100%                                             │
    └───────────────────────────────────────────────────────────────────────────────┘
    
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ UI_NEW_LOGIN_PAGE                                                             │
    │ ░░░░░░░░░░░░░░░░░░░░████████████████████████████████████████████ 100%        │
    │                     5%  25%  50%  100%                                        │
    └───────────────────────────────────────────────────────────────────────────────┘
    
    ┌───────────────────────────────────────────────────────────────────────────────┐
    │ AUTH_SPRING_SECURITY                                                          │
    │ ░░░░░░░░░░░░░░░░░░░░░░░░████████████████████████████████████████ 100%        │
    │                         5%  25%  50%  100%                                    │
    └───────────────────────────────────────────────────────────────────────────────┘

    Legend:
    ░░░░ = Not started
    ████ = Active rollout
```

---

## 6. Monitoring & Metrics

### 6.1 Feature Flag Metrics

```java
package com.banking.metrics;

import com.banking.config.BankingFeatures;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class FeatureFlagMetrics {

    private final MeterRegistry meterRegistry;

    public FeatureFlagMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    /**
     * Record feature flag evaluation.
     */
    public void recordEvaluation(BankingFeatures feature, boolean enabled) {
        Counter.builder("feature_flag_evaluation")
                .tag("feature", feature.name())
                .tag("enabled", String.valueOf(enabled))
                .register(meterRegistry)
                .increment();
    }

    /**
     * Record feature flag error.
     */
    public void recordError(BankingFeatures feature, String errorType) {
        Counter.builder("feature_flag_error")
                .tag("feature", feature.name())
                .tag("error_type", errorType)
                .register(meterRegistry)
                .increment();
    }
}
```

### 6.2 Dashboard Metrics

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    FEATURE FLAG DASHBOARD                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Key Metrics to Monitor:
    ───────────────────────

    1. Feature Evaluation Rate
       ────────────────────────
       - Evaluations per minute by feature
       - Enabled vs disabled ratio
       - User distribution

    2. Error Rates by Feature
       ───────────────────────
       - Errors in new code path
       - Errors in legacy code path
       - Comparison between paths

    3. Performance by Feature
       ───────────────────────
       - Response time (new vs legacy)
       - Throughput (new vs legacy)
       - Resource utilization

    4. User Experience
       ────────────────
       - Conversion rates
       - Session duration
       - Error pages shown

    Grafana Dashboard Queries:
    ──────────────────────────

    # Feature evaluation rate
    sum(rate(feature_flag_evaluation_total[5m])) by (feature, enabled)

    # Error rate comparison
    sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) 
        by (feature_flag)

    # Response time comparison
    histogram_quantile(0.95, 
        sum(rate(http_server_requests_seconds_bucket[5m])) 
        by (le, feature_flag))
```

### 6.3 Alerting Rules

```yaml
# prometheus-alerts.yml
groups:
  - name: feature_flags
    rules:
      - alert: FeatureFlagHighErrorRate
        expr: |
          sum(rate(feature_flag_error_total[5m])) by (feature) > 0.01
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High error rate for feature flag {{ $labels.feature }}"
          description: "Feature {{ $labels.feature }} has error rate > 1%"

      - alert: FeatureFlagPerformanceDegradation
        expr: |
          histogram_quantile(0.95, 
            sum(rate(http_server_requests_seconds_bucket{feature_flag!=""}[5m])) 
            by (le, feature_flag)) > 2
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "Performance degradation for feature {{ $labels.feature_flag }}"
          description: "p95 latency > 2s for feature {{ $labels.feature_flag }}"

      - alert: FeatureFlagRollbackRequired
        expr: |
          sum(rate(feature_flag_error_total[5m])) by (feature) > 0.05
        for: 2m
        labels:
          severity: critical
        annotations:
          summary: "Rollback required for feature {{ $labels.feature }}"
          description: "Feature {{ $labels.feature }} has error rate > 5%"
```

---

## 7. Rollback Procedures

### 7.1 Instant Rollback

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    INSTANT ROLLBACK PROCEDURE                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Rollback Triggers:
    ───────────────────
    - Error rate > 5% for 2 minutes
    - Response time > 5s (p95) for 5 minutes
    - Critical bug discovered
    - Security vulnerability found

    Rollback Steps:
    ────────────────

    Step 1: Disable Feature Flag (Immediate)
    ─────────────────────────────────────────
    
    Option A: Admin Console
    - Navigate to /admin/features
    - Find the feature flag
    - Click "Disable"
    - Confirm action
    
    Option B: Database Update
    ```sql
    UPDATE FEATURE_FLAGS 
    SET FEATURE_ENABLED = 0 
    WHERE FEATURE_NAME = 'UI_NEW_LOGIN_PAGE';
    ```
    
    Option C: API Call
    ```bash
    curl -X POST https://banking.example.com/admin/api/features/UI_NEW_LOGIN_PAGE/disable \
         -H "Authorization: Bearer $ADMIN_TOKEN"
    ```

    Step 2: Verify Rollback (Within 1 minute)
    ─────────────────────────────────────────
    
    - Check error rates dropping
    - Verify legacy code path active
    - Confirm user experience restored

    Step 3: Investigate (Within 1 hour)
    ────────────────────────────────────
    
    - Collect logs from affected period
    - Identify root cause
    - Document findings

    Step 4: Fix and Re-enable (As needed)
    ──────────────────────────────────────
    
    - Fix identified issues
    - Test in staging
    - Re-enable with lower percentage
    - Monitor closely
```

### 7.2 Automated Rollback

```java
package com.banking.config;

import com.banking.metrics.FeatureFlagMetrics;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.togglz.core.manager.FeatureManager;
import org.togglz.core.repository.FeatureState;

@Component
public class AutomaticRollbackService {

    private static final Logger log = LoggerFactory.getLogger(AutomaticRollbackService.class);
    private static final double ERROR_THRESHOLD = 0.05; // 5%

    private final FeatureManager featureManager;
    private final MeterRegistry meterRegistry;

    public AutomaticRollbackService(FeatureManager featureManager, 
                                    MeterRegistry meterRegistry) {
        this.featureManager = featureManager;
        this.meterRegistry = meterRegistry;
    }

    @Scheduled(fixedRate = 60000) // Check every minute
    public void checkAndRollback() {
        for (BankingFeatures feature : BankingFeatures.values()) {
            if (featureManager.isActive(feature)) {
                double errorRate = getErrorRate(feature);
                if (errorRate > ERROR_THRESHOLD) {
                    log.warn("Auto-rollback triggered for feature {} due to error rate {}",
                            feature.name(), errorRate);
                    rollbackFeature(feature);
                    sendAlert(feature, errorRate);
                }
            }
        }
    }

    private double getErrorRate(BankingFeatures feature) {
        // Query metrics for error rate
        // Implementation depends on metrics backend
        return 0.0;
    }

    private void rollbackFeature(BankingFeatures feature) {
        FeatureState state = featureManager.getFeatureState(feature);
        state.setEnabled(false);
        featureManager.setFeatureState(state);
        log.info("Feature {} has been automatically disabled", feature.name());
    }

    private void sendAlert(BankingFeatures feature, double errorRate) {
        // Send alert to on-call team
        // Implementation depends on alerting system
    }
}
```

---

## 8. Feature Flag Lifecycle

### 8.1 Lifecycle Stages

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    FEATURE FLAG LIFECYCLE                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
    │ Create  │───►│  Test   │───►│ Rollout │───►│ Stable  │───►│ Remove  │
    └─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘
         │              │              │              │              │
         ▼              ▼              ▼              ▼              ▼
    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
    │ Define  │    │ Enable  │    │ Gradual │    │ 100%    │    │ Remove  │
    │ flag in │    │ for dev │    │ increase│    │ enabled │    │ flag    │
    │ code    │    │ team    │    │ %       │    │ stable  │    │ code    │
    └─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘

    Stage Details:
    ───────────────

    1. CREATE (Day 0)
       - Add feature flag enum
       - Add flag checks in code
       - Default: disabled

    2. TEST (Week 1-2)
       - Enable for development team
       - Run automated tests
       - Fix issues found

    3. ROLLOUT (Week 3-6)
       - Gradual percentage increase
       - Monitor metrics
       - Rollback if needed

    4. STABLE (Week 7-8)
       - 100% enabled
       - Monitor for 2 weeks
       - Confirm stability

    5. REMOVE (Week 9+)
       - Remove flag checks
       - Remove legacy code
       - Delete flag definition
```

### 8.2 Flag Cleanup Process

```java
package com.banking.maintenance;

import com.banking.config.BankingFeatures;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.togglz.core.manager.FeatureManager;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Component
public class FeatureFlagCleanupService {

    private static final Logger log = LoggerFactory.getLogger(FeatureFlagCleanupService.class);
    private static final int STABLE_DAYS_THRESHOLD = 30;

    // Track when features reached 100%
    private final Map<BankingFeatures, LocalDate> stableSince = new HashMap<>();

    private final FeatureManager featureManager;

    public FeatureFlagCleanupService(FeatureManager featureManager) {
        this.featureManager = featureManager;
    }

    @Scheduled(cron = "0 0 9 * * MON") // Every Monday at 9 AM
    public void checkForCleanup() {
        log.info("Checking for feature flags ready for cleanup...");
        
        for (BankingFeatures feature : BankingFeatures.values()) {
            if (featureManager.isActive(feature)) {
                LocalDate stableDate = stableSince.get(feature);
                if (stableDate == null) {
                    stableSince.put(feature, LocalDate.now());
                } else {
                    long daysSinceStable = ChronoUnit.DAYS.between(stableDate, LocalDate.now());
                    if (daysSinceStable > STABLE_DAYS_THRESHOLD) {
                        log.info("Feature {} has been stable for {} days. Consider removing flag.",
                                feature.name(), daysSinceStable);
                        createCleanupTicket(feature);
                    }
                }
            }
        }
    }

    private void createCleanupTicket(BankingFeatures feature) {
        // Create JIRA ticket or similar for flag cleanup
        log.info("Creating cleanup ticket for feature: {}", feature.name());
    }
}
```

---

## 9. Best Practices

### 9.1 Naming Conventions

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    FEATURE FLAG NAMING CONVENTIONS                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Format: CATEGORY_FEATURE_DESCRIPTION

    Categories:
    ───────────
    AUTH_       Authentication and authorization
    ACCOUNT_    Account management features
    TRANSACTION_ Transaction processing
    UI_         User interface changes
    SECURITY_   Security features
    INFRA_      Infrastructure changes

    Examples:
    ─────────
    ✓ AUTH_SPRING_SECURITY
    ✓ UI_NEW_LOGIN_PAGE
    ✓ SECURITY_CSRF_PROTECTION
    
    ✗ newLoginPage (no category, camelCase)
    ✗ FEATURE_1 (not descriptive)
    ✗ TEMP_FIX (unclear purpose)
```

### 9.2 Code Organization

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CODE ORGANIZATION BEST PRACTICES                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    DO:
    ───
    ✓ Keep flag checks at service boundaries
    ✓ Use dependency injection for testability
    ✓ Document flag purpose in enum
    ✓ Set expiration dates for release flags
    ✓ Monitor flag usage metrics

    DON'T:
    ──────
    ✗ Nest flag checks deeply
    ✗ Use flags for permanent configuration
    ✗ Leave flags in code after full rollout
    ✗ Create flags without cleanup plan
    ✗ Use flags to hide incomplete features

    Code Example (Good):
    ────────────────────
    @Service
    public class AccountService {
        
        public BigDecimal getBalance(String customerId) {
            // Single flag check at service boundary
            if (BankingFeatures.ACCOUNT_JPA_REPOSITORIES.isActive()) {
                return newImplementation(customerId);
            }
            return legacyImplementation(customerId);
        }
    }

    Code Example (Bad):
    ───────────────────
    @Service
    public class AccountService {
        
        public BigDecimal getBalance(String customerId) {
            if (BankingFeatures.ACCOUNT_JPA_REPOSITORIES.isActive()) {
                if (BankingFeatures.ACCOUNT_BALANCE_CACHE.isActive()) {
                    // Nested flags - hard to reason about
                    if (BankingFeatures.INFRA_CONNECTION_POOL.isActive()) {
                        // Even more nesting - avoid this
                    }
                }
            }
        }
    }
```

### 9.3 Testing with Feature Flags

```java
package com.banking.service;

import com.banking.config.BankingFeatures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.togglz.testing.TestFeatureManager;
import org.togglz.testing.TestFeatureManagerProvider;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Test
    void testGetBalance_withNewImplementation() {
        // Enable feature for this test
        TestFeatureManager featureManager = new TestFeatureManager(BankingFeatures.class);
        featureManager.enable(BankingFeatures.ACCOUNT_JPA_REPOSITORIES);
        TestFeatureManagerProvider.setFeatureManager(featureManager);

        AccountService service = new AccountService();
        BigDecimal balance = service.getBalance("customer123");

        // Assert new implementation behavior
        assertNotNull(balance);
    }

    @Test
    void testGetBalance_withLegacyImplementation() {
        // Disable feature for this test
        TestFeatureManager featureManager = new TestFeatureManager(BankingFeatures.class);
        featureManager.disable(BankingFeatures.ACCOUNT_JPA_REPOSITORIES);
        TestFeatureManagerProvider.setFeatureManager(featureManager);

        AccountService service = new AccountService();
        BigDecimal balance = service.getBalance("customer123");

        // Assert legacy implementation behavior
        assertNotNull(balance);
    }
}
```

---

## 10. Migration Feature Flags

### 10.1 Complete Flag List for Migration

| Flag | Category | Purpose | Default | Rollout Week |
|------|----------|---------|---------|--------------|
| SECURITY_PREPARED_STATEMENTS | Security | SQL injection prevention | ON | 1 |
| INFRA_STRUCTURED_LOGGING | Infra | SLF4J logging | ON | 1 |
| INFRA_CONNECTION_POOL | Infra | HikariCP pooling | OFF | 3 |
| AUTH_BCRYPT_PASSWORDS | Auth | Password hashing | OFF | 4 |
| ACCOUNT_JPA_REPOSITORIES | Account | Spring Data JPA | OFF | 5 |
| TRANSACTION_NEW_PROCESSOR | Transaction | New transaction logic | OFF | 6 |
| UI_NEW_LOGIN_PAGE | UI | Thymeleaf login | OFF | 7 |
| AUTH_SPRING_SECURITY | Auth | Spring Security | OFF | 8 |
| AUTH_SESSION_MANAGEMENT | Auth | HTTP sessions | OFF | 8 |
| SECURITY_CSRF_PROTECTION | Security | CSRF tokens | OFF | 9 |
| UI_NEW_DASHBOARD | UI | New dashboard | OFF | 10 |
| UI_THYMELEAF_TEMPLATES | UI | All Thymeleaf | OFF | 11 |
| SECURITY_INPUT_VALIDATION | Security | Bean validation | OFF | 12 |

### 10.2 Flag Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    FEATURE FLAG DEPENDENCIES                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Some flags depend on others being enabled first:

    INFRA_CONNECTION_POOL
            │
            └──► Required for: ACCOUNT_JPA_REPOSITORIES
                                    │
                                    └──► Required for: TRANSACTION_NEW_PROCESSOR

    AUTH_BCRYPT_PASSWORDS
            │
            └──► Required for: AUTH_SPRING_SECURITY
                                    │
                                    └──► Required for: AUTH_SESSION_MANAGEMENT
                                                            │
                                                            └──► Required for: SECURITY_CSRF_PROTECTION

    UI_NEW_LOGIN_PAGE
            │
            └──► Required for: UI_NEW_DASHBOARD
                                    │
                                    └──► Required for: UI_THYMELEAF_TEMPLATES
```

---

## 11. Appendix

### 11.1 Database Schema for Feature Flags

```sql
-- Feature flags table (created by Togglz)
CREATE TABLE FEATURE_FLAGS (
    FEATURE_NAME VARCHAR(100) PRIMARY KEY,
    FEATURE_ENABLED INT NOT NULL DEFAULT 0,
    STRATEGY_ID VARCHAR(200),
    STRATEGY_PARAMS VARCHAR(2000)
);

-- Feature flag audit log
CREATE TABLE FEATURE_FLAG_AUDIT (
    ID BIGINT IDENTITY PRIMARY KEY,
    FEATURE_NAME VARCHAR(100) NOT NULL,
    ACTION VARCHAR(50) NOT NULL,
    OLD_VALUE VARCHAR(500),
    NEW_VALUE VARCHAR(500),
    CHANGED_BY VARCHAR(100),
    CHANGED_AT DATETIME DEFAULT GETDATE()
);

-- Insert initial feature states
INSERT INTO FEATURE_FLAGS (FEATURE_NAME, FEATURE_ENABLED) VALUES
('SECURITY_PREPARED_STATEMENTS', 1),
('INFRA_STRUCTURED_LOGGING', 1),
('INFRA_CONNECTION_POOL', 0),
('AUTH_BCRYPT_PASSWORDS', 0),
('ACCOUNT_JPA_REPOSITORIES', 0),
('UI_NEW_LOGIN_PAGE', 0),
('AUTH_SPRING_SECURITY', 0);
```

### 11.2 Related Documents

| Document | Purpose |
|----------|---------|
| SPRING_BOOT_MIGRATION.md | Migration implementation details |
| CI_CD_PIPELINE.md | Deployment pipeline |
| INCREMENTAL_UPGRADE_PLAN.md | Upgrade wave planning |
| RELEASE_PLAN.md | Release schedule |

### 11.3 References

- [Togglz Documentation](https://www.togglz.org/)
- [Feature Toggles (Martin Fowler)](https://martinfowler.com/articles/feature-toggles.html)
- [LaunchDarkly Best Practices](https://launchdarkly.com/blog/feature-flag-best-practices/)

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** Before Wave 3  
**Status:** Approved

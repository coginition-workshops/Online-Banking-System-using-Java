# Refactoring Guidelines
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides comprehensive refactoring guidelines for the Online Banking System modernization project. It covers refactoring principles, code quality standards, common refactoring patterns, performance optimization, security improvements, and testing strategies to ensure a successful migration from the legacy codebase to modern Java 21 and Spring Boot 3.2.x.

---

## 1. Refactoring Principles

### 1.1 Core Principles

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    REFACTORING PRINCIPLES                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Principle 1: Incremental Changes
    ────────────────────────────────
    - Make small, focused changes
    - Each change should be independently testable
    - Commit frequently with descriptive messages
    - Avoid "big bang" refactoring
    
    Principle 2: Test-Driven Refactoring
    ────────────────────────────────────
    - Write tests before refactoring
    - Ensure tests pass before and after changes
    - Use tests as safety net
    - Increase coverage during refactoring
    
    Principle 3: Preserve Behavior
    ──────────────────────────────
    - Refactoring changes structure, not behavior
    - Verify behavior with automated tests
    - Document any intentional behavior changes
    - Use feature flags for gradual rollout
    
    Principle 4: Code Review Required
    ─────────────────────────────────
    - All refactoring requires peer review
    - Review for correctness and style
    - Ensure alignment with architecture
    - Share knowledge across team
    
    Principle 5: Document Decisions
    ───────────────────────────────
    - Record why changes were made
    - Update architecture documentation
    - Create ADRs for significant decisions
    - Maintain changelog
```

### 1.2 Refactoring Workflow

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    REFACTORING WORKFLOW                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Step 1: Identify Target
    ───────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  - Review code analysis reports                                              │
    │  - Identify code smells                                                      │
    │  - Prioritize by risk and impact                                            │
    │  - Create refactoring ticket                                                 │
    └─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
    Step 2: Prepare Tests
    ─────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  - Write characterization tests                                              │
    │  - Ensure existing tests pass                                                │
    │  - Add edge case coverage                                                    │
    │  - Document expected behavior                                                │
    └─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
    Step 3: Refactor
    ────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  - Apply refactoring pattern                                                 │
    │  - Make small, incremental changes                                           │
    │  - Run tests after each change                                               │
    │  - Commit frequently                                                         │
    └─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
    Step 4: Verify
    ──────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  - Run full test suite                                                       │
    │  - Check code coverage                                                       │
    │  - Run static analysis                                                       │
    │  - Performance testing if applicable                                         │
    └─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
    Step 5: Review and Merge
    ────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  - Create pull request                                                       │
    │  - Code review                                                               │
    │  - Address feedback                                                          │
    │  - Merge to main branch                                                      │
    └─────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. Code Quality Standards

### 2.1 Naming Conventions

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    NAMING CONVENTIONS                                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Classes and Interfaces:
    ───────────────────────
    
    Pattern: PascalCase, noun or noun phrase
    
    Good Examples:
    - Account, CheckingAccount, SavingsAccount
    - AccountService, AccountServiceImpl
    - AccountRepository
    - AccountNotFoundException
    - AccountCreatedEvent
    
    Bad Examples:
    - account (lowercase)
    - AccountMgr (abbreviation)
    - DoAccountStuff (verb phrase for class)
    
    
    Methods:
    ────────
    
    Pattern: camelCase, verb or verb phrase
    
    Good Examples:
    - getBalance(), calculateInterest()
    - deposit(BigDecimal amount)
    - transferFunds(Account from, Account to, BigDecimal amount)
    - isActive(), hasOverdraftProtection()
    
    Bad Examples:
    - GetBalance() (PascalCase)
    - balance() (missing verb)
    - doStuff() (vague)
    
    
    Variables:
    ──────────
    
    Pattern: camelCase, descriptive noun
    
    Good Examples:
    - accountBalance, transactionAmount
    - sourceAccount, destinationAccount
    - isValid, hasPermission
    
    Bad Examples:
    - ab (too short)
    - account_balance (snake_case)
    - temp, data (vague)
    
    
    Constants:
    ──────────
    
    Pattern: SCREAMING_SNAKE_CASE
    
    Good Examples:
    - MAX_TRANSACTION_AMOUNT
    - DEFAULT_INTEREST_RATE
    - MINIMUM_BALANCE_THRESHOLD
    
    Bad Examples:
    - maxTransactionAmount (camelCase)
    - MAX (too short)
    
    
    Packages:
    ─────────
    
    Pattern: lowercase, dot-separated
    
    Good Examples:
    - com.bankofj.banking.account
    - com.bankofj.banking.account.domain
    - com.bankofj.banking.account.service
    
    Bad Examples:
    - com.bankofj.Banking.Account (mixed case)
    - com.bankofj.banking.accountService (camelCase)
```

### 2.2 Code Organization

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CODE ORGANIZATION                                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Class Structure Order:
    ──────────────────────
    
    1. Static fields (constants first)
    2. Instance fields
    3. Constructors
    4. Static factory methods
    5. Public methods
    6. Package-private methods
    7. Protected methods
    8. Private methods
    9. Inner classes/interfaces
    
    
    Example:
    ────────
    
    ```java
    public class AccountService {
        
        // 1. Static fields
        private static final Logger log = LoggerFactory.getLogger(AccountService.class);
        private static final BigDecimal DEFAULT_OVERDRAFT = BigDecimal.ZERO;
        
        // 2. Instance fields
        private final AccountRepository accountRepository;
        private final TransactionService transactionService;
        private final EventPublisher eventPublisher;
        
        // 3. Constructor
        public AccountService(
                AccountRepository accountRepository,
                TransactionService transactionService,
                EventPublisher eventPublisher) {
            this.accountRepository = accountRepository;
            this.transactionService = transactionService;
            this.eventPublisher = eventPublisher;
        }
        
        // 5. Public methods
        public Account createAccount(CreateAccountRequest request) {
            // Implementation
        }
        
        public BigDecimal getBalance(UUID accountId) {
            // Implementation
        }
        
        // 8. Private methods
        private void validateRequest(CreateAccountRequest request) {
            // Implementation
        }
        
        private void publishAccountCreatedEvent(Account account) {
            // Implementation
        }
    }
    ```
    
    
    Import Order:
    ─────────────
    
    1. java.* packages
    2. javax.* / jakarta.* packages
    3. Third-party packages (org.*, com.*)
    4. Project packages
    
    Each group separated by blank line.
    No wildcard imports.
    
    
    Example:
    ────────
    
    ```java
    import java.math.BigDecimal;
    import java.time.Instant;
    import java.util.List;
    import java.util.UUID;
    
    import jakarta.validation.Valid;
    import jakarta.validation.constraints.NotNull;
    
    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;
    
    import com.bankofj.banking.account.domain.Account;
    import com.bankofj.banking.account.repository.AccountRepository;
    ```
```

### 2.3 Method Guidelines

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    METHOD GUIDELINES                                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Method Length:
    ──────────────
    - Target: 20 lines or fewer
    - Maximum: 50 lines
    - If longer, extract methods
    
    
    Parameter Count:
    ────────────────
    - Target: 3 or fewer parameters
    - Maximum: 5 parameters
    - If more, use parameter object
    
    
    Before (Too Many Parameters):
    ─────────────────────────────
    
    ```java
    public Transaction createTransaction(
            UUID fromAccountId,
            UUID toAccountId,
            BigDecimal amount,
            String currency,
            String description,
            TransactionType type,
            Instant scheduledTime) {
        // Implementation
    }
    ```
    
    
    After (Parameter Object):
    ─────────────────────────
    
    ```java
    public record CreateTransactionRequest(
        @NotNull UUID fromAccountId,
        @NotNull UUID toAccountId,
        @NotNull @Positive BigDecimal amount,
        @NotNull String currency,
        String description,
        @NotNull TransactionType type,
        Instant scheduledTime
    ) {}
    
    public Transaction createTransaction(CreateTransactionRequest request) {
        // Implementation
    }
    ```
    
    
    Single Responsibility:
    ──────────────────────
    - Each method should do one thing
    - Method name should describe what it does
    - If "and" in name, consider splitting
    
    
    Before (Multiple Responsibilities):
    ───────────────────────────────────
    
    ```java
    public void processTransactionAndSendNotification(Transaction transaction) {
        // Validate transaction
        if (transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        
        // Update balances
        Account from = accountRepository.findById(transaction.getFromAccountId()).orElseThrow();
        Account to = accountRepository.findById(transaction.getToAccountId()).orElseThrow();
        from.debit(transaction.getAmount());
        to.credit(transaction.getAmount());
        accountRepository.save(from);
        accountRepository.save(to);
        
        // Record transaction
        transaction.setStatus(TransactionStatus.COMPLETED);
        transactionRepository.save(transaction);
        
        // Send notification
        Notification notification = new Notification();
        notification.setRecipient(from.getOwner().getEmail());
        notification.setSubject("Transaction Completed");
        notification.setBody("Your transaction of " + transaction.getAmount() + " has been completed.");
        notificationService.send(notification);
    }
    ```
    
    
    After (Single Responsibility):
    ──────────────────────────────
    
    ```java
    @Transactional
    public Transaction processTransaction(Transaction transaction) {
        validateTransaction(transaction);
        executeTransfer(transaction);
        Transaction completed = completeTransaction(transaction);
        publishTransactionCompletedEvent(completed);
        return completed;
    }
    
    private void validateTransaction(Transaction transaction) {
        if (transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Amount must be positive");
        }
    }
    
    private void executeTransfer(Transaction transaction) {
        Account from = getAccountOrThrow(transaction.getFromAccountId());
        Account to = getAccountOrThrow(transaction.getToAccountId());
        from.debit(transaction.getAmount());
        to.credit(transaction.getAmount());
        accountRepository.saveAll(List.of(from, to));
    }
    
    private Transaction completeTransaction(Transaction transaction) {
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setCompletedAt(Instant.now());
        return transactionRepository.save(transaction);
    }
    
    private void publishTransactionCompletedEvent(Transaction transaction) {
        eventPublisher.publish(new TransactionCompletedEvent(transaction));
    }
    
    private Account getAccountOrThrow(UUID accountId) {
        return accountRepository.findById(accountId)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountId));
    }
    ```
```

---

## 3. Common Refactoring Patterns

### 3.1 Extract Method

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    EXTRACT METHOD                                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    When to Use:
    ────────────
    - Method is too long
    - Code block has a distinct purpose
    - Code is duplicated
    - Code needs a descriptive name
    
    
    Before:
    ───────
    
    ```java
    public void deposit(String customerId, double amount) {
        // Get connection
        DBConnection ToDB = new DBConnection();
        Connection Conn = ToDB.openConn();
        
        // Get current balance
        Statement Stmt = Conn.createStatement();
        ResultSet rs = Stmt.executeQuery(
            "SELECT Balance FROM CheckingAccount WHERE CustomerID='" + customerId + "'");
        double currentBalance = 0;
        if (rs.next()) {
            currentBalance = rs.getDouble("Balance");
        }
        rs.close();
        
        // Calculate new balance
        double newBalance = currentBalance + amount;
        
        // Update balance
        Stmt.executeUpdate(
            "UPDATE CheckingAccount SET Balance=" + newBalance + 
            " WHERE CustomerID='" + customerId + "'");
        
        // Record transaction
        String transactionNumber = "TXN" + System.currentTimeMillis();
        Stmt.executeUpdate(
            "INSERT INTO Transactions (TransactionNumber, TransactionAmount, TransactionType, " +
            "TransactionDate, CustomerID) VALUES ('" + transactionNumber + "', " + amount + 
            ", 'Deposit', GETDATE(), '" + customerId + "')");
        
        Stmt.close();
        ToDB.closeConn();
    }
    ```
    
    
    After:
    ──────
    
    ```java
    @Service
    @RequiredArgsConstructor
    public class DepositService {
        
        private final AccountRepository accountRepository;
        private final TransactionRepository transactionRepository;
        private final EventPublisher eventPublisher;
        
        @Transactional
        public Transaction deposit(UUID accountId, BigDecimal amount) {
            validateAmount(amount);
            Account account = getAccountOrThrow(accountId);
            account.credit(amount);
            Account savedAccount = accountRepository.save(account);
            Transaction transaction = recordTransaction(savedAccount, amount);
            publishDepositEvent(transaction);
            return transaction;
        }
        
        private void validateAmount(BigDecimal amount) {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Deposit amount must be positive");
            }
        }
        
        private Account getAccountOrThrow(UUID accountId) {
            return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        }
        
        private Transaction recordTransaction(Account account, BigDecimal amount) {
            Transaction transaction = Transaction.builder()
                .transactionNumber(generateTransactionNumber())
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .toAccount(account)
                .status(TransactionStatus.COMPLETED)
                .timestamp(Instant.now())
                .build();
            return transactionRepository.save(transaction);
        }
        
        private String generateTransactionNumber() {
            return "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        
        private void publishDepositEvent(Transaction transaction) {
            eventPublisher.publish(new DepositCompletedEvent(transaction));
        }
    }
    ```
```

### 3.2 Replace Conditional with Polymorphism

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    REPLACE CONDITIONAL WITH POLYMORPHISM                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    When to Use:
    ────────────
    - Switch/if-else on type
    - Same conditional in multiple places
    - Adding new types requires modifying existing code
    
    
    Before:
    ───────
    
    ```java
    public BigDecimal calculateFee(Account account) {
        String accountType = account.getAccountType();
        
        if ("CHECKING".equals(accountType)) {
            if (account.getBalance().compareTo(new BigDecimal("1000")) < 0) {
                return new BigDecimal("10.00");
            }
            return BigDecimal.ZERO;
        } else if ("SAVINGS".equals(accountType)) {
            if (account.getBalance().compareTo(new BigDecimal("500")) < 0) {
                return new BigDecimal("5.00");
            }
            return BigDecimal.ZERO;
        } else if ("MONEY_MARKET".equals(accountType)) {
            if (account.getBalance().compareTo(new BigDecimal("2500")) < 0) {
                return new BigDecimal("15.00");
            }
            return BigDecimal.ZERO;
        }
        
        throw new IllegalArgumentException("Unknown account type: " + accountType);
    }
    
    public BigDecimal calculateInterest(Account account) {
        String accountType = account.getAccountType();
        
        if ("CHECKING".equals(accountType)) {
            return BigDecimal.ZERO;
        } else if ("SAVINGS".equals(accountType)) {
            return account.getBalance()
                .multiply(new BigDecimal("0.025"))
                .divide(new BigDecimal("12"), 4, RoundingMode.HALF_UP);
        } else if ("MONEY_MARKET".equals(accountType)) {
            return account.getBalance()
                .multiply(new BigDecimal("0.040"))
                .divide(new BigDecimal("12"), 4, RoundingMode.HALF_UP);
        }
        
        throw new IllegalArgumentException("Unknown account type: " + accountType);
    }
    ```
    
    
    After:
    ──────
    
    ```java
    // Base class with abstract methods
    public sealed abstract class Account 
            permits CheckingAccount, SavingsAccount, MoneyMarketAccount {
        
        protected BigDecimal balance = BigDecimal.ZERO;
        
        public abstract BigDecimal calculateMonthlyFee();
        public abstract BigDecimal calculateMonthlyInterest();
        public abstract BigDecimal getMinimumBalance();
        
        public BigDecimal getBalance() {
            return balance;
        }
    }
    
    // Checking account implementation
    public final class CheckingAccount extends Account {
        
        private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("1000.00");
        private static final BigDecimal MONTHLY_FEE = new BigDecimal("10.00");
        
        @Override
        public BigDecimal calculateMonthlyFee() {
            return balance.compareTo(MINIMUM_BALANCE) < 0 ? MONTHLY_FEE : BigDecimal.ZERO;
        }
        
        @Override
        public BigDecimal calculateMonthlyInterest() {
            return BigDecimal.ZERO; // Checking accounts don't earn interest
        }
        
        @Override
        public BigDecimal getMinimumBalance() {
            return MINIMUM_BALANCE;
        }
    }
    
    // Savings account implementation
    public final class SavingsAccount extends Account {
        
        private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("500.00");
        private static final BigDecimal MONTHLY_FEE = new BigDecimal("5.00");
        private static final BigDecimal ANNUAL_INTEREST_RATE = new BigDecimal("0.025");
        
        @Override
        public BigDecimal calculateMonthlyFee() {
            return balance.compareTo(MINIMUM_BALANCE) < 0 ? MONTHLY_FEE : BigDecimal.ZERO;
        }
        
        @Override
        public BigDecimal calculateMonthlyInterest() {
            return balance
                .multiply(ANNUAL_INTEREST_RATE)
                .divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
        }
        
        @Override
        public BigDecimal getMinimumBalance() {
            return MINIMUM_BALANCE;
        }
    }
    
    // Money market account implementation
    public final class MoneyMarketAccount extends Account {
        
        private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("2500.00");
        private static final BigDecimal MONTHLY_FEE = new BigDecimal("15.00");
        private static final BigDecimal ANNUAL_INTEREST_RATE = new BigDecimal("0.040");
        
        @Override
        public BigDecimal calculateMonthlyFee() {
            return balance.compareTo(MINIMUM_BALANCE) < 0 ? MONTHLY_FEE : BigDecimal.ZERO;
        }
        
        @Override
        public BigDecimal calculateMonthlyInterest() {
            return balance
                .multiply(ANNUAL_INTEREST_RATE)
                .divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
        }
        
        @Override
        public BigDecimal getMinimumBalance() {
            return MINIMUM_BALANCE;
        }
    }
    
    // Service using polymorphism
    @Service
    public class AccountFeeService {
        
        public BigDecimal calculateMonthlyFee(Account account) {
            return account.calculateMonthlyFee();
        }
        
        public BigDecimal calculateMonthlyInterest(Account account) {
            return account.calculateMonthlyInterest();
        }
    }
    ```
```

### 3.3 Replace Magic Numbers with Constants

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    REPLACE MAGIC NUMBERS WITH CONSTANTS                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Before:
    ───────
    
    ```java
    public boolean canWithdraw(BigDecimal amount) {
        if (amount.compareTo(new BigDecimal("10000")) > 0) {
            return false; // Daily limit
        }
        if (balance.subtract(amount).compareTo(new BigDecimal("100")) < 0) {
            return false; // Minimum balance
        }
        if (withdrawalsToday >= 6) {
            return false; // Transaction limit
        }
        return true;
    }
    ```
    
    
    After:
    ──────
    
    ```java
    public class AccountConstants {
        
        private AccountConstants() {} // Prevent instantiation
        
        public static final BigDecimal DAILY_WITHDRAWAL_LIMIT = new BigDecimal("10000.00");
        public static final BigDecimal MINIMUM_BALANCE = new BigDecimal("100.00");
        public static final int MAX_DAILY_WITHDRAWALS = 6;
        
        public static final BigDecimal CHECKING_MINIMUM_BALANCE = new BigDecimal("1000.00");
        public static final BigDecimal SAVINGS_MINIMUM_BALANCE = new BigDecimal("500.00");
        public static final BigDecimal MONEY_MARKET_MINIMUM_BALANCE = new BigDecimal("2500.00");
        
        public static final BigDecimal SAVINGS_INTEREST_RATE = new BigDecimal("0.025");
        public static final BigDecimal MONEY_MARKET_INTEREST_RATE = new BigDecimal("0.040");
    }
    
    public boolean canWithdraw(BigDecimal amount) {
        if (amount.compareTo(AccountConstants.DAILY_WITHDRAWAL_LIMIT) > 0) {
            return false;
        }
        if (balance.subtract(amount).compareTo(AccountConstants.MINIMUM_BALANCE) < 0) {
            return false;
        }
        if (withdrawalsToday >= AccountConstants.MAX_DAILY_WITHDRAWALS) {
            return false;
        }
        return true;
    }
    ```
```

---

## 4. Security Refactoring

### 4.1 SQL Injection Prevention

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SQL INJECTION PREVENTION                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CRITICAL: All SQL queries must use parameterized queries
    
    
    Before (VULNERABLE):
    ────────────────────
    
    ```java
    // NEVER DO THIS - SQL Injection vulnerability
    public Account findByUsername(String username) {
        String sql = "SELECT * FROM Account WHERE Username = '" + username + "'";
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        // ...
    }
    
    // Attack: username = "' OR '1'='1' --"
    // Results in: SELECT * FROM Account WHERE Username = '' OR '1'='1' --'
    ```
    
    
    After (SECURE - PreparedStatement):
    ───────────────────────────────────
    
    ```java
    public Account findByUsername(String username) {
        String sql = "SELECT * FROM Account WHERE Username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapToAccount(rs);
                }
                return null;
            }
        }
    }
    ```
    
    
    After (SECURE - Spring Data JPA):
    ─────────────────────────────────
    
    ```java
    @Repository
    public interface UserRepository extends JpaRepository<User, UUID> {
        
        // Method query - automatically parameterized
        Optional<User> findByUsername(String username);
        
        // JPQL query - parameterized
        @Query("SELECT u FROM User u WHERE u.email = :email")
        Optional<User> findByEmail(@Param("email") String email);
        
        // Native query - parameterized
        @Query(value = "SELECT * FROM users WHERE status = :status", nativeQuery = true)
        List<User> findByStatus(@Param("status") String status);
    }
    ```
    
    
    After (SECURE - JdbcTemplate):
    ──────────────────────────────
    
    ```java
    @Repository
    @RequiredArgsConstructor
    public class AccountJdbcRepository {
        
        private final JdbcTemplate jdbcTemplate;
        
        public Optional<Account> findByAccountNumber(String accountNumber) {
            String sql = "SELECT * FROM accounts WHERE account_number = ?";
            List<Account> accounts = jdbcTemplate.query(
                sql,
                new Object[]{accountNumber},
                this::mapRowToAccount
            );
            return accounts.isEmpty() ? Optional.empty() : Optional.of(accounts.get(0));
        }
        
        public List<Account> findByBalanceRange(BigDecimal min, BigDecimal max) {
            String sql = "SELECT * FROM accounts WHERE balance BETWEEN ? AND ?";
            return jdbcTemplate.query(
                sql,
                new Object[]{min, max},
                this::mapRowToAccount
            );
        }
        
        private Account mapRowToAccount(ResultSet rs, int rowNum) throws SQLException {
            // Map ResultSet to Account entity
        }
    }
    ```
```

### 4.2 Password Security

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PASSWORD SECURITY                                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CRITICAL: Never store plaintext passwords
    
    
    Before (VULNERABLE):
    ────────────────────
    
    ```java
    // NEVER DO THIS - Plaintext password storage
    public boolean signIn(String username, String password) {
        String sql = "SELECT Password FROM Account WHERE Username = ?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            String storedPassword = rs.getString("Password");
            return password.equals(storedPassword); // Plaintext comparison!
        }
        return false;
    }
    ```
    
    
    After (SECURE - BCrypt):
    ────────────────────────
    
    ```java
    @Service
    @RequiredArgsConstructor
    public class AuthenticationService {
        
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtTokenProvider tokenProvider;
        private final AuditService auditService;
        
        public LoginResponse authenticate(LoginRequest request) {
            User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> {
                    auditService.logFailedLogin(request.username(), "User not found");
                    return new AuthenticationException("Invalid credentials");
                });
            
            if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
                handleFailedLogin(user);
                throw new AuthenticationException("Invalid credentials");
            }
            
            if (user.getStatus() != UserStatus.ACTIVE) {
                auditService.logFailedLogin(user.getUsername(), "Account not active");
                throw new AuthenticationException("Account is not active");
            }
            
            resetFailedLoginCount(user);
            String accessToken = tokenProvider.generateAccessToken(user);
            String refreshToken = tokenProvider.generateRefreshToken(user);
            
            auditService.logSuccessfulLogin(user.getUsername());
            
            return new LoginResponse(accessToken, refreshToken, 
                tokenProvider.getAccessTokenExpiration(), "Bearer");
        }
        
        private void handleFailedLogin(User user) {
            user.incrementFailedLoginCount();
            if (user.getFailedLoginCount() >= 5) {
                user.setStatus(UserStatus.LOCKED);
                auditService.logAccountLocked(user.getUsername());
            }
            userRepository.save(user);
            auditService.logFailedLogin(user.getUsername(), "Invalid password");
        }
        
        private void resetFailedLoginCount(User user) {
            user.setFailedLoginCount(0);
            user.setLastLoginAt(Instant.now());
            userRepository.save(user);
        }
    }
    
    @Configuration
    public class SecurityConfig {
        
        @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder(12); // Cost factor 12
        }
    }
    ```
    
    
    Password Requirements:
    ──────────────────────
    
    ```java
    public class PasswordValidator {
        
        private static final int MIN_LENGTH = 12;
        private static final int MAX_LENGTH = 128;
        private static final Pattern UPPERCASE = Pattern.compile("[A-Z]");
        private static final Pattern LOWERCASE = Pattern.compile("[a-z]");
        private static final Pattern DIGIT = Pattern.compile("[0-9]");
        private static final Pattern SPECIAL = Pattern.compile("[!@#$%^&*(),.?\":{}|<>]");
        
        public List<String> validate(String password) {
            List<String> errors = new ArrayList<>();
            
            if (password == null || password.length() < MIN_LENGTH) {
                errors.add("Password must be at least " + MIN_LENGTH + " characters");
            }
            if (password != null && password.length() > MAX_LENGTH) {
                errors.add("Password must not exceed " + MAX_LENGTH + " characters");
            }
            if (password != null && !UPPERCASE.matcher(password).find()) {
                errors.add("Password must contain at least one uppercase letter");
            }
            if (password != null && !LOWERCASE.matcher(password).find()) {
                errors.add("Password must contain at least one lowercase letter");
            }
            if (password != null && !DIGIT.matcher(password).find()) {
                errors.add("Password must contain at least one digit");
            }
            if (password != null && !SPECIAL.matcher(password).find()) {
                errors.add("Password must contain at least one special character");
            }
            
            return errors;
        }
    }
    ```
```

### 4.3 Session Management

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SESSION MANAGEMENT                                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Before (VULNERABLE - URL Parameters):
    ─────────────────────────────────────
    
    ```java
    // NEVER DO THIS - Credentials in URL
    response.sendRedirect("/afterlogin.jsp?UserID=" + username + 
                          "&CustomerName=" + customerName);
    ```
    
    
    After (SECURE - JWT Authentication):
    ────────────────────────────────────
    
    ```java
    @Component
    @RequiredArgsConstructor
    public class JwtTokenProvider {
        
        @Value("${jwt.secret}")
        private String jwtSecret;
        
        @Value("${jwt.access-token-expiration}")
        private long accessTokenExpiration;
        
        @Value("${jwt.refresh-token-expiration}")
        private long refreshTokenExpiration;
        
        public String generateAccessToken(User user) {
            Instant now = Instant.now();
            Instant expiry = now.plusMillis(accessTokenExpiration);
            
            return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("username", user.getUsername())
                .claim("roles", user.getRoles())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
        }
        
        public String generateRefreshToken(User user) {
            Instant now = Instant.now();
            Instant expiry = now.plusMillis(refreshTokenExpiration);
            
            return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("type", "refresh")
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
        }
        
        public boolean validateToken(String token) {
            try {
                Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
                return true;
            } catch (JwtException | IllegalArgumentException e) {
                return false;
            }
        }
        
        public UUID getUserIdFromToken(String token) {
            Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
            return UUID.fromString(claims.getSubject());
        }
        
        private Key getSigningKey() {
            byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
            return Keys.hmacShaKeyFor(keyBytes);
        }
    }
    
    @Component
    @RequiredArgsConstructor
    public class JwtAuthenticationFilter extends OncePerRequestFilter {
        
        private final JwtTokenProvider tokenProvider;
        private final UserDetailsService userDetailsService;
        
        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain) throws ServletException, IOException {
            
            String token = extractToken(request);
            
            if (token != null && tokenProvider.validateToken(token)) {
                UUID userId = tokenProvider.getUserIdFromToken(token);
                UserDetails userDetails = userDetailsService.loadUserByUsername(userId.toString());
                
                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request));
                
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            
            filterChain.doFilter(request, response);
        }
        
        private String extractToken(HttpServletRequest request) {
            String bearerToken = request.getHeader("Authorization");
            if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
                return bearerToken.substring(7);
            }
            return null;
        }
    }
    ```
```

---

## 5. Performance Refactoring

### 5.1 Connection Pooling

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CONNECTION POOLING                                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Before (Connection Per Request):
    ────────────────────────────────
    
    ```java
    // INEFFICIENT - Creates new connection for each operation
    public class DBConnection {
        public Connection openConn() {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return DriverManager.getConnection(
                "jdbc:sqlserver://127.0.0.1:1433;databaseName=BankOfJ",
                "sa", "password");
        }
        
        public void closeConn() {
            if (connection != null) {
                connection.close();
            }
        }
    }
    ```
    
    
    After (HikariCP Connection Pool):
    ─────────────────────────────────
    
    ```yaml
    # application.yml
    spring:
      datasource:
        url: jdbc:sqlserver://localhost:1433;databaseName=BankOfJ;encrypt=true;trustServerCertificate=true
        username: ${DB_USERNAME}
        password: ${DB_PASSWORD}
        driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
        hikari:
          pool-name: BankingHikariPool
          maximum-pool-size: 20
          minimum-idle: 5
          idle-timeout: 300000
          max-lifetime: 1200000
          connection-timeout: 30000
          leak-detection-threshold: 60000
          validation-timeout: 5000
          connection-test-query: SELECT 1
    ```
    
    
    Connection Pool Monitoring:
    ──────────────────────────
    
    ```java
    @Component
    @RequiredArgsConstructor
    public class ConnectionPoolMetrics {
        
        private final HikariDataSource dataSource;
        private final MeterRegistry meterRegistry;
        
        @PostConstruct
        public void registerMetrics() {
            HikariPoolMXBean poolMXBean = dataSource.getHikariPoolMXBean();
            
            Gauge.builder("hikari.connections.active", poolMXBean, HikariPoolMXBean::getActiveConnections)
                .description("Active connections")
                .register(meterRegistry);
            
            Gauge.builder("hikari.connections.idle", poolMXBean, HikariPoolMXBean::getIdleConnections)
                .description("Idle connections")
                .register(meterRegistry);
            
            Gauge.builder("hikari.connections.total", poolMXBean, HikariPoolMXBean::getTotalConnections)
                .description("Total connections")
                .register(meterRegistry);
            
            Gauge.builder("hikari.connections.pending", poolMXBean, HikariPoolMXBean::getThreadsAwaitingConnection)
                .description("Threads awaiting connection")
                .register(meterRegistry);
        }
    }
    ```
```

### 5.2 Caching Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CACHING STRATEGY                                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Before (No Caching):
    ────────────────────
    
    ```java
    public Account getAccount(String accountId) {
        // Always hits database
        return accountRepository.findById(accountId).orElseThrow();
    }
    ```
    
    
    After (Multi-Level Caching):
    ───────────────────────────
    
    ```java
    @Configuration
    @EnableCaching
    public class CacheConfig {
        
        @Bean
        public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
            // L1 Cache: Caffeine (in-memory)
            CaffeineCacheManager caffeineCacheManager = new CaffeineCacheManager();
            caffeineCacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(Duration.ofMinutes(5))
                .recordStats());
            
            // L2 Cache: Redis (distributed)
            RedisCacheConfiguration redisCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                    .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                    .fromSerializer(new GenericJackson2JsonRedisSerializer()));
            
            RedisCacheManager redisCacheManager = RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(redisCacheConfig)
                .withCacheConfiguration("accounts", redisCacheConfig.entryTtl(Duration.ofMinutes(15)))
                .withCacheConfiguration("users", redisCacheConfig.entryTtl(Duration.ofMinutes(60)))
                .build();
            
            // Composite cache manager
            return new CompositeCacheManager(caffeineCacheManager, redisCacheManager);
        }
    }
    
    @Service
    @RequiredArgsConstructor
    public class AccountService {
        
        private final AccountRepository accountRepository;
        private final CacheManager cacheManager;
        
        @Cacheable(value = "accounts", key = "#accountId")
        public AccountDto getAccount(UUID accountId) {
            return accountRepository.findById(accountId)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        }
        
        @CachePut(value = "accounts", key = "#result.id")
        @Transactional
        public AccountDto updateAccount(UUID accountId, UpdateAccountRequest request) {
            Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            
            account.setStatus(request.status());
            Account saved = accountRepository.save(account);
            return toDto(saved);
        }
        
        @CacheEvict(value = "accounts", key = "#accountId")
        @Transactional
        public void closeAccount(UUID accountId) {
            Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            
            account.setStatus(AccountStatus.CLOSED);
            accountRepository.save(account);
        }
        
        @CacheEvict(value = "accounts", allEntries = true)
        @Scheduled(cron = "0 0 * * * *") // Every hour
        public void evictAllAccountsCache() {
            // Cache cleared by annotation
        }
    }
    ```
```

### 5.3 Query Optimization

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    QUERY OPTIMIZATION                                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Before (N+1 Query Problem):
    ───────────────────────────
    
    ```java
    // N+1 queries: 1 for accounts + N for users
    public List<AccountDto> getAllAccounts() {
        List<Account> accounts = accountRepository.findAll();
        return accounts.stream()
            .map(account -> {
                User user = userRepository.findById(account.getUserId()).orElseThrow();
                return new AccountDto(account, user);
            })
            .toList();
    }
    ```
    
    
    After (Fetch Join):
    ───────────────────
    
    ```java
    @Repository
    public interface AccountRepository extends JpaRepository<Account, UUID> {
        
        // Single query with JOIN FETCH
        @Query("SELECT a FROM Account a JOIN FETCH a.owner WHERE a.status = :status")
        List<Account> findByStatusWithOwner(@Param("status") AccountStatus status);
        
        // Entity graph for flexible fetching
        @EntityGraph(attributePaths = {"owner", "transactions"})
        Optional<Account> findWithDetailsById(UUID id);
    }
    
    @Service
    public class AccountService {
        
        public List<AccountDto> getActiveAccounts() {
            // Single query with all data
            return accountRepository.findByStatusWithOwner(AccountStatus.ACTIVE)
                .stream()
                .map(this::toDto)
                .toList();
        }
    }
    ```
    
    
    Pagination:
    ───────────
    
    ```java
    @Repository
    public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
        
        // Paginated query
        Page<Transaction> findByAccountIdOrderByTimestampDesc(
            UUID accountId, 
            Pageable pageable
        );
        
        // Slice for infinite scroll (more efficient than Page)
        Slice<Transaction> findByAccountId(UUID accountId, Pageable pageable);
    }
    
    @Service
    public class TransactionService {
        
        public PagedResponse<TransactionDto> getTransactionHistory(
                UUID accountId, int page, int size) {
            
            Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
            Page<Transaction> transactions = transactionRepository
                .findByAccountIdOrderByTimestampDesc(accountId, pageable);
            
            List<TransactionDto> content = transactions.getContent()
                .stream()
                .map(this::toDto)
                .toList();
            
            return new PagedResponse<>(
                content,
                transactions.getNumber(),
                transactions.getSize(),
                transactions.getTotalElements(),
                transactions.getTotalPages()
            );
        }
    }
    ```
```

---

## 6. Testing Strategy

### 6.1 Unit Testing

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    UNIT TESTING                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Test Structure:
    ───────────────
    
    ```java
    @ExtendWith(MockitoExtension.class)
    class AccountServiceTest {
        
        @Mock
        private AccountRepository accountRepository;
        
        @Mock
        private TransactionService transactionService;
        
        @Mock
        private EventPublisher eventPublisher;
        
        @InjectMocks
        private AccountService accountService;
        
        // Test fixtures
        private User testUser;
        private Account testAccount;
        
        @BeforeEach
        void setUp() {
            testUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .build();
            
            testAccount = new CheckingAccount();
            testAccount.setId(UUID.randomUUID());
            testAccount.setAccountNumber("US1234567890123456");
            testAccount.setBalance(new BigDecimal("1000.00"));
            testAccount.setOwner(testUser);
        }
        
        @Nested
        @DisplayName("deposit()")
        class DepositTests {
            
            @Test
            @DisplayName("should credit account and record transaction")
            void shouldCreditAccountAndRecordTransaction() {
                // Given
                UUID accountId = testAccount.getId();
                BigDecimal amount = new BigDecimal("500.00");
                
                when(accountRepository.findById(accountId))
                    .thenReturn(Optional.of(testAccount));
                when(accountRepository.save(any(Account.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
                
                // When
                AccountDto result = accountService.deposit(accountId, amount);
                
                // Then
                assertThat(result.balance()).isEqualByComparingTo(new BigDecimal("1500.00"));
                verify(accountRepository).save(testAccount);
                verify(eventPublisher).publish(any(DepositCompletedEvent.class));
            }
            
            @Test
            @DisplayName("should throw exception for negative amount")
            void shouldThrowExceptionForNegativeAmount() {
                // Given
                UUID accountId = testAccount.getId();
                BigDecimal amount = new BigDecimal("-100.00");
                
                // When/Then
                assertThatThrownBy(() -> accountService.deposit(accountId, amount))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("positive");
            }
            
            @Test
            @DisplayName("should throw exception for non-existent account")
            void shouldThrowExceptionForNonExistentAccount() {
                // Given
                UUID accountId = UUID.randomUUID();
                BigDecimal amount = new BigDecimal("100.00");
                
                when(accountRepository.findById(accountId))
                    .thenReturn(Optional.empty());
                
                // When/Then
                assertThatThrownBy(() -> accountService.deposit(accountId, amount))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Account not found");
            }
        }
        
        @Nested
        @DisplayName("withdraw()")
        class WithdrawTests {
            
            @Test
            @DisplayName("should debit account when sufficient funds")
            void shouldDebitAccountWhenSufficientFunds() {
                // Given
                UUID accountId = testAccount.getId();
                BigDecimal amount = new BigDecimal("500.00");
                
                when(accountRepository.findById(accountId))
                    .thenReturn(Optional.of(testAccount));
                when(accountRepository.save(any(Account.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
                
                // When
                AccountDto result = accountService.withdraw(accountId, amount);
                
                // Then
                assertThat(result.balance()).isEqualByComparingTo(new BigDecimal("500.00"));
            }
            
            @Test
            @DisplayName("should throw exception for insufficient funds")
            void shouldThrowExceptionForInsufficientFunds() {
                // Given
                UUID accountId = testAccount.getId();
                BigDecimal amount = new BigDecimal("2000.00");
                
                when(accountRepository.findById(accountId))
                    .thenReturn(Optional.of(testAccount));
                
                // When/Then
                assertThatThrownBy(() -> accountService.withdraw(accountId, amount))
                    .isInstanceOf(InsufficientFundsException.class);
            }
        }
    }
    ```
```

### 6.2 Integration Testing

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    INTEGRATION TESTING                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ```java
    @SpringBootTest
    @AutoConfigureMockMvc
    @Testcontainers
    @ActiveProfiles("test")
    class AccountControllerIntegrationTest {
        
        @Container
        static MSSQLServerContainer<?> sqlServer = new MSSQLServerContainer<>(
            "mcr.microsoft.com/mssql/server:2022-latest")
            .acceptLicense();
        
        @Container
        static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);
        
        @DynamicPropertySource
        static void configureProperties(DynamicPropertyRegistry registry) {
            registry.add("spring.datasource.url", sqlServer::getJdbcUrl);
            registry.add("spring.datasource.username", sqlServer::getUsername);
            registry.add("spring.datasource.password", sqlServer::getPassword);
            registry.add("spring.redis.host", redis::getHost);
            registry.add("spring.redis.port", () -> redis.getMappedPort(6379));
        }
        
        @Autowired
        private MockMvc mockMvc;
        
        @Autowired
        private ObjectMapper objectMapper;
        
        @Autowired
        private AccountRepository accountRepository;
        
        @Autowired
        private UserRepository userRepository;
        
        private String authToken;
        private User testUser;
        
        @BeforeEach
        void setUp() throws Exception {
            // Create test user and get auth token
            testUser = createTestUser();
            authToken = obtainAuthToken(testUser);
        }
        
        @AfterEach
        void tearDown() {
            accountRepository.deleteAll();
            userRepository.deleteAll();
        }
        
        @Test
        @DisplayName("POST /api/v1/accounts - should create account")
        void shouldCreateAccount() throws Exception {
            // Given
            CreateAccountRequest request = new CreateAccountRequest(
                AccountType.CHECKING,
                new BigDecimal("1000.00"),
                "USD"
            );
            
            // When/Then
            mockMvc.perform(post("/api/v1/accounts")
                    .header("Authorization", "Bearer " + authToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountType").value("CHECKING"))
                .andExpect(jsonPath("$.balance").value(1000.00))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        }
        
        @Test
        @DisplayName("POST /api/v1/accounts/{id}/deposit - should deposit funds")
        void shouldDepositFunds() throws Exception {
            // Given
            Account account = createTestAccount(testUser);
            DepositRequest request = new DepositRequest(
                account.getId(),
                new BigDecimal("500.00"),
                "Test deposit"
            );
            
            // When/Then
            mockMvc.perform(post("/api/v1/accounts/{id}/deposit", account.getId())
                    .header("Authorization", "Bearer " + authToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1500.00));
            
            // Verify database state
            Account updated = accountRepository.findById(account.getId()).orElseThrow();
            assertThat(updated.getBalance()).isEqualByComparingTo(new BigDecimal("1500.00"));
        }
        
        @Test
        @DisplayName("POST /api/v1/accounts/{id}/withdraw - should reject insufficient funds")
        void shouldRejectInsufficientFunds() throws Exception {
            // Given
            Account account = createTestAccount(testUser);
            WithdrawRequest request = new WithdrawRequest(
                account.getId(),
                new BigDecimal("5000.00"),
                "Test withdrawal"
            );
            
            // When/Then
            mockMvc.perform(post("/api/v1/accounts/{id}/withdraw", account.getId())
                    .header("Authorization", "Bearer " + authToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INSUFFICIENT_FUNDS"));
        }
        
        private User createTestUser() {
            User user = User.builder()
                .username("testuser")
                .passwordHash(passwordEncoder.encode("password123"))
                .email("test@example.com")
                .fullName("Test User")
                .status(UserStatus.ACTIVE)
                .build();
            return userRepository.save(user);
        }
        
        private Account createTestAccount(User owner) {
            CheckingAccount account = new CheckingAccount();
            account.setAccountNumber("US" + UUID.randomUUID().toString().substring(0, 16));
            account.setBalance(new BigDecimal("1000.00"));
            account.setOwner(owner);
            account.setStatus(AccountStatus.ACTIVE);
            return accountRepository.save(account);
        }
        
        private String obtainAuthToken(User user) throws Exception {
            LoginRequest loginRequest = new LoginRequest("testuser", "password123");
            
            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();
            
            LoginResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), LoginResponse.class);
            return response.accessToken();
        }
    }
    ```
```

### 6.3 Test Coverage Requirements

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TEST COVERAGE REQUIREMENTS                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Coverage Targets:
    ─────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  Layer              │  Line Coverage  │  Branch Coverage  │  Priority       │
    ├─────────────────────┼─────────────────┼───────────────────┼─────────────────┤
    │  Domain Entities    │  90%            │  85%              │  Critical       │
    │  Services           │  85%            │  80%              │  Critical       │
    │  Controllers        │  80%            │  75%              │  High           │
    │  Repositories       │  70%            │  N/A              │  Medium         │
    │  Configuration      │  60%            │  N/A              │  Low            │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    JaCoCo Configuration:
    ─────────────────────
    
    ```xml
    <!-- pom.xml -->
    <plugin>
        <groupId>org.jacoco</groupId>
        <artifactId>jacoco-maven-plugin</artifactId>
        <version>0.8.11</version>
        <executions>
            <execution>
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
                                    <minimum>0.80</minimum>
                                </limit>
                                <limit>
                                    <counter>BRANCH</counter>
                                    <value>COVEREDRATIO</value>
                                    <minimum>0.75</minimum>
                                </limit>
                            </limits>
                        </rule>
                        <rule>
                            <element>CLASS</element>
                            <excludes>
                                <exclude>*Config</exclude>
                                <exclude>*Application</exclude>
                            </excludes>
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
    ```
```

---

## 7. Refactoring Checklist

### 7.1 Pre-Refactoring Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PRE-REFACTORING CHECKLIST                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    [ ] Code analysis report reviewed
    [ ] Refactoring scope defined
    [ ] Tests exist for affected code
    [ ] Test coverage meets minimum threshold
    [ ] Refactoring ticket created
    [ ] Architecture review completed (if significant change)
    [ ] Dependencies identified
    [ ] Rollback plan documented
```

### 7.2 Post-Refactoring Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    POST-REFACTORING CHECKLIST                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    [ ] All tests pass
    [ ] Code coverage maintained or improved
    [ ] Static analysis passes (Checkstyle, SpotBugs)
    [ ] No new security vulnerabilities
    [ ] Performance not degraded
    [ ] Documentation updated
    [ ] Code review completed
    [ ] PR merged
    [ ] Deployment verified
```

---

## 8. Related Documents

| Document | Purpose |
|----------|---------|
| CODE_ANALYSIS_REPORT.md | Code quality metrics |
| MIGRATION_PATTERNS.md | Migration patterns |
| MODULE_BOUNDARIES_AND_LANGUAGE_FEATURES.md | Java 21 features |
| CI_CD_PIPELINE.md | CI/CD configuration |
| PERFORMANCE_BASELINE.md | Performance requirements |

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 2 completion  
**Status:** Approved

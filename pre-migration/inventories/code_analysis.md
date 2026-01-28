# Legacy Code Analysis Report

## Executive Summary

This document provides a detailed analysis of the legacy Java Online Banking System codebase, identifying technical debt, security vulnerabilities, and areas requiring attention during migration.

## File Inventory Summary

| File Type | Count | Files |
|-----------|-------|-------|
| Java | 8 | Account.java, CheckingAccount.java, SavingAccount.java, Transaction.java, DBConnection.java, LoginServlet.java, SignUpServlet.java, EnquireTransaction.java |
| JSP | 7 | AccountOverview.jsp, Deposit.jsp, Withdraw.jsp, Transfer.jsp, OpenBankAccount.jsp, SignUp.jsp, afterlogin.jsp |
| HTML | 5 | index.html, login.html, SignUp.html, Logo.html, Display.html |
| **Total** | **20** | |

---

## Java Class Analysis

### 1. Account.java

**Package:** `com.mishra`

**Purpose:** User authentication and account management

**Methods:**
| Method | Parameters | Return Type | Description |
|--------|------------|-------------|-------------|
| `Account()` | UN, PassW, PassW1, NM | Constructor | Registration constructor |
| `Account()` | UN, PassW | Constructor | Login constructor |
| `signUp()` | none | boolean | Creates new user account |
| `signIn()` | none | String | Authenticates user, returns CustomerName |
| `changePassword()` | NewPassword | boolean | Updates user password |

**Security Issues:**
- SQL Injection: Uses string concatenation for SQL queries
- Plaintext passwords: No hashing or encryption
- No input validation

**Code Smell:**
```java
// VULNERABLE CODE - Line 35-36
String SQL_Command = "SELECT Username FROM Account WHERE Username ='"+Username+"'";
ResultSet Rslt = Stmt.executeQuery(SQL_Command);
```

---

### 2. CheckingAccount.java

**Package:** `com.mishra`

**Purpose:** Checking account operations

**Methods:**
| Method | Parameters | Return Type | Description |
|--------|------------|-------------|-------------|
| `CheckingAccount()` | CA_Num, Cust_Name, Cust_ID, Amt | Constructor | Full constructor |
| `CheckingAccount()` | CA_Num | Constructor | Account number only |
| `CheckingAccount()` | none | Constructor | Empty constructor |
| `openAcct()` | none | boolean | Opens new checking account |
| `getAccno()` | C_ID | String | Gets account number by customer ID |
| `getBalance()` | none | float | Gets balance by account number |
| `getBalance()` | ChkAcctNumber | float | Gets balance by specified account |
| `deposit()` | C_ID | boolean | Deposits funds |
| `Withdraw()` | C_ID | boolean | Withdraws funds |

**Security Issues:**
- SQL Injection in all database operations
- No transaction isolation
- Balance stored as float (precision issues)

**Code Smell:**
```java
// VULNERABLE CODE - Line 173
String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = '"+CheckingAccountNumber+"' AND CustomerID ='"+C_ID+"'";
```

---

### 3. SavingAccount.java

**Package:** `com.mishra`

**Purpose:** Savings account operations

**Methods:** Similar to CheckingAccount with additional interest rate handling

**Security Issues:** Same as CheckingAccount

---

### 4. Transaction.java

**Package:** `com.mishra`

**Purpose:** Transaction recording and search

**Methods:**
| Method | Parameters | Return Type | Description |
|--------|------------|-------------|-------------|
| `Transaction()` | AccountType, Cust_ID, Amt | Constructor | Deposit/Withdraw constructor |
| `Transaction()` | ToAcc, FromAcc, Cust_ID, Amt, Trans_type | Constructor | Transfer constructor |
| `Transaction()` | SD, ED | Constructor | Search constructor |
| `recordTransaction()` | none | String | Records transaction, returns transaction number |
| `searchTransaction()` | UName | Vector | Searches transactions by date range |

**Security Issues:**
- SQL Injection
- Transaction number generated with weak randomness
- Raw Vector usage (no generics)

**Code Smell:**
```java
// WEAK RANDOMNESS - Line 55-57
Random rand = new Random();
int n = rand.nextInt(9999) + 1000;
TransactionNumber = Integer.toString(n);
```

---

### 5. DBConnection.java

**Package:** `com.mishra`

**Purpose:** Database connection utility

**Methods:**
| Method | Parameters | Return Type | Description |
|--------|------------|-------------|-------------|
| `DBConnection()` | none | Constructor | Initializes connection URL |
| `openConn()` | none | Connection | Opens database connection |
| `closeConn()` | none | void | Closes database connection |
| `getNextRow()` | ResultSet, ResultSetMetaData | Vector | Extracts row data |

**Issues:**
- No connection pooling (creates new connection per operation)
- Hardcoded connection string
- Deprecated constructor usage: `new Long()`, `new Float()`, `new Double()`

**Code Smell:**
```java
// DEPRECATED API - Line 58, 61, 64
currentRow.addElement(new Long(rs.getLong(i)));
currentRow.addElement(new Double(rs.getDouble(i)));
currentRow.addElement(new Float(rs.getFloat(i)));
```

---

### 6. LoginServlet.java

**Purpose:** Handles user login requests

**Security Issues:**
- No CSRF protection
- No session management
- Credentials in URL parameters after login

---

### 7. SignUpServlet.java

**Purpose:** Handles user registration

**Security Issues:**
- No email verification
- No CAPTCHA
- Generates HTML with inline JavaScript

---

### 8. EnquireTransaction.java

**Purpose:** Transaction inquiry functionality (referenced but may be incomplete)

---

## JSP Page Analysis

### Common Issues Across All JSP Pages:

1. **No Input Sanitization:** User inputs directly used in operations
2. **URL Parameter Context:** User identity passed via URL parameters
3. **Inline JavaScript:** Client-side validation only
4. **No CSRF Tokens:** Forms lack CSRF protection
5. **Mixed Concerns:** Business logic embedded in presentation layer

### Page-Specific Analysis:

| JSP Page | Lines | Key Issues |
|----------|-------|------------|
| AccountOverview.jsp | 62 | Wrong package import (`Com.Gandhi.*`), direct DB calls |
| Deposit.jsp | 39 | Self-posting form, no server-side validation |
| Withdraw.jsp | 39 | Same as Deposit.jsp |
| Transfer.jsp | 47 | No atomicity guarantee for transfers |
| OpenBankAccount.jsp | ~50 | Account number user-provided (security risk) |
| SignUp.jsp | ~40 | Duplicate of SignUp.html functionality |
| afterlogin.jsp | 63 | Navigation hub, passes credentials in URLs |

---

## HTML Page Analysis

| HTML Page | Purpose | Issues |
|-----------|---------|--------|
| index.html | Frameset container | Deprecated frameset architecture |
| login.html | Login form | Client-side only validation |
| SignUp.html | Registration form | No password strength indicator |
| Logo.html | Header branding | Static content only |
| Display.html | Default content frame | Placeholder content |

---

## Technical Debt Summary

### Critical (Must Fix Before Migration)

| Issue | Files Affected | Risk Level |
|-------|----------------|------------|
| SQL Injection | All Java files | CRITICAL |
| Plaintext Passwords | Account.java | CRITICAL |
| No Session Management | All servlets/JSPs | CRITICAL |

### High Priority

| Issue | Files Affected | Risk Level |
|-------|----------------|------------|
| No Connection Pooling | DBConnection.java | HIGH |
| Float for Currency | All account classes | HIGH |
| No Input Validation | All files | HIGH |
| No CSRF Protection | All forms | HIGH |

### Medium Priority

| Issue | Files Affected | Risk Level |
|-------|----------------|------------|
| Deprecated APIs | DBConnection.java | MEDIUM |
| Raw Collections | Transaction.java | MEDIUM |
| No Logging Framework | All Java files | MEDIUM |
| Frameset Architecture | index.html | MEDIUM |

### Low Priority

| Issue | Files Affected | Risk Level |
|-------|----------------|------------|
| Inconsistent Naming | Various | LOW |
| Missing JavaDoc | All Java files | LOW |
| No Build Configuration | Project root | LOW |

---

## Lines of Code Summary

| Category | Lines |
|----------|-------|
| Java Code | ~1,000 |
| JSP Code | ~300 |
| HTML Code | ~150 |
| **Total** | **~1,450** |

---

## Migration Complexity Assessment

| Component | Complexity | Estimated Effort |
|-----------|------------|------------------|
| Account.java -> Auth Service | Medium | 3-4 days |
| CheckingAccount.java -> Account Service | Medium | 2-3 days |
| SavingAccount.java -> Account Service | Low | 1-2 days |
| Transaction.java -> Transaction Service | Medium | 2-3 days |
| DBConnection.java -> Spring Data JPA | Low | 1 day |
| Servlets -> REST Controllers | Medium | 2-3 days |
| JSP Pages -> React Components | High | 5-7 days |
| HTML Pages -> React Components | Low | 1-2 days |

**Total Estimated Backend Migration:** 12-16 days
**Total Estimated Frontend Migration:** 6-9 days

---

## Recommendations

1. **Immediate:** Create comprehensive test suite for legacy functionality before migration
2. **Phase 1:** Implement proper authentication with password hashing
3. **Phase 2:** Replace direct JDBC with Spring Data JPA
4. **Phase 3:** Convert JSP pages to React components
5. **Phase 4:** Add comprehensive logging and monitoring
6. **Phase 5:** Implement proper error handling and validation

---

*Analysis completed: January 2026*
*Analyst: Devin AI*

# Legacy API Endpoints Documentation

## Overview

The legacy system uses Java Servlets for handling HTTP requests. All endpoints are configured through servlet mappings (typically in web.xml, not present in repository).

## Servlet Endpoints

### 1. LoginServlet

| Property | Value |
|----------|-------|
| **URL Pattern** | `/OnlineLoginServlet` |
| **HTTP Methods** | GET, POST |
| **Source File** | `LoginServlet.java` |
| **Purpose** | User authentication |

**Request Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| UserName | String | Yes | Username for authentication |
| PassWord | String | Yes | Password for authentication |

**Response:**
- **Success:** Forwards to `/CSCI6810/afterlogin.jsp` with `Username` and `CustomerName` attributes
- **Failure:** Returns "login failed" text

**Security Issues:**
- No CSRF protection
- No rate limiting
- Credentials sent in plain form data
- No session token generation

---

### 2. SignUpServlet

| Property | Value |
|----------|-------|
| **URL Pattern** | `/SignUpServlet` |
| **HTTP Methods** | GET, POST |
| **Source File** | `SignUpServlet.java` |
| **Purpose** | User registration |

**Request Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| UsernameField | String | Yes | Desired username |
| PasswordField | String | Yes | Password |
| RePasswordField | String | Yes | Password confirmation |
| NameField | String | Yes | Customer's full name |

**Response:**
- **Success:** Renders HTML page with login form
- **Failure:** Returns "Account creation failed because of existing username or invalid username. Please try again!"

**Security Issues:**
- No email verification
- No password complexity requirements
- Password stored in plaintext
- No CAPTCHA or bot protection

---

## JSP Page Endpoints

### 3. Account Overview

| Property | Value |
|----------|-------|
| **URL Pattern** | `/CSCI6810/AccountOverview.jsp` |
| **Source File** | `AccountOverview.jsp` |
| **Purpose** | Display account balances |

**Request Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| UserID | String | Yes | Username (passed via URL) |
| CustomerName | String | Yes | Customer name (passed via URL) |

**Security Issues:**
- User context passed via URL parameters (visible in browser history, logs)
- No session validation

---

### 4. Deposit

| Property | Value |
|----------|-------|
| **URL Pattern** | `/CSCI6810/Deposit.jsp` |
| **Source File** | `Deposit.jsp` |
| **Purpose** | Deposit funds to account |

**Request Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| UserID | String | Yes | Username |
| CheckingOrSavings | String | Yes | Account type ("Checking" or "Savings") |
| AmountField | String | Yes | Amount to deposit |

**Security Issues:**
- No server-side amount validation
- No transaction confirmation

---

### 5. Withdraw

| Property | Value |
|----------|-------|
| **URL Pattern** | `/CSCI6810/Withdraw.jsp` or `/WithdrawServlet` |
| **Source File** | `Withdraw.jsp` |
| **Purpose** | Withdraw funds from account |

**Request Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| UserID | String | Yes | Username |
| CheckingOrSavings | String | Yes | Account type |
| AmountField | String | Yes | Amount to withdraw |

**Security Issues:**
- Balance validation only on server side
- No overdraft protection messaging

---

### 6. Transfer

| Property | Value |
|----------|-------|
| **URL Pattern** | `/CSCI6810/Transfer.jsp` |
| **Source File** | `Transfer.jsp` |
| **Purpose** | Transfer funds between accounts |

**Request Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| UserID | String | Yes | Username |
| FromCheckingOrSavings | String | Yes | Source account type |
| ToCheckingOrSavings | String | Yes | Destination account type |
| AmountField | String | Yes | Amount to transfer |

**Security Issues:**
- No transaction atomicity guarantee
- No confirmation step

---

### 7. Inquire Transactions

| Property | Value |
|----------|-------|
| **URL Pattern** | `/CSCI6810/InquireTransactions.jsp` |
| **Source File** | `InquireTransactions.jsp` (referenced, may be separate) |
| **Purpose** | Search transaction history |

**Request Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| UserID | String | Yes | Username |
| CustomerName | String | Yes | Customer name |
| Startdate | String | No | Start date for search |
| Enddate | String | No | End date for search |

---

### 8. Open Bank Account

| Property | Value |
|----------|-------|
| **URL Pattern** | `/CSCI6810/OpenBankAccount.jsp` or `/CSCI6810/PreOpenBankAccount.jsp` |
| **Source File** | `OpenBankAccount.jsp` |
| **Purpose** | Open new checking/savings account |

**Request Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| UserID | String | Yes | Username |
| CustomerName | String | Yes | Customer name |
| AccountNumber | String | Yes | Desired account number |
| OpeningDeposit | String | Yes | Initial deposit amount |
| CheckingOrSavings | String | Yes | Account type to open |

---

## Navigation Flow

```
index.html (Frameset)
    |
    +-- Logo.html (Header frame)
    |
    +-- login.html (Menu frame)
    |       |
    |       +-- [Login] --> LoginServlet --> afterlogin.jsp
    |       |
    |       +-- [Sign Up] --> SignUp.html --> SignUpServlet
    |
    +-- Display.html (Content frame)
            |
            +-- afterlogin.jsp (Navigation hub)
                    |
                    +-- AccountOverview.jsp
                    +-- OpenBankAccount.jsp
                    +-- Deposit.jsp
                    +-- Withdraw.jsp
                    +-- Transfer.jsp
                    +-- InquireTransactions.jsp
```

## New REST API Mapping

| Legacy Endpoint | New REST Endpoint | HTTP Method |
|-----------------|-------------------|-------------|
| `/OnlineLoginServlet` | `/api/v1/auth/login` | POST |
| `/SignUpServlet` | `/api/v1/auth/register` | POST |
| `AccountOverview.jsp` | `/api/v1/accounts/overview` | GET |
| `Deposit.jsp` | `/api/v1/accounts/deposit` | POST |
| `Withdraw.jsp` | `/api/v1/accounts/withdraw` | POST |
| `Transfer.jsp` | `/api/v1/accounts/transfer` | POST |
| `OpenBankAccount.jsp` | `/api/v1/accounts/checking` | POST |
| `OpenBankAccount.jsp` | `/api/v1/accounts/savings` | POST |
| `InquireTransactions.jsp` | `/api/v1/transactions/search` | GET |

# Online Banking System using Java

A web-based online banking system built with **Java Servlets**, **JSP**, and **Microsoft SQL Server**. Provides core banking operations including account management, deposits, withdrawals, transfers, and transaction inquiries through a frameset-based browser UI.

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Usage](#usage)
- [Known Limitations & Security Notes](#known-limitations--security-notes)

---

## Features

- **User Registration & Authentication** — Sign up with username/password; login with credential validation
- **Account Management** — Open new Checking and/or Savings accounts with an opening deposit
- **Account Overview** — View current balances for both Checking and Savings accounts
- **Deposits** — Deposit funds into Checking or Savings accounts
- **Withdrawals** — Withdraw funds (with balance validation) from Checking or Savings accounts
- **Transfers** — Transfer funds between Checking and Savings accounts
- **Transaction Inquiry** — Search transaction history by date range

---

## Architecture

The application follows an **MVC-like layered architecture**:

```
┌──────────────────────────────────────────────────────────┐
│                   Presentation Layer                      │
│  index.html (frameset) → login.html, Logo.html,          │
│  Display.html, afterlogin.jsp, AccountOverview.jsp,      │
│  Deposit.jsp, Withdraw.jsp, Transfer.jsp,                │
│  OpenBankAccount.jsp, SignUp.jsp/html                     │
├──────────────────────────────────────────────────────────┤
│                   Controller Layer                        │
│  LoginServlet.java          SignUpServlet.java            │
│  (authentication)           (registration)                │
├──────────────────────────────────────────────────────────┤
│                 Business Logic (Entity) Layer             │
│  Account.java        CheckingAccount.java                │
│  SavingAccount.java  Transaction.java                    │
│  EnquireTransaction.java                                 │
├──────────────────────────────────────────────────────────┤
│                   Data Access Layer                       │
│  DBConnection.java                                       │
│  (JDBC → Microsoft SQL Server)                           │
└──────────────────────────────────────────────────────────┘
```

### Frameset Layout

The UI uses an HTML frameset (`index.html`) with three frames:

| Frame     | Height    | Content                                                  |
|-----------|-----------|----------------------------------------------------------|
| `logo`    | 53px      | `Logo.html` — "Bank of Java" branding                   |
| `menu`    | 100px     | `login.html` → replaced by `afterlogin.jsp` after login  |
| `display` | Remaining | Main content area for banking operations                 |

---

## Project Structure

```
Online-Banking-System-using-Java/
│
├── Account.java              # Entity: user authentication & registration
├── CheckingAccount.java      # Entity: checking account operations
├── SavingAccount.java        # Entity: savings account operations
├── Transaction.java          # Entity: transaction recording & searching
├── EnquireTransaction.java   # Utility: fetch transaction records for display
├── DBConnection.java         # Data Access: JDBC connection management
│
├── LoginServlet.java         # Controller: handles login POST requests
├── SignUpServlet.java        # Controller: handles registration POST requests
│
├── index.html                # Entry point: frameset container
├── login.html                # Login form (loaded in 'menu' frame)
├── Logo.html                 # Branding header (loaded in 'logo' frame)
├── Display.html              # Default content (loaded in 'display' frame)
├── SignUp.html               # Registration form
│
├── afterlogin.jsp            # Post-login navigation bar with operation tabs
├── AccountOverview.jsp       # Displays checking/savings balances
├── Deposit.jsp               # Deposit form and processing
├── Withdraw.jsp              # Withdrawal form and processing
├── Transfer.jsp              # Transfer form and processing
├── OpenBankAccount.jsp       # Open new account form and processing
├── SignUp.jsp                # Registration processing
│
└── README.md                 # This file
```

---

## Database Schema

The application uses **Microsoft SQL Server** with the database `JavaClass`. Below are the four tables:

### Account

| Column     | Type        | Description              |
|------------|-------------|--------------------------|
| Username   | varchar(50) | Primary key; login ID    |
| Password   | varchar(50) | User's password          |
| Name       | varchar(50) | User's full display name |

### CheckingAccount

| Column                | Type        | Description                           |
|-----------------------|-------------|---------------------------------------|
| CheckingAccountNumber | varchar(50) | Unique account number                 |
| CustomerName          | varchar(50) | Account holder's name                 |
| Balance               | float       | Current balance                       |
| CustomerID            | varchar(50) | Foreign key → Account.Username        |

### SavingAccount

| Column               | Type        | Description                           |
|----------------------|-------------|---------------------------------------|
| SavingAccountNumber  | varchar(50) | Unique account number                 |
| CustomerName         | varchar(50) | Account holder's name                 |
| Balance              | float       | Current balance                       |
| CustomerID           | varchar(50) | Foreign key → Account.Username        |

### Transactions

| Column            | Type        | Description                                    |
|-------------------|-------------|------------------------------------------------|
| TransactionNumber | varchar(50) | Unique ID (generated from system time)         |
| TransactionAmount | float       | Amount of the transaction                      |
| TransactionType   | varchar(50) | Type: Deposit, Withdraw, or Transfer           |
| TransactionTime   | varchar(50) | Time of the transaction                        |
| TransactionDate   | varchar(50) | Date of the transaction                        |
| FromAccount       | varchar(50) | Source account number                          |
| ToAccount         | varchar(50) | Destination account number (for transfers)     |
| CustomerID        | varchar(50) | Foreign key → Account.Username                 |

---

## Prerequisites

- **Java JDK** 8 or higher
- **Apache Tomcat** (or compatible Servlet container)
- **Microsoft SQL Server** with a database named `JavaClass`
- **Microsoft JDBC Driver for SQL Server** (`mssql-jdbc-*.jar` in classpath)

---

## Setup & Installation

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Cognition-Partner-Workshops/Online-Banking-System-using-Java.git
   ```

2. **Set up the database:**
   - Create a SQL Server database named `JavaClass`
   - Create the four tables (`Account`, `CheckingAccount`, `SavingAccount`, `Transactions`) using the schema above
   - The application connects to `jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true`

3. **Deploy to Tomcat:**
   - Copy Java source files to the appropriate `WEB-INF/classes/com/mishra/` directory
   - Compile the Java files (or use your IDE's build process)
   - Place JSP and HTML files in the web application root
   - Configure servlet mappings in `web.xml`:
     ```xml
     <servlet-mapping>
         <servlet-name>LoginServlet</servlet-name>
         <url-pattern>/OnlineLoginServlet</url-pattern>
     </servlet-mapping>
     <servlet-mapping>
         <servlet-name>SignUpServlet</servlet-name>
         <url-pattern>/SignUpServlet</url-pattern>
     </servlet-mapping>
     ```

4. **Add JDBC driver:**
   - Place `mssql-jdbc-*.jar` in `WEB-INF/lib/` or Tomcat's `lib/` directory

5. **Start the application:**
   - Start your SQL Server instance
   - Start Tomcat
   - Navigate to `http://localhost:8080/<context-path>/index.html`

---

## Usage

1. **Register:** Click "Sign Up" on the login page to create a new account
2. **Login:** Enter your username and password
3. **Open Accounts:** Use the "Open Bank Account" tab to create Checking/Savings accounts
4. **Banking Operations:** Use the navigation tabs for:
   - **Account Overview** — View balances (default tab)
   - **Deposit** — Add funds to an account
   - **Withdraw** — Remove funds from an account
   - **Transfer** — Move funds between accounts
   - **Inquire Transaction** — Search transactions by date range
5. **Logout:** Click the "Logout" tab to end your session

---

## Known Limitations & Security Notes

- **Passwords stored in plain text** — The `Account` table stores passwords without hashing or encryption
- **No session management** — User identity is passed via URL parameters (`UserID`) rather than HTTP sessions, which is vulnerable to parameter tampering
- **SQL injection risk** — Queries use string concatenation instead of parameterized/prepared statements
- **No HTTPS** — The application does not enforce encrypted connections
- **Connection-per-operation** — Each database operation opens and closes a new JDBC connection (no connection pooling)
- **Integrated Security** — The JDBC connection uses Windows Integrated Security, which requires the application server to run under an appropriate Windows account
- **Frameset-based UI** — Uses HTML framesets (deprecated in HTML5); not responsive or mobile-friendly
- **No input validation** — Limited server-side validation of user inputs (amounts, account numbers)
- **No CSRF protection** — Forms do not include anti-CSRF tokens

---

## Original Project Description

This was a project for a Java class (CSCI 6810 — Java and the Internet) where the requirements were:

1. Create database tables for `CheckingAccount`, `SavingsAccount`, and `Transactions`
2. Develop entity classes (`SavingsAccount.java`, `Transaction.java`) with transaction recording
3. Implement account opening with initial deposits
4. Develop use cases for Account Overview, Inquire Transactions, Deposit, and Withdraw
5. Organize functionalities as tabs in one window after successful login
 

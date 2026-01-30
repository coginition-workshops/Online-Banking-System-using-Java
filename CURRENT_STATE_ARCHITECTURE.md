# Current State Architecture
## Online Banking System

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive analysis of the current architecture of the Online Banking System. The system is a legacy Java Servlet/JSP web application originally developed as an educational project (CSCI 6810, 2012-2018). The architecture reflects patterns and practices from that era, with significant technical debt and security vulnerabilities that require modernization.

---

## 1. System Context Diagram

The System Context Diagram shows the Online Banking System and its interactions with external entities.

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              SYSTEM CONTEXT DIAGRAM                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

                                    ┌─────────────┐
                                    │   Banking   │
                                    │  Customer   │
                                    │   (User)    │
                                    └──────┬──────┘
                                           │
                                           │ HTTP/HTTPS
                                           │ (Web Browser)
                                           ▼
                              ┌────────────────────────┐
                              │                        │
                              │   Online Banking       │
                              │      System            │
                              │                        │
                              │  ┌──────────────────┐  │
                              │  │ Java Servlet/JSP │  │
                              │  │   Application    │  │
                              │  └──────────────────┘  │
                              │                        │
                              └───────────┬────────────┘
                                          │
                                          │ JDBC
                                          │ (TCP/IP Port 1433)
                                          ▼
                              ┌────────────────────────┐
                              │                        │
                              │   Microsoft SQL        │
                              │      Server            │
                              │                        │
                              │  ┌──────────────────┐  │
                              │  │  OnlineBanking   │  │
                              │  │    Database      │  │
                              │  └──────────────────┘  │
                              │                        │
                              └────────────────────────┘


    ┌─────────────────────────────────────────────────────────────────────────────┐
    │ LEGEND                                                                       │
    ├─────────────────────────────────────────────────────────────────────────────┤
    │  ┌─────┐                                                                    │
    │  │     │  = External Actor / System                                         │
    │  └─────┘                                                                    │
    │                                                                             │
    │  ┌─────────────────┐                                                        │
    │  │                 │  = System Boundary                                     │
    │  │  ┌───────────┐  │                                                        │
    │  │  │ Component │  │                                                        │
    │  │  └───────────┘  │                                                        │
    │  └─────────────────┘                                                        │
    │                                                                             │
    │  ────────►  = Data Flow with Protocol                                       │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 1.1 External Entities

| Entity | Type | Description | Interface |
|--------|------|-------------|-----------|
| Banking Customer | Human Actor | End user accessing banking services | Web Browser (HTTP/HTTPS) |
| SQL Server Database | External System | Persistent data storage | JDBC over TCP/IP (Port 1433) |

### 1.2 System Boundaries

The Online Banking System boundary encompasses:
- Java Servlet container (e.g., Apache Tomcat)
- Java application code (Servlets, JSPs, Java classes)
- Static web resources (HTML, CSS)

---

## 2. Container Diagram

The Container Diagram shows the high-level technology choices and how containers communicate.

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              CONTAINER DIAGRAM                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

                                    ┌─────────────┐
                                    │   Banking   │
                                    │  Customer   │
                                    └──────┬──────┘
                                           │
                                           │ HTTPS (Port 443)
                                           │ or HTTP (Port 8080)
                                           ▼
┌──────────────────────────────────────────────────────────────────────────────────────┐
│                           SERVLET CONTAINER (e.g., Tomcat 9.x)                       │
│                                                                                      │
│  ┌────────────────────────────────────────────────────────────────────────────────┐  │
│  │                         WEB APPLICATION (WAR)                                  │  │
│  │                                                                                │  │
│  │  ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐            │  │
│  │  │   Presentation  │    │    Business     │    │  Data Access    │            │  │
│  │  │     Layer       │───▶│     Layer       │───▶│     Layer       │            │  │
│  │  │                 │    │                 │    │                 │            │  │
│  │  │  • JSP Pages    │    │  • Account.java │    │  • DBConnection │            │  │
│  │  │  • HTML Files   │    │  • Checking     │    │  • JDBC Calls   │            │  │
│  │  │  • Servlets     │    │    Account.java │    │                 │            │  │
│  │  │                 │    │  • Savings      │    │                 │            │  │
│  │  │                 │    │    Account.java │    │                 │            │  │
│  │  └─────────────────┘    └─────────────────┘    └────────┬────────┘            │  │
│  │                                                         │                      │  │
│  └─────────────────────────────────────────────────────────┼──────────────────────┘  │
│                                                            │                         │
└────────────────────────────────────────────────────────────┼─────────────────────────┘
                                                             │
                                                             │ JDBC
                                                             │ (SQL Server Driver)
                                                             ▼
                                              ┌────────────────────────┐
                                              │   Microsoft SQL        │
                                              │      Server            │
                                              │                        │
                                              │  Tables:               │
                                              │  • Customer            │
                                              │  • Account             │
                                              │  • Transaction         │
                                              │  • CheckingAccount     │
                                              │  • SavingsAccount      │
                                              └────────────────────────┘
```

### 2.1 Container Inventory

| Container | Technology | Purpose | Port |
|-----------|------------|---------|------|
| Servlet Container | Apache Tomcat 9.x (assumed) | Hosts web application | 8080/443 |
| Web Application | Java Servlet 4.0 / JSP 2.3 | Business logic and UI | N/A |
| Database Server | Microsoft SQL Server | Data persistence | 1433 |

### 2.2 Communication Protocols

| From | To | Protocol | Security |
|------|-----|----------|----------|
| Browser | Servlet Container | HTTP/HTTPS | TLS (if configured) |
| Web Application | Database | JDBC/TDS | None (plaintext) |

---

## 3. Component Diagram

The Component Diagram shows the internal structure of the web application.

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              COMPONENT DIAGRAM                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────────────────────┐
│                              WEB APPLICATION                                         │
│                                                                                      │
│  ┌─────────────────────────────────────────────────────────────────────────────────┐ │
│  │                         PRESENTATION LAYER                                      │ │
│  │                                                                                 │ │
│  │  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐    │ │
│  │  │ LoginServlet  │  │ Display.html  │  │ Deposit.jsp   │  │ Withdraw.jsp  │    │ │
│  │  │               │  │               │  │               │  │               │    │ │
│  │  │ Authenticates │  │ Entry point   │  │ Deposit form  │  │ Withdraw form │    │ │
│  │  │ users         │  │ with frames   │  │ and process   │  │ and process   │    │ │
│  │  └───────┬───────┘  └───────────────┘  └───────┬───────┘  └───────┬───────┘    │ │
│  │          │                                     │                  │             │ │
│  │  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐    │ │
│  │  │ Transfer.jsp  │  │ AccountOver   │  │ Transaction   │  │ OpenAccount   │    │ │
│  │  │               │  │ view.jsp      │  │ History.jsp   │  │ .jsp          │    │ │
│  │  │ Fund transfer │  │               │  │               │  │               │    │ │
│  │  │ between accts │  │ Account list  │  │ Transaction   │  │ New account   │    │ │
│  │  └───────┬───────┘  └───────┬───────┘  └───────┬───────┘  └───────┬───────┘    │ │
│  │          │                  │                  │                  │             │ │
│  └──────────┼──────────────────┼──────────────────┼──────────────────┼─────────────┘ │
│             │                  │                  │                  │               │
│             ▼                  ▼                  ▼                  ▼               │
│  ┌─────────────────────────────────────────────────────────────────────────────────┐ │
│  │                          BUSINESS LAYER                                         │ │
│  │                                                                                 │ │
│  │  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐    │ │
│  │  │   Account     │  │  Checking     │  │   Savings     │  │   Enquire     │    │ │
│  │  │   .java       │  │  Account.java │  │  Account.java │  │  Transaction  │    │ │
│  │  │               │  │               │  │               │  │  .java        │    │ │
│  │  │ • login()     │  │ • deposit()   │  │ • deposit()   │  │               │    │ │
│  │  │ • getAccounts │  │ • withdraw()  │  │ • withdraw()  │  │ • getHistory()│    │ │
│  │  │ • getBalance  │  │ • transfer()  │  │ • transfer()  │  │ • search()    │    │ │
│  │  │ • createAcct  │  │ • getBalance  │  │ • getBalance  │  │               │    │ │
│  │  └───────┬───────┘  └───────┬───────┘  └───────┬───────┘  └───────┬───────┘    │ │
│  │          │                  │                  │                  │             │ │
│  └──────────┼──────────────────┼──────────────────┼──────────────────┼─────────────┘ │
│             │                  │                  │                  │               │
│             ▼                  ▼                  ▼                  ▼               │
│  ┌─────────────────────────────────────────────────────────────────────────────────┐ │
│  │                         DATA ACCESS LAYER                                       │ │
│  │                                                                                 │ │
│  │  ┌─────────────────────────────────────────────────────────────────────────┐   │ │
│  │  │                        DBConnection.java                                │   │ │
│  │  │                                                                         │   │ │
│  │  │  • getConnection() - Returns JDBC Connection                            │   │ │
│  │  │  • Hardcoded credentials: sa / 1234                                     │   │ │
│  │  │  • Connection string: jdbc:sqlserver://localhost:1433                   │   │ │
│  │  │  • No connection pooling                                                │   │ │
│  │  │  • No connection validation                                             │   │ │
│  │  │                                                                         │   │ │
│  │  └─────────────────────────────────────────────────────────────────────────┘   │ │
│  │                                                                                 │ │
│  └─────────────────────────────────────────────────────────────────────────────────┘ │
│                                                                                      │
└──────────────────────────────────────────────────────────────────────────────────────┘
```

### 3.1 Component Inventory

| Component | Type | File | Responsibility |
|-----------|------|------|----------------|
| LoginServlet | Servlet | LoginServlet.java | User authentication |
| Display | HTML | Display.html | Main frameset layout |
| AccountOverview | JSP | AccountOverview.jsp | Display account list |
| Deposit | JSP | Deposit.jsp | Handle deposits |
| Withdraw | JSP | Withdraw.jsp | Handle withdrawals |
| Transfer | JSP | Transfer.jsp | Inter-account transfers |
| TransactionHistory | JSP | TransactionHistory.jsp | View transactions |
| OpenAccount | JSP | OpenAccount.jsp | Create new accounts |
| Account | Java Class | Account.java | Account business logic |
| CheckingAccount | Java Class | CheckingAccount.java | Checking-specific logic |
| SavingsAccount | Java Class | SavingsAccount.java | Savings-specific logic |
| EnquireTransaction | Java Class | EnquireTransaction.java | Transaction queries |
| DBConnection | Java Class | DBConnection.java | Database connectivity |

---

## 4. Data Flow Diagrams

### 4.1 Login Flow

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              LOGIN DATA FLOW                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌──────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  User    │     │ LoginServlet │     │   Account    │     │  Database    │
│ Browser  │     │    .java     │     │    .java     │     │  (SQL Svr)   │
└────┬─────┘     └──────┬───────┘     └──────┬───────┘     └──────┬───────┘
     │                  │                    │                    │
     │  1. POST /login  │                    │                    │
     │  username=xxx    │                    │                    │
     │  password=yyy    │                    │                    │
     │─────────────────▶│                    │                    │
     │                  │                    │                    │
     │                  │  2. login(user,    │                    │
     │                  │     password)      │                    │
     │                  │───────────────────▶│                    │
     │                  │                    │                    │
     │                  │                    │  3. SQL Query      │
     │                  │                    │  SELECT * FROM     │
     │                  │                    │  Customer WHERE    │
     │                  │                    │  username='xxx'    │
     │                  │                    │  AND password='yyy'│
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  4. ResultSet      │
     │                  │                    │◀───────────────────│
     │                  │                    │                    │
     │                  │  5. Customer       │                    │
     │                  │     object or null │                    │
     │                  │◀───────────────────│                    │
     │                  │                    │                    │
     │  6. Redirect to  │                    │                    │
     │  Display.html    │                    │                    │
     │  ?username=xxx   │                    │                    │
     │  &password=yyy   │                    │                    │
     │◀─────────────────│                    │                    │
     │                  │                    │                    │

    ┌─────────────────────────────────────────────────────────────────────────────┐
    │ SECURITY ISSUES IN THIS FLOW:                                               │
    │                                                                             │
    │ 1. Credentials passed in URL (visible in browser history, logs)             │
    │ 2. Password compared in plaintext (no hashing)                              │
    │ 3. SQL query uses string concatenation (SQL injection vulnerable)           │
    │ 4. No session management (credentials passed on every request)              │
    │ 5. No CSRF protection                                                       │
    │ 6. No rate limiting on login attempts                                       │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 4.2 Transaction Flow (Deposit/Withdraw)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           TRANSACTION DATA FLOW                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌──────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  User    │     │ Deposit.jsp  │     │  Checking    │     │  Database    │
│ Browser  │     │              │     │  Account.java│     │  (SQL Svr)   │
└────┬─────┘     └──────┬───────┘     └──────┬───────┘     └──────┬───────┘
     │                  │                    │                    │
     │  1. GET Deposit  │                    │                    │
     │  .jsp?user=xxx   │                    │                    │
     │  &pass=yyy       │                    │                    │
     │─────────────────▶│                    │                    │
     │                  │                    │                    │
     │  2. Deposit form │                    │                    │
     │◀─────────────────│                    │                    │
     │                  │                    │                    │
     │  3. POST amount  │                    │                    │
     │  =500&acct=12345 │                    │                    │
     │─────────────────▶│                    │                    │
     │                  │                    │                    │
     │                  │  4. deposit(       │                    │
     │                  │     acctNo, amt)   │                    │
     │                  │───────────────────▶│                    │
     │                  │                    │                    │
     │                  │                    │  5. UPDATE Account │
     │                  │                    │  SET balance =     │
     │                  │                    │  balance + 500     │
     │                  │                    │  WHERE acctNo =    │
     │                  │                    │  '12345'           │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  6. INSERT INTO    │
     │                  │                    │  Transaction       │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  7. Rows affected  │
     │                  │                    │◀───────────────────│
     │                  │                    │                    │
     │                  │  8. Success/Fail   │                    │
     │                  │◀───────────────────│                    │
     │                  │                    │                    │
     │  9. Confirmation │                    │                    │
     │  message         │                    │                    │
     │◀─────────────────│                    │                    │
     │                  │                    │                    │

    ┌─────────────────────────────────────────────────────────────────────────────┐
    │ SECURITY ISSUES IN THIS FLOW:                                               │
    │                                                                             │
    │ 1. No transaction isolation (race conditions possible)                      │
    │ 2. SQL injection in account number and amount                               │
    │ 3. No input validation on amount (negative values?)                         │
    │ 4. No authorization check (can deposit to any account?)                     │
    │ 5. No audit logging                                                         │
    │ 6. Credentials in URL parameters                                            │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 4.3 Transfer Flow

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                            TRANSFER DATA FLOW                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌──────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  User    │     │ Transfer.jsp │     │  Checking    │     │  Database    │
│ Browser  │     │              │     │  Account.java│     │  (SQL Svr)   │
└────┬─────┘     └──────┬───────┘     └──────┬───────┘     └──────┬───────┘
     │                  │                    │                    │
     │  1. Transfer     │                    │                    │
     │  request         │                    │                    │
     │─────────────────▶│                    │                    │
     │                  │                    │                    │
     │                  │  2. transfer(      │                    │
     │                  │  from, to, amt)    │                    │
     │                  │───────────────────▶│                    │
     │                  │                    │                    │
     │                  │                    │  3. Check balance  │
     │                  │                    │  SELECT balance    │
     │                  │                    │  FROM Account      │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  4. Balance value  │
     │                  │                    │◀───────────────────│
     │                  │                    │                    │
     │                  │                    │  5. UPDATE source  │
     │                  │                    │  balance -= amt    │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  6. UPDATE dest    │
     │                  │                    │  balance += amt    │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │                    │  7. INSERT trans   │
     │                  │                    │  record (x2)       │
     │                  │                    │───────────────────▶│
     │                  │                    │                    │
     │                  │  8. Result         │                    │
     │                  │◀───────────────────│                    │
     │                  │                    │                    │
     │  9. Confirmation │                    │                    │
     │◀─────────────────│                    │                    │
     │                  │                    │                    │

    ┌─────────────────────────────────────────────────────────────────────────────┐
    │ CRITICAL ISSUES IN THIS FLOW:                                               │
    │                                                                             │
    │ 1. NO TRANSACTION MANAGEMENT - Steps 5, 6, 7 are not atomic                 │
    │    If step 6 fails, money is lost from source but not added to dest         │
    │ 2. Race condition between balance check (3-4) and update (5)                │
    │ 3. SQL injection in all parameters                                          │
    │ 4. No authorization - can transfer from any account                         │
    │ 5. No overdraft protection                                                  │
    └─────────────────────────────────────────────────────────────────────────────┘
```

---

## 5. Database Schema

### 5.1 Entity Relationship Diagram

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                         ENTITY RELATIONSHIP DIAGRAM                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────┐          ┌─────────────────────┐
    │      CUSTOMER       │          │       ACCOUNT       │
    ├─────────────────────┤          ├─────────────────────┤
    │ PK  customer_id     │──────┐   │ PK  account_number  │
    │     username        │      │   │ FK  customer_id     │◀─┐
    │     password        │      └──▶│     account_type    │  │
    │     first_name      │          │     balance         │  │
    │     last_name       │          │     created_date    │  │
    │     email           │          │     status          │  │
    │     phone           │          └──────────┬──────────┘  │
    │     address         │                     │             │
    │     created_date    │                     │ 1           │
    └─────────────────────┘                     │             │
                                                │             │
                                                ▼ *           │
                                   ┌─────────────────────┐    │
                                   │    TRANSACTION      │    │
                                   ├─────────────────────┤    │
                                   │ PK  transaction_id  │    │
                                   │ FK  account_number  │────┘
                                   │     trans_type      │
                                   │     amount          │
                                   │     trans_date      │
                                   │     description     │
                                   │     balance_after   │
                                   └─────────────────────┘


    ┌─────────────────────────────────────────────────────────────────────────────┐
    │ RELATIONSHIPS:                                                              │
    │                                                                             │
    │ CUSTOMER (1) ────────── (*) ACCOUNT                                         │
    │   One customer can have multiple accounts                                   │
    │                                                                             │
    │ ACCOUNT (1) ────────── (*) TRANSACTION                                      │
    │   One account can have multiple transactions                                │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 5.2 Table Definitions (Inferred)

| Table | Column | Type | Constraints | Notes |
|-------|--------|------|-------------|-------|
| **Customer** | customer_id | INT | PK, IDENTITY | Auto-increment |
| | username | VARCHAR(50) | UNIQUE, NOT NULL | Login identifier |
| | password | VARCHAR(50) | NOT NULL | **PLAINTEXT - CRITICAL ISSUE** |
| | first_name | VARCHAR(50) | | |
| | last_name | VARCHAR(50) | | |
| | email | VARCHAR(100) | | |
| | phone | VARCHAR(20) | | |
| **Account** | account_number | VARCHAR(20) | PK | Account identifier |
| | customer_id | INT | FK | References Customer |
| | account_type | VARCHAR(20) | | 'Checking' or 'Savings' |
| | balance | DECIMAL(15,2) | | Current balance |
| | status | VARCHAR(20) | | 'Active', 'Closed', etc. |
| **Transaction** | transaction_id | INT | PK, IDENTITY | Auto-increment |
| | account_number | VARCHAR(20) | FK | References Account |
| | trans_type | VARCHAR(20) | | 'Deposit', 'Withdraw', 'Transfer' |
| | amount | DECIMAL(15,2) | | Transaction amount |
| | trans_date | DATETIME | | Transaction timestamp |
| | description | VARCHAR(200) | | Transaction notes |

---

## 6. Technology Stack Details

### 6.1 Current Technology Stack

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           TECHNOLOGY STACK                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              PRESENTATION TIER                                       │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────┐   ┌─────────────┐   ┌─────────────┐   ┌─────────────┐            │
│   │    HTML     │   │    JSP      │   │    CSS      │   │ JavaScript  │            │
│   │   (4.01)    │   │   (2.3)     │   │  (Basic)    │   │   (None)    │            │
│   │             │   │             │   │             │   │             │            │
│   │ Framesets   │   │ Scriptlets  │   │ Inline      │   │ Not used    │            │
│   │ (Deprecated)│   │ (Legacy)    │   │ styles      │   │             │            │
│   └─────────────┘   └─────────────┘   └─────────────┘   └─────────────┘            │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              APPLICATION TIER                                        │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                         Java SE (Target: 8+)                                │   │
│   │                                                                             │   │
│   │   Uses: java.time, java.sql, java.util.Vector                              │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                      Java Servlet API (javax.servlet)                       │   │
│   │                                                                             │   │
│   │   Version: 4.0 (Java EE 8) - DEPRECATED, replaced by jakarta.servlet       │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                         Servlet Container                                   │   │
│   │                                                                             │   │
│   │   Assumed: Apache Tomcat 9.x (supports javax.servlet)                       │   │
│   │   Note: Tomcat 10+ requires jakarta.servlet                                 │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                DATA TIER                                             │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                         JDBC Driver                                         │   │
│   │                                                                             │   │
│   │   Driver: com.microsoft.sqlserver.jdbc.SQLServerDriver                      │   │
│   │   Version: Unknown (likely outdated)                                        │   │
│   │   Connection: Direct JDBC, no pooling                                       │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                      Microsoft SQL Server                                   │   │
│   │                                                                             │   │
│   │   Database: OnlineBanking                                                   │   │
│   │   Port: 1433 (default)                                                      │   │
│   │   Authentication: SQL Server (sa/1234 - HARDCODED)                          │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 6.2 Technology Version Matrix

| Layer | Technology | Current Version | Status | EOL Risk |
|-------|------------|-----------------|--------|----------|
| Runtime | Java SE | 8+ (code compatible) | Active | Medium (2030) |
| Web Framework | Servlet API | 4.0 (javax) | Deprecated | High |
| View | JSP | 2.3 | Legacy | High |
| UI | HTML | 4.01 (Framesets) | Deprecated | Medium |
| Database | SQL Server | Unknown | Active | Low |
| JDBC Driver | mssql-jdbc | Unknown | Likely outdated | Medium |
| Build Tool | None | N/A | Missing | Critical |
| Testing | None | N/A | Missing | Critical |

---

## 7. Infrastructure Architecture

### 7.1 Deployment Architecture (Assumed)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                         DEPLOYMENT ARCHITECTURE                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

                              ┌─────────────────┐
                              │    Internet     │
                              └────────┬────────┘
                                       │
                                       ▼
                              ┌─────────────────┐
                              │    Firewall     │
                              │   (Assumed)     │
                              └────────┬────────┘
                                       │
                                       │ Port 80/443
                                       ▼
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              APPLICATION SERVER                                      │
│                                                                                      │
│  ┌───────────────────────────────────────────────────────────────────────────────┐  │
│  │                           Operating System                                    │  │
│  │                        (Windows/Linux - Unknown)                              │  │
│  │                                                                               │  │
│  │  ┌─────────────────────────────────────────────────────────────────────────┐  │  │
│  │  │                        JVM (Java 8+)                                    │  │  │
│  │  │                                                                         │  │  │
│  │  │  ┌───────────────────────────────────────────────────────────────────┐  │  │  │
│  │  │  │                    Apache Tomcat 9.x                              │  │  │  │
│  │  │  │                                                                   │  │  │  │
│  │  │  │  ┌─────────────────────────────────────────────────────────────┐  │  │  │  │
│  │  │  │  │              OnlineBanking.war                              │  │  │  │  │
│  │  │  │  │                                                             │  │  │  │  │
│  │  │  │  │  • Servlets                                                 │  │  │  │  │
│  │  │  │  │  • JSP Pages                                                │  │  │  │  │
│  │  │  │  │  • Java Classes                                             │  │  │  │  │
│  │  │  │  │  • Static Resources                                         │  │  │  │  │
│  │  │  │  └─────────────────────────────────────────────────────────────┘  │  │  │  │
│  │  │  │                                                                   │  │  │  │
│  │  │  └───────────────────────────────────────────────────────────────────┘  │  │  │
│  │  │                                                                         │  │  │
│  │  └─────────────────────────────────────────────────────────────────────────┘  │  │
│  │                                                                               │  │
│  └───────────────────────────────────────────────────────────────────────────────┘  │
│                                                                                      │
└──────────────────────────────────────────┬──────────────────────────────────────────┘
                                           │
                                           │ JDBC (Port 1433)
                                           ▼
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              DATABASE SERVER                                         │
│                                                                                      │
│  ┌───────────────────────────────────────────────────────────────────────────────┐  │
│  │                        Microsoft SQL Server                                   │  │
│  │                                                                               │  │
│  │  ┌─────────────────────────────────────────────────────────────────────────┐  │  │
│  │  │                      OnlineBanking Database                             │  │  │
│  │  │                                                                         │  │  │
│  │  │  • Customer Table                                                       │  │  │
│  │  │  • Account Table                                                        │  │  │
│  │  │  • Transaction Table                                                    │  │  │
│  │  └─────────────────────────────────────────────────────────────────────────┘  │  │
│  │                                                                               │  │
│  └───────────────────────────────────────────────────────────────────────────────┘  │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 7.2 Infrastructure Gaps

| Gap | Description | Risk | Recommendation |
|-----|-------------|------|----------------|
| No Load Balancer | Single point of failure | High | Add load balancer |
| No CDN | Static assets served from app server | Medium | Implement CDN |
| No Caching | Every request hits database | High | Add Redis/Memcached |
| No Monitoring | No visibility into system health | Critical | Add APM tools |
| No Logging | No centralized logging | Critical | Add ELK stack |
| No Backup | Unknown backup strategy | Critical | Implement backup |

---

## 8. Security Architecture

### 8.1 Current Security Posture

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                         SECURITY ARCHITECTURE                                        │
│                            (Current State)                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              AUTHENTICATION                                          │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   Current Implementation:                                                            │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │  User ──▶ LoginServlet ──▶ Account.login() ──▶ SQL Query ──▶ Database      │   │
│   │                                                                             │   │
│   │  SELECT * FROM Customer WHERE username='xxx' AND password='yyy'             │   │
│   │                              ▲                          ▲                   │   │
│   │                              │                          │                   │   │
│   │                         SQL Injection            Plaintext Password         │   │
│   │                          Vulnerable                  Comparison             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   Issues:                                                                            │
│   [X] No password hashing                                                            │
│   [X] SQL injection in login query                                                   │
│   [X] No account lockout after failed attempts                                       │
│   [X] No multi-factor authentication                                                 │
│   [X] No password complexity requirements                                            │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              SESSION MANAGEMENT                                      │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   Current Implementation:                                                            │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │  Credentials passed in URL parameters on EVERY request:                     │   │
│   │                                                                             │   │
│   │  /AccountOverview.jsp?username=john&password=secret123                      │   │
│   │  /Deposit.jsp?username=john&password=secret123&amount=500                   │   │
│   │  /Transfer.jsp?username=john&password=secret123&from=123&to=456             │   │
│   │                                                                             │   │
│   │  Exposed in:                                                                │   │
│   │  • Browser history                                                          │   │
│   │  • Server access logs                                                       │   │
│   │  • Network traffic (if not HTTPS)                                           │   │
│   │  • Referrer headers                                                         │   │
│   │  • Browser bookmarks                                                        │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   Issues:                                                                            │
│   [X] No HTTP session usage                                                          │
│   [X] Credentials in URL (GET parameters)                                            │
│   [X] No session timeout                                                             │
│   [X] No session invalidation on logout                                              │
│   [X] Session fixation vulnerability                                                 │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              INPUT VALIDATION                                        │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   Current Implementation:                                                            │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │  String amount = request.getParameter("amount");                            │   │
│   │  String accountNo = request.getParameter("accountNo");                      │   │
│   │                                                                             │   │
│   │  // Direct use in SQL without validation                                    │   │
│   │  String sql = "UPDATE Account SET balance = balance + " + amount +          │   │
│   │               " WHERE account_number = '" + accountNo + "'";                │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   Issues:                                                                            │
│   [X] No input sanitization                                                          │
│   [X] No type validation                                                             │
│   [X] No length validation                                                           │
│   [X] No whitelist validation                                                        │
│   [X] SQL injection in all database operations                                       │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              DATA PROTECTION                                         │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   Issues:                                                                            │
│   [X] Passwords stored in plaintext                                                  │
│   [X] No encryption at rest                                                          │
│   [X] HTTPS not enforced (unknown)                                                   │
│   [X] Database credentials hardcoded                                                 │
│   [X] No data masking in logs                                                        │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 8.2 Security Control Matrix

| Control | Status | Gap | Priority |
|---------|--------|-----|----------|
| Authentication | Weak | Plaintext passwords, SQL injection | Critical |
| Authorization | Missing | No role-based access | Critical |
| Session Management | Missing | Credentials in URL | Critical |
| Input Validation | Missing | No validation anywhere | Critical |
| Output Encoding | Missing | XSS vulnerable | High |
| Cryptography | Missing | No encryption | Critical |
| Error Handling | Weak | Stack traces exposed | Medium |
| Logging | Missing | No audit trail | High |
| CSRF Protection | Missing | No tokens | High |

---

## 9. Code Structure Analysis

### 9.1 File Inventory

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           FILE STRUCTURE                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

Online-Banking-System-using-Java/
│
├── Java Source Files (Business Logic)
│   ├── Account.java              [Core account operations, login]
│   ├── CheckingAccount.java      [Checking account operations]
│   ├── SavingsAccount.java       [Savings account operations]
│   ├── EnquireTransaction.java   [Transaction history queries]
│   ├── DBConnection.java         [Database connectivity]
│   └── LoginServlet.java         [Authentication servlet]
│
├── JSP Files (Presentation + Logic)
│   ├── AccountOverview.jsp       [Account listing]
│   ├── Deposit.jsp               [Deposit form and processing]
│   ├── Withdraw.jsp              [Withdrawal form and processing]
│   ├── Transfer.jsp              [Transfer form and processing]
│   ├── TransactionHistory.jsp    [Transaction listing]
│   └── OpenAccount.jsp           [New account creation]
│
├── HTML Files (Static Content)
│   └── Display.html              [Main frameset layout]
│
└── Configuration (Missing)
    ├── (No web.xml)              [Servlet configuration]
    ├── (No pom.xml)              [Maven build]
    ├── (No build.gradle)         [Gradle build]
    └── (No application.properties) [Configuration]
```

### 9.2 Code Metrics

| Metric | Value | Assessment |
|--------|-------|------------|
| Total Java Files | 6 | Small codebase |
| Total JSP Files | 6 | Moderate view layer |
| Total HTML Files | 1 | Minimal static content |
| Lines of Code (Est.) | ~1,500 | Small application |
| Test Files | 0 | No testing |
| Configuration Files | 0 | No build/config management |
| Documentation Files | 1 (README) | Minimal documentation |

### 9.3 Code Quality Issues

| Issue | Files Affected | Severity |
|-------|---------------|----------|
| SQL Injection | All Java files | Critical |
| Hardcoded Credentials | DBConnection.java | Critical |
| No Input Validation | All JSP files | Critical |
| Deprecated APIs | Account.java, CheckingAccount.java | Medium |
| Raw Types (no generics) | EnquireTransaction.java | Low |
| Mixed Concerns (JSP scriptlets) | All JSP files | Medium |
| No Error Handling | All files | High |
| No Logging | All files | Medium |

---

## 10. Integration Points

### 10.1 Current Integrations

| Integration | Type | Protocol | Status |
|-------------|------|----------|--------|
| SQL Server Database | Internal | JDBC/TDS | Active |
| Web Browser | External | HTTP/HTTPS | Active |

### 10.2 Missing Integrations

| Integration | Purpose | Priority |
|-------------|---------|----------|
| Email Service | Notifications, password reset | High |
| SMS Gateway | 2FA, alerts | Medium |
| Payment Networks | ACH, wire transfers | Future |
| Credit Bureau | Credit checks | Future |
| Fraud Detection | Transaction monitoring | High |
| Audit System | Compliance logging | Critical |

---

## 11. Performance Characteristics

### 11.1 Current Performance Profile

| Aspect | Current State | Issue |
|--------|--------------|-------|
| Connection Management | New connection per request | No pooling |
| Caching | None | Every request hits DB |
| Query Optimization | Unknown | No indexes visible |
| Session State | None | Re-authentication per request |
| Static Resources | Served by Tomcat | No CDN |

### 11.2 Performance Risks

| Risk | Impact | Likelihood |
|------|--------|------------|
| Connection exhaustion | System unavailable | High |
| Slow queries | Poor user experience | Medium |
| Memory leaks | System crash | Medium |
| No horizontal scaling | Cannot handle growth | High |

---

## 12. Appendix

### 12.1 File-to-Component Mapping

| File | Layer | Components Used | Database Tables |
|------|-------|-----------------|-----------------|
| LoginServlet.java | Presentation | Account | Customer |
| AccountOverview.jsp | Presentation | Account | Account |
| Deposit.jsp | Presentation | CheckingAccount, SavingsAccount | Account, Transaction |
| Withdraw.jsp | Presentation | CheckingAccount, SavingsAccount | Account, Transaction |
| Transfer.jsp | Presentation | CheckingAccount, SavingsAccount | Account, Transaction |
| TransactionHistory.jsp | Presentation | EnquireTransaction | Transaction |
| OpenAccount.jsp | Presentation | Account | Account |
| Account.java | Business | DBConnection | Customer, Account |
| CheckingAccount.java | Business | DBConnection | Account, Transaction |
| SavingsAccount.java | Business | DBConnection | Account, Transaction |
| EnquireTransaction.java | Business | DBConnection | Transaction |
| DBConnection.java | Data Access | - | - |

### 12.2 References

- UPGRADE_ASSESSMENT_REPORT.md - Detailed upgrade recommendations
- TECH_DEBT_REGISTER.md - Technical debt inventory
- CVE_REPORT.md - Security vulnerability report
- DEPENDENCY_MATRIX.md - Dependency analysis
- BUSINESS_CASE.md - Financial justification

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After modernization planning  
**Status:** Complete - Current State Documented

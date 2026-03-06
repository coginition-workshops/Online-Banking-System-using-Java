# Online Banking System using Java

A web-based banking application developed for CSCI 6810 (Java and the Internet) coursework. The system enables bank customers to manage their financial accounts through a browser interface, performing common banking operations such as account creation, deposits, withdrawals, transfers, and transaction history inquiries.

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Setup and Prerequisites](#setup-and-prerequisites)
- [Application Flow](#application-flow)
- [File Descriptions](#file-descriptions)
- [API / Servlet Endpoints](#api--servlet-endpoints)

## Features

- **User Registration & Authentication**: Create new accounts and log in with username/password
- **Account Overview**: View current balances for checking and savings accounts
- **Open Account**: Create new checking and/or savings accounts with initial deposits
- **Deposit**: Add funds to either checking or savings accounts
- **Withdraw**: Remove funds from accounts (with balance validation)
- **Transfer**: Move money between checking and savings accounts
- **Transaction History**: Search past transactions by date range

## Architecture

This application follows a **Java Servlet/JSP** architecture with a **frameset-based UI**:

```
+-----------+     +------------------+     +------------------+     +-------------+
|  Browser  | --> | HTML/JSP Pages   | --> | Servlets (Java)  | --> | SQL Server  |
| (Client)  |     | (Presentation)   |     | (Controllers)    |     | (Database)  |
+-----------+     +------------------+     +------------------+     +-------------+
                         |                        |
                         v                        v
                  +------------------+     +------------------+
                  | JavaScript       |     | Entity Classes   |
                  | (Validation)     |     | (Business Logic) |
                  +------------------+     +------------------+
```

### Layers

| Layer | Technology | Description |
|-------|-----------|-------------|
| **Presentation** | HTML, JSP, JavaScript | Frameset UI with forms for banking operations |
| **Controller** | Java Servlets | `LoginServlet`, `SignUpServlet` handle HTTP requests |
| **Business Logic** | Java Classes | `Account`, `CheckingAccount`, `SavingAccount`, `Transaction` |
| **Data Access** | JDBC | `DBConnection` utility class for SQL Server connectivity |
| **Database** | Microsoft SQL Server | Stores accounts, balances, and transaction records |

## Project Structure

```
Online-Banking-System-using-Java/
|
|-- index.html                  # Application entry point (frameset container)
|-- Logo.html                   # Header frame - "Bank of Java" branding
|-- login.html                  # Login form (pre-authentication)
|-- Display.html                # Default content area (pre-login prompt)
|-- SignUp.html                 # New user registration form
|
|-- afterlogin.jsp              # Post-auth navigation hub (tab bar)
|-- AccountOverview.jsp         # Account balances display (default tab)
|-- OpenBankAccount.jsp         # New account creation form
|-- Deposit.jsp                 # Fund deposit form
|-- Withdraw.jsp                # Fund withdrawal form
|-- Transfer.jsp                # Fund transfer form (between accounts)
|-- SignUp.jsp                  # Registration processing page
|
|-- Account.java                # User authentication & registration entity
|-- CheckingAccount.java        # Checking account operations entity
|-- SavingAccount.java          # Savings account operations entity
|-- Transaction.java            # Transaction recording & search entity
|-- EnquireTransaction.java     # Transaction inquiry helper class
|-- DBConnection.java           # JDBC database connection utility
|-- LoginServlet.java           # Login request handler (servlet)
|-- SignUpServlet.java          # Registration request handler (servlet)
|
|-- README.md                   # This file
```

## Database Schema

The application uses Microsoft SQL Server with the following tables:

### Account Table
Stores user credentials for authentication.

| Column | Type | Description |
|--------|------|-------------|
| `Username` | VARCHAR(50), **PK** | Unique user identifier |
| `Password` | VARCHAR(50) | User's password |
| `Name` | VARCHAR(50) | Customer's full name |

### CheckingAccount Table
Stores checking account details and balances.

| Column | Type | Description |
|--------|------|-------------|
| `CheckingAccountNumber` | VARCHAR(50), **PK** | Unique account number |
| `CustomerName` | VARCHAR(50) | Account holder's name |
| `Balance` | FLOAT | Current account balance |
| `CustomerID` | VARCHAR(50), **FK** | References `Account.Username` |

### SavingAccount Table
Stores savings account details and balances.

| Column | Type | Description |
|--------|------|-------------|
| `SavingAccountNumber` | VARCHAR(50), **PK** | Unique account number |
| `CustomerName` | VARCHAR(50) | Account holder's name |
| `Balance` | FLOAT | Current account balance |
| `InterestRate` | FLOAT | Interest rate for the account |
| `CustomerID` | VARCHAR(50), **FK** | References `Account.Username` |

### Transactions Table
Records all financial transactions (deposits, withdrawals, transfers).

| Column | Type | Description |
|--------|------|-------------|
| `TransactionNumber` | VARCHAR(50), **PK** | Unique transaction ID (randomly generated) |
| `TransactionAmount` | FLOAT | Monetary amount of the transaction |
| `TransactionType` | VARCHAR(50) | Type: "Deposit", "Withdraw", or "Transfer" |
| `TransactionTime` | VARCHAR(50) | Time of transaction (HH:mm:ss) |
| `TransactionDate` | VARCHAR(50) | Date of transaction (yyyy-MM-dd) |
| `FromAccount` | VARCHAR(50) | Source account (for transfers) |
| `ToAccount` | VARCHAR(50) | Destination account |
| `CustomerID` | VARCHAR(50), **FK** | References `Account.Username` |

### SQL Table Creation Scripts

```sql
CREATE TABLE Account (
    Username VARCHAR(50) PRIMARY KEY,
    Password VARCHAR(50),
    Name VARCHAR(50)
);

CREATE TABLE CheckingAccount (
    CheckingAccountNumber VARCHAR(50) PRIMARY KEY,
    CustomerName VARCHAR(50),
    Balance FLOAT,
    CustomerID VARCHAR(50) FOREIGN KEY REFERENCES Account(Username)
);

CREATE TABLE SavingAccount (
    SavingAccountNumber VARCHAR(50) PRIMARY KEY,
    CustomerName VARCHAR(50),
    Balance FLOAT,
    InterestRate FLOAT,
    CustomerID VARCHAR(50) FOREIGN KEY REFERENCES Account(Username)
);

CREATE TABLE Transactions (
    TransactionNumber VARCHAR(50) PRIMARY KEY,
    TransactionAmount FLOAT,
    TransactionType VARCHAR(50),
    TransactionTime VARCHAR(50),
    TransactionDate VARCHAR(50),
    FromAccount VARCHAR(50),
    ToAccount VARCHAR(50),
    CustomerID VARCHAR(50) FOREIGN KEY REFERENCES Account(Username)
);
```

## Setup and Prerequisites

### Requirements
- **Java JDK** 8 or higher
- **Apache Tomcat** (or compatible servlet container)
- **Microsoft SQL Server** (local instance at `127.0.0.1:1433`)
- **SQL Server JDBC Driver** (`com.microsoft.sqlserver.jdbc.SQLServerDriver`)

### Database Configuration
The database connection is configured in `DBConnection.java`:
- **URL**: `jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass`
- **Authentication**: Windows Integrated Security
- To modify the connection settings, edit the `DBConnection()` constructor

### Deployment Steps
1. Set up a Microsoft SQL Server instance and create a database named `JavaClass`
2. Execute the SQL table creation scripts above to set up the schema
3. Deploy the application to a servlet container (e.g., Tomcat) with the context path `/CSCI6810`
4. Ensure the SQL Server JDBC driver JAR is in the application's classpath
5. Access the application at `http://localhost:<port>/CSCI6810/index.html`

## Application Flow

### User Registration
```
SignUp.html --> SignUp.jsp (or SignUpServlet)
    |
    +--> Account.signUp()
         |
         +--> Check if username exists in DB
         +--> If unique: INSERT into Account table
         +--> Display success page with login form
```

### User Login
```
login.html --> LoginServlet.doPost()
    |
    +--> Account.signIn()
         |
         +--> SELECT from Account table (match username + password)
         +--> If valid: forward to afterlogin.jsp with user context
         +--> If invalid: display "login failed"
```

### Banking Operations (Post-Login)
```
afterlogin.jsp (Navigation Hub)
    |
    +--> Account Overview  --> AccountOverview.jsp
    +--> Open Account      --> OpenBankAccount.jsp
    +--> Deposit           --> Deposit.jsp
    +--> Withdraw          --> Withdraw.jsp
    +--> Transfer          --> Transfer.jsp
    +--> Inquire Trans.    --> InquireTransactions.jsp
```

### Example: Deposit Flow
```
1. User selects "Deposit" tab in afterlogin.jsp
2. Deposit.jsp renders form (account type dropdown + amount field)
3. User submits form (POST back to Deposit.jsp)
4. Server-side logic:
   a. CheckingAccount.deposit() or SavingAccount.deposit()
   b. SELECT current balance from DB
   c. Calculate new balance (current + deposit amount)
   d. UPDATE account with new balance
   e. Transaction.recordTransaction() - INSERT into Transactions table
5. Confirmation displayed to user
```

## File Descriptions

### Java Entity Classes (package `com.mishra`)

| File | Purpose | Key Methods |
|------|---------|-------------|
| `Account.java` | User authentication and registration | `signUp()`, `signIn()`, `changePassword()` |
| `CheckingAccount.java` | Checking account CRUD operations | `openAcct()`, `deposit()`, `Withdraw()`, `getBalance()`, `getAccno()` |
| `SavingAccount.java` | Savings account CRUD operations | `openAcct()`, `deposit()`, `Withdraw()`, `getBalance()`, `getAccno()` |
| `Transaction.java` | Transaction recording and search | `recordTransaction()`, `searchTransaction()` |
| `EnquireTransaction.java` | Transaction inquiry helper | `FetchTransaction()` |
| `DBConnection.java` | Database connection management | `openConn()`, `closeConn()`, `getNextRow()` |

### Java Servlet Controllers

| File | URL Mapping | Purpose |
|------|-------------|---------|
| `LoginServlet.java` | `/OnlineLoginServlet` | Processes login form, authenticates user |
| `SignUpServlet.java` | `/SignUpServlet` | Processes registration form, creates account |

### UI Pages

| File | Frame | Purpose |
|------|-------|---------|
| `index.html` | - | Main frameset container (entry point) |
| `Logo.html` | logo | "Bank of Java" branding header |
| `login.html` | menu | Pre-auth login form |
| `Display.html` | display | Pre-login prompt message |
| `SignUp.html` | display | User registration form |
| `afterlogin.jsp` | menu | Post-auth navigation tab bar |
| `AccountOverview.jsp` | display | Account balances summary |
| `OpenBankAccount.jsp` | display | New account creation form |
| `Deposit.jsp` | display | Fund deposit form |
| `Withdraw.jsp` | display | Fund withdrawal form |
| `Transfer.jsp` | display | Fund transfer form |
| `SignUp.jsp` | display | Registration processing |

## API / Servlet Endpoints

| Endpoint | Method | Parameters | Description |
|----------|--------|------------|-------------|
| `/OnlineLoginServlet` | POST | `UserName`, `PassWord` | Authenticate user credentials |
| `/SignUpServlet` | POST | `UsernameField`, `PasswordField`, `RePasswordField`, `NameField` | Register new user |
| `/CSCI6810/Deposit.jsp` | POST | `UserID`, `CheckingOrSavings`, `AmountField` | Process deposit |
| `/WithdrawServlet` | POST | `UserID`, `CheckingOrSavings`, `AmountField` | Process withdrawal |
| `/CSCI6810/Transfer.jsp` | POST | `UserID`, `FromCheckingOrSavings`, `ToCheckingOrSavings`, `AmountField` | Process transfer |
| `/CSCI6810/OpenBankAccount.jsp` | POST | `UserID`, `CheckingOrSavings`, `UserNameField`, `CustomerNameField`, `AccountNumberField`, `OpeningDepositField` | Create new account |

## Original Assignment Requirements

Based on the use case, the following was implemented so that a customer can open a checking account and/or a savings account:

1. Create tables CheckingAccount, SavingsAccount, and Transactions with appropriate schema (varchar(50) for non-numerical values, float for numerical values).
2. Study entity class CheckingAccount.java, and then develop entity classes SavingsAccount.java and Transaction.java with a method for recording a transaction.
3. Add necessary statements to OpenBankAccountControl.java to open both Checking and Savings accounts, and record the transactions of opening deposits.

In continuation, the following use cases were developed:

1. Develop methods `deposit()`, `withdraw()` in CheckingAccount and SavingsAccount, `getBalance()` and `calculateInterests()` in SavingsAccount, `searchTransaction()` in Transaction. Implement Transfer, Deposit, and Withdraw functionalities shown after successful login.
2. Organize these functionalities as tabs in one window. The default tab is Account Overview. Tabs include: Account Overview, Open Account, Deposit, Withdraw, Transfer, and Inquire Transactions.
 

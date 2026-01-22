# Online Banking System - User Stories

## Document Information

| Item | Details |
|------|---------|
| Project Name | Online Banking System |
| Version | 2.0 |
| Date | January 2026 |
| Reference | FUNCTIONAL_SPECIFICATION.md |

---

## Epic 1: User Authentication

### US-001: User Registration

**As a** new customer,  
**I want to** create an account with my personal information,  
**So that** I can access the online banking system and manage my finances.

**Priority:** High  
**Story Points:** 5  
**Reference:** FR-AUTH-001

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-001.1 | I am on the signup page | I enter a valid name, unique username, and matching passwords (min 6 characters) and click "Sign Up" | My account is created, I receive a JWT token, and I am redirected to the dashboard |
| AC-001.2 | I am on the signup page | I enter a username that already exists in the system | I see an error message "Username already exists" and the form is not submitted |
| AC-001.3 | I am on the signup page | I enter passwords that do not match | I see an error message "Passwords do not match" and the form is not submitted |
| AC-001.4 | I am on the signup page | I leave any required field empty and click "Sign Up" | I see validation errors indicating which fields are required |
| AC-001.5 | I am on the signup page | I enter a password with fewer than 6 characters | I see an error message indicating the minimum password length requirement |

#### Technical Notes
- Password must be encrypted using BCrypt before storage
- JWT token should be stored in localStorage
- Username validation should be case-insensitive

---

### US-002: User Login

**As a** registered customer,  
**I want to** log in with my credentials,  
**So that** I can securely access my banking accounts.

**Priority:** High  
**Story Points:** 3  
**Reference:** FR-AUTH-002

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-002.1 | I am on the login page | I enter valid username and password and click "Login" | I am authenticated, receive a JWT token, and am redirected to the dashboard |
| AC-002.2 | I am on the login page | I enter an invalid username or password | I see an error message "Invalid username or password" |
| AC-002.3 | I am on the login page | I leave the username or password field empty | I see validation errors indicating the required fields |
| AC-002.4 | I have a valid JWT token | I navigate to a protected page | I can access the page without re-authenticating |
| AC-002.5 | My JWT token has expired (after 24 hours) | I try to access a protected page | I am redirected to the login page |

#### Technical Notes
- JWT token expires after 24 hours
- Failed login attempts should not reveal whether username or password was incorrect

---

### US-003: User Logout

**As an** authenticated customer,  
**I want to** log out of my session,  
**So that** my account remains secure when I'm done banking.

**Priority:** High  
**Story Points:** 2  
**Reference:** FR-AUTH-003

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-003.1 | I am logged in and on any page | I click the "Logout" button in the navigation bar | My JWT token is removed from localStorage and I am redirected to the home page |
| AC-003.2 | I have logged out | I try to access a protected page (e.g., /dashboard) | I am redirected to the login page |
| AC-003.3 | I have logged out | I use the browser back button to return to a protected page | I am redirected to the login page or see a message that I need to log in |

#### Technical Notes
- Clear all authentication data from localStorage on logout
- Invalidate any cached user data

---

## Epic 2: Account Management

### US-004: View Account Overview

**As an** authenticated customer,  
**I want to** view a summary of all my accounts,  
**So that** I can quickly see my current balances and account information.

**Priority:** High  
**Story Points:** 3  
**Reference:** FR-ACCT-001

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-004.1 | I am logged in and have both checking and savings accounts | I navigate to the Account Overview page | I see my name, checking account number (masked), checking balance, savings account number (masked), savings balance, and interest rate |
| AC-004.2 | I am logged in and have only a checking account | I navigate to the Account Overview page | I see my checking account details and a message "No account opened" for savings |
| AC-004.3 | I am logged in and have only a savings account | I navigate to the Account Overview page | I see my savings account details and a message "No account opened" for checking |
| AC-004.4 | I am logged in and have no accounts | I navigate to the Account Overview page | I see "No account opened" for both checking and savings |
| AC-004.5 | I am logged in and viewing account overview | I look at the account numbers | Only the last 4 digits are visible (e.g., ****1234) |
| AC-004.6 | I am logged in and viewing account overview | I look at the balances | Balances are displayed with 2 decimal places (e.g., $1,234.56) |

#### Technical Notes
- Account numbers should be masked for security (show only last 4 digits)
- Balances should be formatted as currency with 2 decimal places

---

### US-005: Open New Account

**As an** authenticated customer,  
**I want to** open a new checking and/or savings account,  
**So that** I can start managing my money through the bank.

**Priority:** High  
**Story Points:** 5  
**Reference:** FR-ACCT-002

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-005.1 | I am logged in and do not have a checking account | I select "Checking", enter an initial deposit > $0, and click "Open Account" | A new checking account is created with the initial deposit as the balance, and I see a success message |
| AC-005.2 | I am logged in and do not have a savings account | I select "Savings", enter an initial deposit > $0, and click "Open Account" | A new savings account is created with the initial deposit as the balance and a 2.5% interest rate, and I see a success message |
| AC-005.3 | I am logged in and do not have either account | I select both "Checking" and "Savings", enter an initial deposit > $0, and click "Open Account" | Both accounts are created with the initial deposit applied to each, and I see a success message |
| AC-005.4 | I am logged in and already have a checking account | I try to open another checking account | I see an error message "Checking account already exists" |
| AC-005.5 | I am logged in and already have a savings account | I try to open another savings account | I see an error message "Savings account already exists" |
| AC-005.6 | I am on the Open Account page | I enter an initial deposit of $0 or a negative amount | I see an error message indicating the deposit must be greater than $0 |
| AC-005.7 | I am on the Open Account page | I do not select any account type | I see an error message indicating at least one account type must be selected |
| AC-005.8 | I successfully open an account | I check my transaction history | I see the initial deposit recorded as a "DEPOSIT" transaction |

#### Technical Notes
- Account numbers should be generated in format: CHK-XXXXXXXX or SAV-XXXXXXXX
- Default interest rate for savings accounts is 2.5%
- Initial deposit should be recorded as a transaction

---

## Epic 3: Banking Transactions

### US-006: Deposit Funds

**As an** authenticated customer,  
**I want to** deposit funds into my checking or savings account,  
**So that** I can add money to my account balance.

**Priority:** High  
**Story Points:** 3  
**Reference:** FR-TXN-001

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-006.1 | I am logged in and have a checking account with balance $100 | I select "Checking", enter $50 as the deposit amount, and click "Deposit" | My checking account balance increases to $150, and I see a success message |
| AC-006.2 | I am logged in and have a savings account with balance $200 | I select "Savings", enter $75 as the deposit amount, and click "Deposit" | My savings account balance increases to $275, and I see a success message |
| AC-006.3 | I am logged in and do not have a checking account | I try to deposit to checking | I see an error message "Checking account not found" |
| AC-006.4 | I am logged in and do not have a savings account | I try to deposit to savings | I see an error message "Savings account not found" |
| AC-006.5 | I am on the Deposit page | I enter an amount of $0 or a negative amount | I see an error message indicating the amount must be greater than $0 |
| AC-006.6 | I successfully make a deposit | I check my transaction history | I see the deposit recorded with type "DEPOSIT", the amount, and the current date/time |

#### Technical Notes
- No maximum deposit limit
- Transaction should be recorded with timestamp

---

### US-007: Withdraw Funds

**As an** authenticated customer,  
**I want to** withdraw funds from my checking or savings account,  
**So that** I can access my money when needed.

**Priority:** High  
**Story Points:** 3  
**Reference:** FR-TXN-002

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-007.1 | I am logged in and have a checking account with balance $100 | I select "Checking", enter $50 as the withdrawal amount, and click "Withdraw" | My checking account balance decreases to $50, and I see a success message |
| AC-007.2 | I am logged in and have a savings account with balance $200 | I select "Savings", enter $75 as the withdrawal amount, and click "Withdraw" | My savings account balance decreases to $125, and I see a success message |
| AC-007.3 | I am logged in and have a checking account with balance $100 | I try to withdraw $150 | I see an error message "Insufficient funds in checking account" |
| AC-007.4 | I am logged in and have a savings account with balance $50 | I try to withdraw $100 | I see an error message "Insufficient funds in savings account" |
| AC-007.5 | I am logged in and do not have a checking account | I try to withdraw from checking | I see an error message "Checking account not found" |
| AC-007.6 | I am on the Withdraw page | I enter an amount of $0 or a negative amount | I see an error message indicating the amount must be greater than $0 |
| AC-007.7 | I successfully make a withdrawal | I check my transaction history | I see the withdrawal recorded with type "WITHDRAW", the amount, and the current date/time |

#### Technical Notes
- No overdraft protection - balance cannot go negative
- Transaction should be recorded with timestamp

---

### US-008: Transfer Funds Between Accounts

**As an** authenticated customer,  
**I want to** transfer funds between my checking and savings accounts,  
**So that** I can move money between my accounts as needed.

**Priority:** High  
**Story Points:** 5  
**Reference:** FR-TXN-003

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-008.1 | I have checking ($500) and savings ($200) accounts | I transfer $100 from checking to savings | Checking balance becomes $400, savings balance becomes $300, and I see a success message |
| AC-008.2 | I have checking ($200) and savings ($500) accounts | I transfer $150 from savings to checking | Savings balance becomes $350, checking balance becomes $350, and I see a success message |
| AC-008.3 | I have checking ($100) and savings ($200) accounts | I try to transfer $150 from checking to savings | I see an error message "Insufficient funds in checking account" |
| AC-008.4 | I am on the Transfer page | I select the same account for both "From" and "To" | I see an error message "Cannot transfer to the same account" |
| AC-008.5 | I have only a checking account | I try to transfer to savings | I see an error message "Savings account not found" |
| AC-008.6 | I have only a savings account | I try to transfer to checking | I see an error message "Checking account not found" |
| AC-008.7 | I am on the Transfer page | I enter an amount of $0 or a negative amount | I see an error message indicating the amount must be greater than $0 |
| AC-008.8 | I successfully make a transfer | I check my transaction history | I see the transfer recorded with type "TRANSFER", the amount, from/to accounts, and the current date/time |

#### Technical Notes
- Both accounts must exist for transfer to succeed
- Single transaction record should capture both source and destination

---

### US-009: View Transaction History

**As an** authenticated customer,  
**I want to** view my complete transaction history,  
**So that** I can track all my banking activities.

**Priority:** Medium  
**Story Points:** 3  
**Reference:** FR-TXN-004

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-009.1 | I am logged in and have made several transactions | I navigate to the Transactions page | I see a table with all my transactions showing: Transaction Number, Type, Amount, From Account, To Account, Date, and Time |
| AC-009.2 | I am logged in and have made transactions | I view the transaction list | Transactions are sorted by date and time with the newest first |
| AC-009.3 | I am logged in and have no transactions | I navigate to the Transactions page | I see a message indicating no transactions found |
| AC-009.4 | I am viewing my transaction history | I look at the account numbers in the table | Account numbers are partially masked (showing only last 4 digits) |
| AC-009.5 | I am viewing a deposit transaction | I look at the transaction details | The "To Account" shows my account, and "From Account" may be empty or show "External" |
| AC-009.6 | I am viewing a withdrawal transaction | I look at the transaction details | The "From Account" shows my account, and "To Account" may be empty or show "External" |
| AC-009.7 | I am viewing a transfer transaction | I look at the transaction details | Both "From Account" and "To Account" show my respective accounts |

#### Technical Notes
- Transaction types should be visually distinguished (e.g., color coding)
- Deposits: green, Withdrawals: red, Transfers: blue

---

### US-010: Search Transactions by Date Range

**As an** authenticated customer,  
**I want to** search my transactions within a specific date range,  
**So that** I can find transactions from a particular time period.

**Priority:** Medium  
**Story Points:** 3  
**Reference:** FR-TXN-005

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-010.1 | I am logged in and have transactions from various dates | I enter a start date and end date and click "Search" | I see only transactions that occurred within that date range (inclusive) |
| AC-010.2 | I am on the Transactions page | I enter a start date but no end date | I see an error message indicating both dates are required |
| AC-010.3 | I am on the Transactions page | I enter an end date but no start date | I see an error message indicating both dates are required |
| AC-010.4 | I search for a date range with no transactions | I click "Search" | I see a message indicating no transactions found for the selected date range |
| AC-010.5 | I search for transactions on a single day | I enter the same date for start and end | I see all transactions from that specific day |
| AC-010.6 | I have searched and want to see all transactions again | I clear the date filters or click "Show All" | I see all my transactions again |

#### Technical Notes
- Date range search should be inclusive of both boundary dates
- Consider adding a "Clear Filters" button

---

## Epic 4: User Interface & Navigation

### US-011: Navigate Dashboard with Tabs

**As an** authenticated customer,  
**I want to** navigate between banking functions using tabs,  
**So that** I can easily access different features without leaving the dashboard.

**Priority:** Medium  
**Story Points:** 2  
**Reference:** NFR-USE-004

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-011.1 | I am logged in and on the dashboard | I see the tab navigation | I see tabs for: Account Overview, Open Account, Deposit, Withdraw, Transfer, and Transactions |
| AC-011.2 | I am on the Account Overview tab | I click on the "Deposit" tab | I am taken to the Deposit page and the Deposit tab is highlighted as active |
| AC-011.3 | I am on any dashboard tab | I look at the navigation | The current tab is visually highlighted to indicate my location |
| AC-011.4 | I am on any dashboard page | I can see the navigation bar | The navigation bar shows my name and a logout button |

#### Technical Notes
- Active tab should be visually distinct from inactive tabs
- Tab navigation should not require full page reload

---

### US-012: Responsive Design

**As a** customer,  
**I want to** access the banking system from any device,  
**So that** I can manage my accounts on desktop, tablet, or mobile.

**Priority:** Medium  
**Story Points:** 3  
**Reference:** NFR-USE-001

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-012.1 | I am using a desktop browser (width > 1024px) | I view any page | The layout is optimized for desktop with full navigation visible |
| AC-012.2 | I am using a tablet (width 768px - 1024px) | I view any page | The layout adjusts appropriately with readable content and accessible navigation |
| AC-012.3 | I am using a mobile device (width < 768px) | I view any page | The layout is mobile-friendly with stacked content and touch-friendly buttons |
| AC-012.4 | I am on any device | I interact with forms | Form fields and buttons are appropriately sized for the device |

#### Technical Notes
- Use Tailwind CSS responsive utilities
- Test on common breakpoints: mobile (375px), tablet (768px), desktop (1024px+)

---

### US-013: Loading States and Feedback

**As a** customer,  
**I want to** see loading indicators during operations,  
**So that** I know the system is processing my request.

**Priority:** Low  
**Story Points:** 2  
**Reference:** NFR-USE-003

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-013.1 | I submit a form (login, signup, deposit, etc.) | The system is processing my request | I see a loading indicator (spinner or progress bar) |
| AC-013.2 | I am waiting for data to load (account overview, transactions) | The data is being fetched | I see a loading indicator |
| AC-013.3 | An operation completes successfully | The system finishes processing | I see a success message confirming the action |
| AC-013.4 | An operation fails | The system encounters an error | I see a clear error message explaining what went wrong |
| AC-013.5 | I see a loading indicator | I try to submit the form again | The submit button is disabled to prevent duplicate submissions |

#### Technical Notes
- Use consistent loading indicator design throughout the app
- Error messages should be user-friendly, not technical

---

## Epic 5: Security

### US-014: Secure Password Storage

**As a** system administrator,  
**I want** user passwords to be securely encrypted,  
**So that** user credentials are protected even if the database is compromised.

**Priority:** High  
**Story Points:** 2  
**Reference:** NFR-SEC-001

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-014.1 | A user registers with a password | The password is stored in the database | The password is encrypted using BCrypt and not stored in plaintext |
| AC-014.2 | A user logs in | The system verifies the password | The system compares the entered password against the BCrypt hash |
| AC-014.3 | An attacker gains access to the database | They view the password column | They see only BCrypt hashes, not actual passwords |

#### Technical Notes
- Use BCrypt with appropriate cost factor (default: 10)
- Never log or expose passwords in any form

---

### US-015: JWT Token Authentication

**As a** system administrator,  
**I want** API requests to be authenticated using JWT tokens,  
**So that** only authorized users can access protected resources.

**Priority:** High  
**Story Points:** 3  
**Reference:** NFR-SEC-002, NFR-SEC-003

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-015.1 | A user successfully logs in | The system generates a response | A JWT token is included in the response |
| AC-015.2 | A user makes a request to a protected endpoint | The request includes a valid JWT token in the Authorization header | The request is processed successfully |
| AC-015.3 | A user makes a request to a protected endpoint | The request does not include a JWT token | The request is rejected with a 401 Unauthorized error |
| AC-015.4 | A user makes a request to a protected endpoint | The JWT token is invalid or tampered with | The request is rejected with a 401 Unauthorized error |
| AC-015.5 | A user's JWT token is 24 hours old | They make a request to a protected endpoint | The request is rejected and the user must log in again |

#### Technical Notes
- JWT tokens should expire after 24 hours
- Include user ID in token payload for identification

---

### US-016: Account Number Masking

**As a** customer,  
**I want** my account numbers to be partially masked in the UI,  
**So that** my full account numbers are not exposed on screen.

**Priority:** Medium  
**Story Points:** 1  
**Reference:** NFR-SEC-005

#### Acceptance Criteria

| # | Given | When | Then |
|---|-------|------|------|
| AC-016.1 | I view my account overview | I look at my account numbers | I see masked numbers like "****1234" (only last 4 digits visible) |
| AC-016.2 | I view my transaction history | I look at the From/To account columns | Account numbers are masked showing only last 4 digits |
| AC-016.3 | I receive an API response with account data | I inspect the response | Account numbers in the response are masked |

#### Technical Notes
- Masking should be applied on the backend before sending to frontend
- Format: ****XXXX where XXXX is the last 4 characters

---

## Summary

| Epic | User Stories | Total Story Points |
|------|--------------|-------------------|
| User Authentication | US-001, US-002, US-003 | 10 |
| Account Management | US-004, US-005 | 8 |
| Banking Transactions | US-006, US-007, US-008, US-009, US-010 | 17 |
| User Interface & Navigation | US-011, US-012, US-013 | 7 |
| Security | US-014, US-015, US-016 | 6 |
| **Total** | **16 User Stories** | **48 Story Points** |

---

## Revision History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | January 2026 | Devin AI | Initial user stories based on functional specification |

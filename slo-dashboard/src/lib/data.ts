// SLO Dashboard Data - Based on analysis of Online Banking System Java services

export interface ServiceSLO {
  id: string;
  name: string;
  description: string;
  category: string;
  sourceFiles: string[];
  methods: string[];
  slo: {
    availability: { target: number; current: number; trend: number[] };
    latency: { targetP50Ms: number; targetP99Ms: number; currentP50Ms: number; currentP99Ms: number; trend: number[] };
    errorRate: { target: number; current: number; trend: number[] };
    throughput: { baseline: number; current: number; trend: number[] };
  };
  status: "healthy" | "degraded" | "critical";
  errorBudget: { total: number; remaining: number; burnRate: number };
  incidents: { date: string; description: string; severity: "low" | "medium" | "high" | "critical"; resolved: boolean }[];
}

export interface Anomaly {
  id: string;
  serviceId: string;
  serviceName: string;
  type: "security" | "reliability" | "performance" | "code-quality";
  severity: "low" | "medium" | "high" | "critical";
  title: string;
  description: string;
  affectedFiles: string[];
  affectedMethods: string[];
  recommendation: string;
  cweId?: string;
}

export interface LintIssue {
  id: string;
  file: string;
  line: number;
  rule: string;
  severity: "error" | "warning";
  message: string;
  category: string;
  occurrences: number;
}

// Generate 30-day trend data with realistic patterns
function generateTrend(base: number, variance: number, dip?: { day: number; amount: number }): number[] {
  const trend: number[] = [];
  for (let i = 0; i < 30; i++) {
    let value = base + (Math.sin(i * 0.3) * variance * 0.5) + ((Math.random() - 0.5) * variance);
    if (dip && Math.abs(i - dip.day) <= 1) {
      value -= dip.amount;
    }
    trend.push(Math.max(0, Math.round(value * 100) / 100));
  }
  return trend;
}

function generateLatencyTrend(base: number, variance: number, spike?: { day: number; amount: number }): number[] {
  const trend: number[] = [];
  for (let i = 0; i < 30; i++) {
    let value = base + (Math.sin(i * 0.2) * variance * 0.3) + ((Math.random() - 0.3) * variance);
    if (spike && Math.abs(i - spike.day) <= 1) {
      value += spike.amount;
    }
    trend.push(Math.max(1, Math.round(value * 10) / 10));
  }
  return trend;
}

export const services: ServiceSLO[] = [
  {
    id: "auth-service",
    name: "Authentication Service",
    description: "Handles user login, sign-up, and password management. Includes LoginServlet, SignUpServlet, and Account entity.",
    category: "Security",
    sourceFiles: ["LoginServlet.java", "SignUpServlet.java", "Account.java"],
    methods: ["signIn()", "signUp()", "changePassword()", "doPost()", "doGet()"],
    slo: {
      availability: { target: 99.95, current: 99.12, trend: generateTrend(99.5, 0.8, { day: 22, amount: 2.5 }) },
      latency: { targetP50Ms: 100, targetP99Ms: 500, currentP50Ms: 145, currentP99Ms: 780, trend: generateLatencyTrend(140, 50, { day: 22, amount: 300 }) },
      errorRate: { target: 0.1, current: 0.88, trend: generateTrend(0.5, 0.4, { day: 22, amount: -1.5 }) },
      throughput: { baseline: 1200, current: 1150, trend: generateTrend(1200, 100) },
    },
    status: "degraded",
    errorBudget: { total: 0.05, remaining: 0.012, burnRate: 2.8 },
    incidents: [
      { date: "2026-02-23", description: "SQL injection attempt caused auth service degradation", severity: "critical", resolved: true },
      { date: "2026-02-20", description: "Connection pool exhaustion during peak login hours", severity: "high", resolved: true },
      { date: "2026-02-15", description: "Slow query on Account table causing elevated p99 latency", severity: "medium", resolved: false },
    ],
  },
  {
    id: "checking-account",
    name: "Checking Account Service",
    description: "Manages checking account operations including account creation, balance inquiries, deposits, and withdrawals.",
    category: "Core Banking",
    sourceFiles: ["CheckingAccount.java"],
    methods: ["openAcct()", "getAccno()", "getBalance()", "deposit()", "Withdraw()"],
    slo: {
      availability: { target: 99.99, current: 99.87, trend: generateTrend(99.9, 0.15, { day: 18, amount: 0.5 }) },
      latency: { targetP50Ms: 50, targetP99Ms: 200, currentP50Ms: 62, currentP99Ms: 245, trend: generateLatencyTrend(60, 20, { day: 18, amount: 100 }) },
      errorRate: { target: 0.05, current: 0.13, trend: generateTrend(0.08, 0.06) },
      throughput: { baseline: 3500, current: 3420, trend: generateTrend(3500, 200) },
    },
    status: "degraded",
    errorBudget: { total: 0.01, remaining: 0.002, burnRate: 3.2 },
    incidents: [
      { date: "2026-02-18", description: "Race condition in deposit() caused double-credit for 3 accounts", severity: "critical", resolved: true },
      { date: "2026-02-12", description: "Balance read returning stale data under concurrent withdrawals", severity: "high", resolved: false },
    ],
  },
  {
    id: "savings-account",
    name: "Savings Account Service",
    description: "Manages savings account operations including account creation, balance management, deposits, and withdrawals.",
    category: "Core Banking",
    sourceFiles: ["SavingAccount.java"],
    methods: ["openAcct()", "getAccno()", "getBalance()", "deposit()", "Withdraw()"],
    slo: {
      availability: { target: 99.99, current: 99.91, trend: generateTrend(99.93, 0.1) },
      latency: { targetP50Ms: 50, targetP99Ms: 200, currentP50Ms: 58, currentP99Ms: 210, trend: generateLatencyTrend(55, 15) },
      errorRate: { target: 0.05, current: 0.09, trend: generateTrend(0.07, 0.04) },
      throughput: { baseline: 2800, current: 2760, trend: generateTrend(2800, 180) },
    },
    status: "degraded",
    errorBudget: { total: 0.01, remaining: 0.004, burnRate: 1.8 },
    incidents: [
      { date: "2026-02-19", description: "Withdraw() not properly validating balance before deduction", severity: "high", resolved: true },
    ],
  },
  {
    id: "transaction-service",
    name: "Transaction Service",
    description: "Records and manages all banking transactions including deposits, withdrawals, and transfers.",
    category: "Core Banking",
    sourceFiles: ["Transaction.java"],
    methods: ["recordTransaction()", "searchTransaction()"],
    slo: {
      availability: { target: 99.99, current: 99.95, trend: generateTrend(99.96, 0.05) },
      latency: { targetP50Ms: 75, targetP99Ms: 300, currentP50Ms: 82, currentP99Ms: 290, trend: generateLatencyTrend(80, 25) },
      errorRate: { target: 0.05, current: 0.05, trend: generateTrend(0.04, 0.02) },
      throughput: { baseline: 5000, current: 4980, trend: generateTrend(5000, 250) },
    },
    status: "healthy",
    errorBudget: { total: 0.01, remaining: 0.006, burnRate: 0.9 },
    incidents: [
      { date: "2026-02-10", description: "Transaction number collision due to weak random generation", severity: "medium", resolved: true },
    ],
  },
  {
    id: "transaction-inquiry",
    name: "Transaction Inquiry Service",
    description: "Enables customers to search and inquire about past transactions by date range.",
    category: "Reporting",
    sourceFiles: ["EnquireTransaction.java"],
    methods: ["FetchTransaction()"],
    slo: {
      availability: { target: 99.9, current: 99.85, trend: generateTrend(99.87, 0.1) },
      latency: { targetP50Ms: 200, targetP99Ms: 1000, currentP50Ms: 320, currentP99Ms: 1450, trend: generateLatencyTrend(300, 100, { day: 25, amount: 500 }) },
      errorRate: { target: 0.5, current: 0.15, trend: generateTrend(0.12, 0.08) },
      throughput: { baseline: 800, current: 780, trend: generateTrend(800, 60) },
    },
    status: "healthy",
    errorBudget: { total: 0.1, remaining: 0.075, burnRate: 0.5 },
    incidents: [
      { date: "2026-02-25", description: "Slow full-table scans on Transactions table for wide date ranges", severity: "medium", resolved: false },
    ],
  },
  {
    id: "db-connection",
    name: "Database Connection Service",
    description: "Manages JDBC connections to SQL Server, handles connection lifecycle and result set processing.",
    category: "Infrastructure",
    sourceFiles: ["DBConnection.java"],
    methods: ["openConn()", "closeConn()", "getNextRow()"],
    slo: {
      availability: { target: 99.99, current: 99.72, trend: generateTrend(99.8, 0.3, { day: 20, amount: 1.2 }) },
      latency: { targetP50Ms: 10, targetP99Ms: 50, currentP50Ms: 18, currentP99Ms: 85, trend: generateLatencyTrend(15, 10, { day: 20, amount: 40 }) },
      errorRate: { target: 0.01, current: 0.28, trend: generateTrend(0.15, 0.15, { day: 20, amount: -0.8 }) },
      throughput: { baseline: 15000, current: 14200, trend: generateTrend(15000, 800) },
    },
    status: "critical",
    errorBudget: { total: 0.01, remaining: -0.003, burnRate: 5.6 },
    incidents: [
      { date: "2026-02-20", description: "Connection leak causing pool exhaustion - connections not closed in error paths", severity: "critical", resolved: false },
      { date: "2026-02-16", description: "JDBC driver timeout under high concurrent load", severity: "high", resolved: true },
      { date: "2026-02-08", description: "Hardcoded connection string exposed in stack traces", severity: "high", resolved: false },
    ],
  },
];

export const anomalies: Anomaly[] = [
  // Security Anomalies
  {
    id: "SEC-001",
    serviceId: "auth-service",
    serviceName: "Authentication Service",
    type: "security",
    severity: "critical",
    title: "SQL Injection in Login Authentication",
    description: "LoginServlet.java and Account.java use string concatenation to build SQL queries with user-supplied input (Username, Password). An attacker can inject malicious SQL to bypass authentication or extract data.",
    affectedFiles: ["LoginServlet.java", "Account.java"],
    affectedMethods: ["signIn()", "doPost()"],
    recommendation: "Use PreparedStatement with parameterized queries instead of string concatenation. Example: 'SELECT Name FROM Account WHERE Username=? AND Password=?'",
    cweId: "CWE-89",
  },
  {
    id: "SEC-002",
    serviceId: "auth-service",
    serviceName: "Authentication Service",
    type: "security",
    severity: "critical",
    title: "SQL Injection in Sign-Up Flow",
    description: "SignUpServlet.java passes user input directly to Account.signUp() which builds SQL INSERT statements via concatenation. Attackers can inject SQL to create admin accounts or corrupt data.",
    affectedFiles: ["SignUpServlet.java", "Account.java"],
    affectedMethods: ["signUp()", "doPost()"],
    recommendation: "Replace all SQL string concatenation with PreparedStatement parameterized queries throughout the signUp() method.",
    cweId: "CWE-89",
  },
  {
    id: "SEC-003",
    serviceId: "auth-service",
    serviceName: "Authentication Service",
    type: "security",
    severity: "critical",
    title: "Plaintext Password Storage",
    description: "Account.java stores passwords in plaintext in the database (INSERT INTO Account ... VALUES ... Password). No hashing or salting is applied.",
    affectedFiles: ["Account.java"],
    affectedMethods: ["signUp()", "changePassword()"],
    recommendation: "Implement bcrypt or PBKDF2 password hashing before storage. Use a salt per user. Never store or compare plaintext passwords.",
    cweId: "CWE-256",
  },
  {
    id: "SEC-004",
    serviceId: "checking-account",
    serviceName: "Checking Account Service",
    type: "security",
    severity: "critical",
    title: "SQL Injection in Checking Account Operations",
    description: "CheckingAccount.java uses string concatenation for all SQL queries in openAcct(), getBalance(), deposit(), and Withdraw() methods.",
    affectedFiles: ["CheckingAccount.java"],
    affectedMethods: ["openAcct()", "getBalance()", "deposit()", "Withdraw()"],
    recommendation: "Refactor all database operations to use PreparedStatement with parameterized queries.",
    cweId: "CWE-89",
  },
  {
    id: "SEC-005",
    serviceId: "savings-account",
    serviceName: "Savings Account Service",
    type: "security",
    severity: "critical",
    title: "SQL Injection in Savings Account Operations",
    description: "SavingAccount.java mirrors the same SQL injection pattern as CheckingAccount. All database queries use unsafe string concatenation.",
    affectedFiles: ["SavingAccount.java"],
    affectedMethods: ["openAcct()", "getBalance()", "deposit()", "Withdraw()"],
    recommendation: "Refactor all database operations to use PreparedStatement with parameterized queries.",
    cweId: "CWE-89",
  },
  {
    id: "SEC-006",
    serviceId: "transaction-service",
    serviceName: "Transaction Service",
    type: "security",
    severity: "critical",
    title: "SQL Injection in Transaction Recording and Search",
    description: "Transaction.java uses string concatenation in both recordTransaction() and searchTransaction(), making the entire transaction subsystem vulnerable.",
    affectedFiles: ["Transaction.java"],
    affectedMethods: ["recordTransaction()", "searchTransaction()"],
    recommendation: "Use PreparedStatement for all SQL operations. This is especially critical for financial transaction records.",
    cweId: "CWE-89",
  },
  {
    id: "SEC-007",
    serviceId: "db-connection",
    serviceName: "Database Connection Service",
    type: "security",
    severity: "high",
    title: "Hardcoded Database Connection String",
    description: "DBConnection.java contains a hardcoded JDBC URL with server address and database name. This exposes infrastructure details if code is leaked.",
    affectedFiles: ["DBConnection.java"],
    affectedMethods: ["DBConnection()"],
    recommendation: "Move connection strings to environment variables or a secure configuration service. Use JNDI for connection management in production.",
    cweId: "CWE-798",
  },
  // Reliability Anomalies
  {
    id: "REL-001",
    serviceId: "db-connection",
    serviceName: "Database Connection Service",
    type: "reliability",
    severity: "critical",
    title: "Database Connection Resource Leak",
    description: "Connections opened via DBConnection.openConn() are frequently not closed in error/exception paths across all services. This leads to connection pool exhaustion under load.",
    affectedFiles: ["DBConnection.java", "Account.java", "CheckingAccount.java", "SavingAccount.java", "Transaction.java"],
    affectedMethods: ["openConn()", "closeConn()", "signIn()", "deposit()", "Withdraw()"],
    recommendation: "Implement try-with-resources pattern for all database connections. Add connection pooling (e.g., HikariCP). Ensure closeConn() is called in finally blocks.",
  },
  {
    id: "REL-002",
    serviceId: "checking-account",
    serviceName: "Checking Account Service",
    type: "reliability",
    severity: "critical",
    title: "Race Condition in Balance Operations",
    description: "deposit() and Withdraw() in CheckingAccount.java perform a read-then-write pattern without database-level locking or transactions. Concurrent operations can cause incorrect balances.",
    affectedFiles: ["CheckingAccount.java"],
    affectedMethods: ["deposit()", "Withdraw()"],
    recommendation: "Use database transactions with SELECT ... FOR UPDATE or use atomic UPDATE statements (SET Balance = Balance + amount). Implement optimistic locking.",
  },
  {
    id: "REL-003",
    serviceId: "savings-account",
    serviceName: "Savings Account Service",
    type: "reliability",
    severity: "critical",
    title: "Race Condition in Savings Balance Operations",
    description: "SavingAccount.java has the same read-then-write race condition as CheckingAccount for deposit() and Withdraw() operations.",
    affectedFiles: ["SavingAccount.java"],
    affectedMethods: ["deposit()", "Withdraw()"],
    recommendation: "Implement the same atomic update pattern as recommended for CheckingAccount. Use database-level locking.",
  },
  {
    id: "REL-004",
    serviceId: "transaction-service",
    serviceName: "Transaction Service",
    type: "reliability",
    severity: "high",
    title: "Weak Transaction Number Generation",
    description: "Transaction.java generates transaction numbers using Random.nextInt(9999) + 1000, which has a very small range (1000-10998). High collision probability under load, and the retry loop is unbounded.",
    affectedFiles: ["Transaction.java"],
    affectedMethods: ["recordTransaction()"],
    recommendation: "Use UUID.randomUUID() or a database sequence for transaction number generation. The current approach has ~1% collision rate at 100 transactions.",
  },
  {
    id: "REL-005",
    serviceId: "transaction-inquiry",
    serviceName: "Transaction Inquiry Service",
    type: "reliability",
    severity: "medium",
    title: "Missing CustomerID Filter in Transaction Search",
    description: "Transaction.searchTransaction() queries transactions by date range but doesn't filter by CustomerID, potentially returning other customers' transactions.",
    affectedFiles: ["Transaction.java"],
    affectedMethods: ["searchTransaction()"],
    recommendation: "Add CustomerID to the WHERE clause to ensure data isolation between customers.",
  },
  // Performance Anomalies
  {
    id: "PERF-001",
    serviceId: "db-connection",
    serviceName: "Database Connection Service",
    type: "performance",
    severity: "high",
    title: "No Connection Pooling",
    description: "Every database operation creates a new JDBC connection via DriverManager.getConnection(). Connection creation is expensive (50-200ms) and doesn't scale.",
    affectedFiles: ["DBConnection.java"],
    affectedMethods: ["openConn()"],
    recommendation: "Implement a connection pool using HikariCP, Apache DBCP, or the application server's built-in pool. This alone could reduce p99 latency by 60%.",
  },
  {
    id: "PERF-002",
    serviceId: "transaction-inquiry",
    serviceName: "Transaction Inquiry Service",
    type: "performance",
    severity: "medium",
    title: "Unbounded Query Results in Transaction Inquiry",
    description: "EnquireTransaction.FetchTransaction() has no LIMIT clause or pagination. A wide date range could return millions of rows, causing OOM errors.",
    affectedFiles: ["EnquireTransaction.java"],
    affectedMethods: ["FetchTransaction()"],
    recommendation: "Add pagination with LIMIT/OFFSET. Implement a maximum date range restriction. Add database indexes on TransactionDate.",
  },
  {
    id: "PERF-003",
    serviceId: "auth-service",
    serviceName: "Authentication Service",
    type: "performance",
    severity: "medium",
    title: "No Caching for Repeated Authentication Checks",
    description: "Every login request triggers a full database query. Repeated authentication checks (e.g., for session validation) create unnecessary DB load.",
    affectedFiles: ["Account.java", "LoginServlet.java"],
    affectedMethods: ["signIn()"],
    recommendation: "Implement session-based authentication with server-side session storage. Consider adding a Redis cache for session tokens.",
  },
  // Code Quality Anomalies
  {
    id: "CQ-001",
    serviceId: "auth-service",
    serviceName: "Authentication Service",
    type: "code-quality",
    severity: "medium",
    title: "No Input Validation or Sanitization",
    description: "None of the servlets validate input length, format, or content. Username and Password fields accept any string without bounds checking.",
    affectedFiles: ["LoginServlet.java", "SignUpServlet.java"],
    affectedMethods: ["doPost()"],
    recommendation: "Add input validation: max length checks, character whitelisting, and format validation for all user inputs.",
  },
  {
    id: "CQ-002",
    serviceId: "checking-account",
    serviceName: "Checking Account Service",
    type: "code-quality",
    severity: "low",
    title: "Inconsistent Method Naming Convention",
    description: "CheckingAccount.java mixes naming conventions: 'deposit()' (lowercase) vs 'Withdraw()' (uppercase). This violates Java naming conventions.",
    affectedFiles: ["CheckingAccount.java", "SavingAccount.java"],
    affectedMethods: ["deposit()", "Withdraw()"],
    recommendation: "Rename Withdraw() to withdraw() to follow Java method naming conventions (camelCase).",
  },
  {
    id: "CQ-003",
    serviceId: "db-connection",
    serviceName: "Database Connection Service",
    type: "code-quality",
    severity: "medium",
    title: "Raw JDBC Without Error Recovery",
    description: "All services use raw JDBC without any retry logic, circuit breaker pattern, or graceful degradation. A single DB hiccup cascades to all services.",
    affectedFiles: ["DBConnection.java", "Account.java", "CheckingAccount.java", "SavingAccount.java", "Transaction.java"],
    affectedMethods: ["openConn()"],
    recommendation: "Implement retry logic with exponential backoff for transient failures. Consider using a connection pool with built-in health checks.",
  },
  {
    id: "CQ-004",
    serviceId: "auth-service",
    serviceName: "Authentication Service",
    type: "code-quality",
    severity: "medium",
    title: "No Structured Logging",
    description: "All services use System.out.println() and System.err.println() for logging. No log levels, no structured format, no correlation IDs.",
    affectedFiles: ["Account.java", "LoginServlet.java", "SignUpServlet.java", "CheckingAccount.java", "SavingAccount.java", "Transaction.java"],
    affectedMethods: ["All methods with catch blocks"],
    recommendation: "Replace System.out/err with SLF4J + Logback. Add structured logging with request IDs for traceability.",
  },
];

export const lintIssues: LintIssue[] = [
  { id: "L001", file: "Account.java", line: 35, rule: "security/sql-injection", severity: "error", message: "SQL query built with string concatenation using user input", category: "Security", occurrences: 8 },
  { id: "L002", file: "Account.java", line: 39, rule: "security/plaintext-password", severity: "error", message: "Password stored in plaintext without hashing", category: "Security", occurrences: 2 },
  { id: "L003", file: "DBConnection.java", line: 18, rule: "security/hardcoded-credentials", severity: "error", message: "Database connection URL hardcoded in source code", category: "Security", occurrences: 1 },
  { id: "L004", file: "CheckingAccount.java", line: 181, rule: "reliability/resource-leak", severity: "error", message: "Database connection not closed in all code paths", category: "Reliability", occurrences: 12 },
  { id: "L005", file: "CheckingAccount.java", line: 164, rule: "concurrency/race-condition", severity: "error", message: "Read-then-write on balance without synchronization", category: "Reliability", occurrences: 4 },
  { id: "L006", file: "Transaction.java", line: 56, rule: "reliability/weak-random", severity: "warning", message: "Using Random for security-sensitive ID generation instead of SecureRandom", category: "Reliability", occurrences: 1 },
  { id: "L007", file: "SavingAccount.java", line: 176, rule: "reliability/resource-leak", severity: "error", message: "Connection not closed in exception handler", category: "Reliability", occurrences: 10 },
  { id: "L008", file: "EnquireTransaction.java", line: 28, rule: "performance/unbounded-query", severity: "warning", message: "SQL query without LIMIT clause may return unbounded results", category: "Performance", occurrences: 2 },
  { id: "L009", file: "LoginServlet.java", line: 45, rule: "security/input-validation", severity: "warning", message: "User input used without validation or sanitization", category: "Security", occurrences: 6 },
  { id: "L010", file: "CheckingAccount.java", line: 207, rule: "naming/method-convention", severity: "warning", message: "Method name 'Withdraw' should be lowercase 'withdraw' per Java conventions", category: "Code Style", occurrences: 2 },
  { id: "L011", file: "Account.java", line: 48, rule: "error-handling/generic-catch", severity: "warning", message: "Catching generic Exception instead of specific exception types", category: "Code Quality", occurrences: 14 },
  { id: "L012", file: "DBConnection.java", line: 30, rule: "error-handling/swallowed-exception", severity: "warning", message: "Exception caught but only printed to stdout, not properly handled", category: "Code Quality", occurrences: 18 },
  { id: "L013", file: "Transaction.java", line: 104, rule: "security/sql-injection", severity: "error", message: "Date parameters concatenated directly into SQL WHERE clause", category: "Security", occurrences: 3 },
  { id: "L014", file: "SignUpServlet.java", line: 55, rule: "security/csrf", severity: "warning", message: "Form submission without CSRF token validation", category: "Security", occurrences: 2 },
  { id: "L015", file: "afterlogin.jsp", line: 29, rule: "security/xss", severity: "error", message: "User input directly embedded in JSP output without encoding", category: "Security", occurrences: 6 },
];

export const commonMistakesHistory = [
  { pattern: "SQL Injection via String Concatenation", occurrences: 23, trend: "stable", firstSeen: "2018-09-01", services: ["All Services"], severity: "critical" as const },
  { pattern: "Database Connection Resource Leak", occurrences: 12, trend: "increasing", firstSeen: "2018-09-01", services: ["All Services"], severity: "critical" as const },
  { pattern: "Missing Input Validation", occurrences: 8, trend: "stable", firstSeen: "2018-09-01", services: ["Authentication", "Servlets"], severity: "high" as const },
  { pattern: "Generic Exception Handling", occurrences: 14, trend: "stable", firstSeen: "2018-09-01", services: ["All Services"], severity: "medium" as const },
  { pattern: "Swallowed Exceptions (println only)", occurrences: 18, trend: "stable", firstSeen: "2018-09-01", services: ["All Services"], severity: "medium" as const },
  { pattern: "Race Conditions in Financial Operations", occurrences: 4, trend: "stable", firstSeen: "2018-10-01", services: ["Checking Account", "Savings Account"], severity: "critical" as const },
  { pattern: "Hardcoded Configuration Values", occurrences: 3, trend: "stable", firstSeen: "2018-09-01", services: ["Database Connection"], severity: "high" as const },
  { pattern: "Inconsistent Naming Conventions", occurrences: 2, trend: "decreasing", firstSeen: "2018-10-01", services: ["Checking Account", "Savings Account"], severity: "low" as const },
];

export function getOverallHealth(): { healthy: number; degraded: number; critical: number } {
  const counts = { healthy: 0, degraded: 0, critical: 0 };
  services.forEach((s) => counts[s.status]++);
  return counts;
}

export function getAnomalyStats() {
  const bySeverity = { critical: 0, high: 0, medium: 0, low: 0 };
  const byType = { security: 0, reliability: 0, performance: 0, "code-quality": 0 };
  anomalies.forEach((a) => {
    bySeverity[a.severity]++;
    byType[a.type]++;
  });
  return { bySeverity, byType, total: anomalies.length };
}

export function getLintStats() {
  const errors = lintIssues.filter((l) => l.severity === "error");
  const warnings = lintIssues.filter((l) => l.severity === "warning");
  const totalOccurrences = lintIssues.reduce((sum, l) => sum + l.occurrences, 0);
  return { errors: errors.length, warnings: warnings.length, totalOccurrences, total: lintIssues.length };
}

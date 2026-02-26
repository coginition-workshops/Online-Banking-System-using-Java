// Mock data generator for the Online Banking System golden signals dashboard
// Simulates realistic monitoring data for the Java servlet-based banking application

export interface TimeSeriesPoint {
  timestamp: string;
  value: number;
}

export interface EndpointLatency {
  endpoint: string;
  p50: number;
  p95: number;
  p99: number;
  avg: number;
}

export interface TrafficData {
  timestamp: string;
  requests: number;
  logins: number;
  transactions: number;
  deposits: number;
  withdrawals: number;
  transfers: number;
}

export interface ErrorData {
  timestamp: string;
  total: number;
  sqlErrors: number;
  authErrors: number;
  validationErrors: number;
  serverErrors: number;
}

export interface SaturationData {
  timestamp: string;
  cpuUsage: number;
  memoryUsage: number;
  dbConnectionPool: number;
  threadPool: number;
  diskIO: number;
}

export interface EndpointErrorRate {
  endpoint: string;
  totalRequests: number;
  errorCount: number;
  errorRate: number;
  lastError: string;
}

function generateTimestamps(hours: number): string[] {
  const timestamps: string[] = [];
  const now = new Date();
  for (let i = hours; i >= 0; i--) {
    const t = new Date(now.getTime() - i * 60 * 60 * 1000);
    timestamps.push(
      t.toLocaleTimeString("en-US", { hour: "2-digit", minute: "2-digit" })
    );
  }
  return timestamps;
}

function jitter(base: number, variance: number): number {
  return Math.max(0, base + (Math.random() - 0.5) * 2 * variance);
}

export function generateLatencyTimeSeries(): TimeSeriesPoint[] {
  const timestamps = generateTimestamps(24);
  return timestamps.map((ts) => ({
    timestamp: ts,
    value: Math.round(jitter(120, 40)),
  }));
}

export function generateEndpointLatencies(): EndpointLatency[] {
  return [
    {
      endpoint: "POST /LoginServlet",
      p50: 85,
      p95: 210,
      p99: 450,
      avg: 112,
    },
    {
      endpoint: "POST /SignUpServlet",
      p50: 150,
      p95: 380,
      p99: 720,
      avg: 195,
    },
    {
      endpoint: "POST /Deposit",
      p50: 95,
      p95: 240,
      p99: 510,
      avg: 128,
    },
    {
      endpoint: "POST /Withdraw",
      p50: 92,
      p95: 230,
      p99: 490,
      avg: 124,
    },
    {
      endpoint: "POST /Transfer",
      p50: 140,
      p95: 350,
      p99: 680,
      avg: 182,
    },
    {
      endpoint: "GET /AccountOverview",
      p50: 65,
      p95: 160,
      p99: 340,
      avg: 88,
    },
    {
      endpoint: "POST /EnquireTransaction",
      p50: 180,
      p95: 450,
      p99: 890,
      avg: 235,
    },
    {
      endpoint: "POST /OpenBankAccount",
      p50: 160,
      p95: 400,
      p99: 750,
      avg: 210,
    },
  ];
}

export function generateTrafficData(): TrafficData[] {
  const timestamps = generateTimestamps(24);
  return timestamps.map((ts) => ({
    timestamp: ts,
    requests: Math.round(jitter(350, 150)),
    logins: Math.round(jitter(80, 30)),
    transactions: Math.round(jitter(120, 50)),
    deposits: Math.round(jitter(45, 20)),
    withdrawals: Math.round(jitter(35, 15)),
    transfers: Math.round(jitter(40, 18)),
  }));
}

export function generateErrorData(): ErrorData[] {
  const timestamps = generateTimestamps(24);
  return timestamps.map((ts) => {
    const sqlErrors = Math.round(jitter(3, 2));
    const authErrors = Math.round(jitter(8, 5));
    const validationErrors = Math.round(jitter(5, 3));
    const serverErrors = Math.round(jitter(1, 1));
    return {
      timestamp: ts,
      total: sqlErrors + authErrors + validationErrors + serverErrors,
      sqlErrors,
      authErrors,
      validationErrors,
      serverErrors,
    };
  });
}

export function generateSaturationData(): SaturationData[] {
  const timestamps = generateTimestamps(24);
  return timestamps.map((ts) => ({
    timestamp: ts,
    cpuUsage: Math.round(jitter(45, 20)),
    memoryUsage: Math.round(jitter(62, 15)),
    dbConnectionPool: Math.round(jitter(55, 25)),
    threadPool: Math.round(jitter(40, 20)),
    diskIO: Math.round(jitter(30, 15)),
  }));
}

export function generateEndpointErrorRates(): EndpointErrorRate[] {
  return [
    {
      endpoint: "POST /LoginServlet",
      totalRequests: 12450,
      errorCount: 342,
      errorRate: 2.75,
      lastError: "Authentication failed - invalid credentials",
    },
    {
      endpoint: "POST /SignUpServlet",
      totalRequests: 3210,
      errorCount: 89,
      errorRate: 2.77,
      lastError: "Duplicate username - account creation failed",
    },
    {
      endpoint: "POST /Deposit",
      totalRequests: 8920,
      errorCount: 45,
      errorRate: 0.5,
      lastError: "SQLException: Connection timeout",
    },
    {
      endpoint: "POST /Withdraw",
      totalRequests: 6780,
      errorCount: 156,
      errorRate: 2.3,
      lastError: "Insufficient balance for withdrawal",
    },
    {
      endpoint: "POST /Transfer",
      totalRequests: 5430,
      errorCount: 78,
      errorRate: 1.44,
      lastError: "SQLException: Deadlock detected",
    },
    {
      endpoint: "GET /AccountOverview",
      totalRequests: 15600,
      errorCount: 23,
      errorRate: 0.15,
      lastError: "SQLException: Connection pool exhausted",
    },
    {
      endpoint: "POST /EnquireTransaction",
      totalRequests: 4320,
      errorCount: 67,
      errorRate: 1.55,
      lastError: "Invalid date range format",
    },
    {
      endpoint: "POST /OpenBankAccount",
      totalRequests: 2890,
      errorCount: 34,
      errorRate: 1.18,
      lastError: "Duplicate account number generated",
    },
  ];
}

export interface SummaryMetrics {
  avgLatency: number;
  latencyTrend: number;
  totalRequests: number;
  requestsTrend: number;
  errorRate: number;
  errorTrend: number;
  cpuSaturation: number;
  saturationTrend: number;
  activeUsers: number;
  dbConnections: number;
  uptime: string;
  healthScore: number;
}

export function generateSummaryMetrics(): SummaryMetrics {
  return {
    avgLatency: 142,
    latencyTrend: -3.2,
    totalRequests: 59600,
    requestsTrend: 5.8,
    errorRate: 1.58,
    errorTrend: -0.4,
    cpuSaturation: 47,
    saturationTrend: 2.1,
    activeUsers: 234,
    dbConnections: 18,
    uptime: "99.94%",
    healthScore: 92,
  };
}

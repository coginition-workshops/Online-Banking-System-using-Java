export interface MetricDataPoint {
  timestamp: string;
  value: number;
}

export interface LatencyMetrics {
  p50: number;
  p95: number;
  p99: number;
  avg: number;
  history: MetricDataPoint[];
}

export interface TrafficMetrics {
  requestsPerSecond: number;
  totalRequests: number;
  history: MetricDataPoint[];
  byEndpoint: EndpointTraffic[];
}

export interface EndpointTraffic {
  endpoint: string;
  requests: number;
  percentage: number;
}

export interface ErrorMetrics {
  errorRate: number;
  totalErrors: number;
  history: MetricDataPoint[];
  byType: ErrorByType[];
}

export interface ErrorByType {
  type: string;
  count: number;
  percentage: number;
}

export interface SaturationMetrics {
  cpu: number;
  memory: number;
  dbConnections: number;
  threadPool: number;
  history: {
    timestamp: string;
    cpu: number;
    memory: number;
    dbConnections: number;
  }[];
}

export interface GoldenSignals {
  latency: LatencyMetrics;
  traffic: TrafficMetrics;
  errors: ErrorMetrics;
  saturation: SaturationMetrics;
}

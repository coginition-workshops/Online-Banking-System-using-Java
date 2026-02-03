import { GoldenSignals, MetricDataPoint } from '@/types/metrics';

function generateTimeSeriesData(points: number, baseValue: number, variance: number): MetricDataPoint[] {
  const data: MetricDataPoint[] = [];
  const now = new Date();
  
  for (let i = points - 1; i >= 0; i--) {
    const timestamp = new Date(now.getTime() - i * 60000);
    const value = baseValue + (Math.random() - 0.5) * variance;
    data.push({
      timestamp: timestamp.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' }),
      value: Math.max(0, Math.round(value * 100) / 100),
    });
  }
  
  return data;
}

export function generateMockMetrics(): GoldenSignals {
  const latencyHistory = generateTimeSeriesData(30, 150, 100);
  const trafficHistory = generateTimeSeriesData(30, 500, 200);
  const errorHistory = generateTimeSeriesData(30, 2.5, 3);
  
  const saturationHistory = [];
  const now = new Date();
  for (let i = 29; i >= 0; i--) {
    const timestamp = new Date(now.getTime() - i * 60000);
    saturationHistory.push({
      timestamp: timestamp.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' }),
      cpu: Math.max(0, Math.min(100, 45 + (Math.random() - 0.5) * 40)),
      memory: Math.max(0, Math.min(100, 62 + (Math.random() - 0.5) * 20)),
      dbConnections: Math.max(0, Math.min(100, 35 + (Math.random() - 0.5) * 30)),
    });
  }

  return {
    latency: {
      p50: 85 + Math.random() * 30,
      p95: 180 + Math.random() * 50,
      p99: 350 + Math.random() * 100,
      avg: 120 + Math.random() * 40,
      history: latencyHistory,
    },
    traffic: {
      requestsPerSecond: 450 + Math.random() * 150,
      totalRequests: 1250000 + Math.floor(Math.random() * 100000),
      history: trafficHistory,
      byEndpoint: [
        { endpoint: '/login', requests: 45000, percentage: 25 },
        { endpoint: '/account/overview', requests: 36000, percentage: 20 },
        { endpoint: '/deposit', requests: 27000, percentage: 15 },
        { endpoint: '/withdraw', requests: 25200, percentage: 14 },
        { endpoint: '/transfer', requests: 21600, percentage: 12 },
        { endpoint: '/transactions', requests: 14400, percentage: 8 },
        { endpoint: '/signup', requests: 10800, percentage: 6 },
      ],
    },
    errors: {
      errorRate: 1.5 + Math.random() * 2,
      totalErrors: 18500 + Math.floor(Math.random() * 2000),
      history: errorHistory,
      byType: [
        { type: 'Database Connection', count: 5200, percentage: 28 },
        { type: 'Authentication Failed', count: 4800, percentage: 26 },
        { type: 'Validation Error', count: 3700, percentage: 20 },
        { type: 'Insufficient Funds', count: 2960, percentage: 16 },
        { type: 'Timeout', count: 1850, percentage: 10 },
      ],
    },
    saturation: {
      cpu: 45 + Math.random() * 20,
      memory: 62 + Math.random() * 15,
      dbConnections: 35 + Math.random() * 25,
      threadPool: 55 + Math.random() * 20,
      history: saturationHistory,
    },
  };
}

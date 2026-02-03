'use client';

import { useState, useEffect, useCallback } from 'react';
import { RefreshCw, Building2 } from 'lucide-react';
import { GoldenSignals } from '@/types/metrics';
import { generateMockMetrics } from '@/lib/mockData';
import { LatencyPanel } from './LatencyPanel';
import { TrafficPanel } from './TrafficPanel';
import { ErrorPanel } from './ErrorPanel';
import { SaturationPanel } from './SaturationPanel';

export function Dashboard() {
  const [metrics, setMetrics] = useState<GoldenSignals>(() => generateMockMetrics());
  const [lastUpdated, setLastUpdated] = useState<Date>(new Date());
  const [isRefreshing, setIsRefreshing] = useState(false);

  const refreshMetrics = useCallback(() => {
    setIsRefreshing(true);
    setTimeout(() => {
      setMetrics(generateMockMetrics());
      setLastUpdated(new Date());
      setIsRefreshing(false);
    }, 500);
  }, []);

  useEffect(() => {
    const interval = setInterval(refreshMetrics, 30000);
    return () => clearInterval(interval);
  }, [refreshMetrics]);

  const overallHealth = () => {
    const errorRate = metrics.errors.errorRate;
    const p99 = metrics.latency.p99;
    const maxSaturation = Math.max(
      metrics.saturation.cpu,
      metrics.saturation.memory,
      metrics.saturation.dbConnections
    );

    if (errorRate > 5 || p99 > 500 || maxSaturation > 90) return 'critical';
    if (errorRate > 2 || p99 > 300 || maxSaturation > 75) return 'warning';
    return 'healthy';
  };

  const healthColors = {
    healthy: 'bg-green-500',
    warning: 'bg-yellow-500',
    critical: 'bg-red-500',
  };

  const healthLabels = {
    healthy: 'All Systems Operational',
    warning: 'Degraded Performance',
    critical: 'System Issues Detected',
  };

  const health = overallHealth();

  return (
    <div className="min-h-screen bg-gray-100 dark:bg-zinc-950">
      <header className="bg-white dark:bg-zinc-900 shadow-sm border-b border-gray-200 dark:border-zinc-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <Building2 className="w-8 h-8 text-blue-600" />
              <div>
                <h1 className="text-2xl font-bold text-gray-900 dark:text-white">
                  Bank of Java - Golden Signals Dashboard
                </h1>
                <p className="text-sm text-gray-500 dark:text-gray-400">
                  Online Banking System Monitoring
                </p>
              </div>
            </div>
            <div className="flex items-center gap-4">
              <div className="flex items-center gap-2">
                <span className={`w-3 h-3 rounded-full ${healthColors[health]} animate-pulse`} />
                <span className="text-sm font-medium text-gray-700 dark:text-gray-300">
                  {healthLabels[health]}
                </span>
              </div>
              <button
                onClick={refreshMetrics}
                disabled={isRefreshing}
                className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50"
              >
                <RefreshCw className={`w-4 h-4 ${isRefreshing ? 'animate-spin' : ''}`} />
                Refresh
              </button>
            </div>
          </div>
          <div className="mt-2 text-xs text-gray-400">
            Last updated: {lastUpdated.toLocaleTimeString()}
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="grid grid-cols-1 gap-8">
          <LatencyPanel data={metrics.latency} />
          <TrafficPanel data={metrics.traffic} />
          <ErrorPanel data={metrics.errors} />
          <SaturationPanel data={metrics.saturation} />
        </div>

        <footer className="mt-8 text-center text-sm text-gray-500 dark:text-gray-400">
          <p>Golden Signals Monitoring for Online Banking System</p>
          <p className="mt-1">
            Monitoring: Latency | Traffic | Errors | Saturation
          </p>
        </footer>
      </main>
    </div>
  );
}

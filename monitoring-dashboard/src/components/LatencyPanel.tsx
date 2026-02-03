'use client';

import { Clock } from 'lucide-react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import { LatencyMetrics } from '@/types/metrics';
import { MetricCard } from './MetricCard';

interface LatencyPanelProps {
  data: LatencyMetrics;
}

export function LatencyPanel({ data }: LatencyPanelProps) {
  const getLatencyStatus = (p99: number): 'healthy' | 'warning' | 'critical' => {
    if (p99 < 300) return 'healthy';
    if (p99 < 500) return 'warning';
    return 'critical';
  };

  return (
    <div className="bg-white dark:bg-zinc-900 rounded-lg shadow-md p-6">
      <div className="flex items-center gap-2 mb-6">
        <Clock className="w-5 h-5 text-blue-500" />
        <h2 className="text-xl font-semibold text-gray-900 dark:text-white">Latency</h2>
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        <MetricCard
          title="P50"
          value={`${data.p50.toFixed(0)}ms`}
          icon={<Clock className="w-4 h-4" />}
          status="healthy"
        />
        <MetricCard
          title="P95"
          value={`${data.p95.toFixed(0)}ms`}
          icon={<Clock className="w-4 h-4" />}
          status={data.p95 > 200 ? 'warning' : 'healthy'}
        />
        <MetricCard
          title="P99"
          value={`${data.p99.toFixed(0)}ms`}
          icon={<Clock className="w-4 h-4" />}
          status={getLatencyStatus(data.p99)}
        />
        <MetricCard
          title="Average"
          value={`${data.avg.toFixed(0)}ms`}
          icon={<Clock className="w-4 h-4" />}
          status="healthy"
        />
      </div>

      <div className="h-64">
        <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-2">
          Response Time (Last 30 minutes)
        </h3>
        <ResponsiveContainer width="100%" height="100%">
          <LineChart data={data.history}>
            <CartesianGrid strokeDasharray="3 3" stroke="#374151" />
            <XAxis
              dataKey="timestamp"
              stroke="#9CA3AF"
              fontSize={12}
              tickLine={false}
            />
            <YAxis
              stroke="#9CA3AF"
              fontSize={12}
              tickLine={false}
              tickFormatter={(value) => `${value}ms`}
            />
            <Tooltip
              contentStyle={{
                backgroundColor: '#1F2937',
                border: 'none',
                borderRadius: '8px',
                color: '#F9FAFB',
              }}
              formatter={(value) => [`${(value as number).toFixed(0)}ms`, 'Latency']}
            />
            <Line
              type="monotone"
              dataKey="value"
              stroke="#3B82F6"
              strokeWidth={2}
              dot={false}
              activeDot={{ r: 4, fill: '#3B82F6' }}
            />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}

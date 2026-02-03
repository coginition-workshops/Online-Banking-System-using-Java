'use client';

import { Activity } from 'lucide-react';
import { AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, BarChart, Bar, Cell } from 'recharts';
import { TrafficMetrics } from '@/types/metrics';
import { MetricCard } from './MetricCard';

interface TrafficPanelProps {
  data: TrafficMetrics;
}

const COLORS = ['#3B82F6', '#10B981', '#F59E0B', '#EF4444', '#8B5CF6', '#EC4899', '#06B6D4'];

export function TrafficPanel({ data }: TrafficPanelProps) {
  return (
    <div className="bg-white dark:bg-zinc-900 rounded-lg shadow-md p-6">
      <div className="flex items-center gap-2 mb-6">
        <Activity className="w-5 h-5 text-green-500" />
        <h2 className="text-xl font-semibold text-gray-900 dark:text-white">Traffic</h2>
      </div>

      <div className="grid grid-cols-2 gap-4 mb-6">
        <MetricCard
          title="Requests/sec"
          value={data.requestsPerSecond.toFixed(0)}
          subtitle="req/s"
          icon={<Activity className="w-4 h-4" />}
          status="healthy"
        />
        <MetricCard
          title="Total Requests"
          value={data.totalRequests.toLocaleString()}
          subtitle="today"
          icon={<Activity className="w-4 h-4" />}
          status="healthy"
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="h-64">
          <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-2">
            Request Rate (Last 30 minutes)
          </h3>
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={data.history}>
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
                tickFormatter={(value) => `${value}`}
              />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#1F2937',
                  border: 'none',
                  borderRadius: '8px',
                  color: '#F9FAFB',
                }}
                formatter={(value) => [`${(value as number).toFixed(0)} req/s`, 'Traffic']}
              />
              <Area
                type="monotone"
                dataKey="value"
                stroke="#10B981"
                fill="#10B981"
                fillOpacity={0.3}
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>

        <div className="h-64">
          <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-2">
            Traffic by Endpoint
          </h3>
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={data.byEndpoint} layout="vertical">
              <CartesianGrid strokeDasharray="3 3" stroke="#374151" />
              <XAxis type="number" stroke="#9CA3AF" fontSize={12} />
              <YAxis
                type="category"
                dataKey="endpoint"
                stroke="#9CA3AF"
                fontSize={11}
                width={100}
              />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#1F2937',
                  border: 'none',
                  borderRadius: '8px',
                  color: '#F9FAFB',
                }}
                formatter={(value) => [`${(value as number).toLocaleString()} requests`, 'Count']}
              />
              <Bar dataKey="requests" radius={[0, 4, 4, 0]}>
                {data.byEndpoint.map((_, index) => (
                  <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}

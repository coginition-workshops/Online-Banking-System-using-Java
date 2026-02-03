'use client';

import { AlertTriangle } from 'lucide-react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, Legend } from 'recharts';
import { ErrorMetrics } from '@/types/metrics';
import { MetricCard } from './MetricCard';

interface ErrorPanelProps {
  data: ErrorMetrics;
}

const COLORS = ['#EF4444', '#F59E0B', '#FBBF24', '#FB923C', '#F97316'];

export function ErrorPanel({ data }: ErrorPanelProps) {
  const getErrorStatus = (rate: number): 'healthy' | 'warning' | 'critical' => {
    if (rate < 1) return 'healthy';
    if (rate < 5) return 'warning';
    return 'critical';
  };

  return (
    <div className="bg-white dark:bg-zinc-900 rounded-lg shadow-md p-6">
      <div className="flex items-center gap-2 mb-6">
        <AlertTriangle className="w-5 h-5 text-red-500" />
        <h2 className="text-xl font-semibold text-gray-900 dark:text-white">Errors</h2>
      </div>

      <div className="grid grid-cols-2 gap-4 mb-6">
        <MetricCard
          title="Error Rate"
          value={`${data.errorRate.toFixed(2)}%`}
          icon={<AlertTriangle className="w-4 h-4" />}
          status={getErrorStatus(data.errorRate)}
          trend={data.errorRate > 2 ? 'up' : 'down'}
          trendValue={data.errorRate > 2 ? 'Above threshold' : 'Within limits'}
        />
        <MetricCard
          title="Total Errors"
          value={data.totalErrors.toLocaleString()}
          subtitle="today"
          icon={<AlertTriangle className="w-4 h-4" />}
          status={getErrorStatus(data.errorRate)}
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="h-64">
          <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-2">
            Error Rate (Last 30 minutes)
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
                tickFormatter={(value) => `${value}%`}
              />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#1F2937',
                  border: 'none',
                  borderRadius: '8px',
                  color: '#F9FAFB',
                }}
                formatter={(value) => [`${(value as number).toFixed(2)}%`, 'Error Rate']}
              />
              <Line
                type="monotone"
                dataKey="value"
                stroke="#EF4444"
                strokeWidth={2}
                dot={false}
                activeDot={{ r: 4, fill: '#EF4444' }}
              />
            </LineChart>
          </ResponsiveContainer>
        </div>

        <div className="h-64">
          <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-2">
            Errors by Type
          </h3>
          <ResponsiveContainer width="100%" height="100%">
            <PieChart>
              <Pie
                data={data.byType}
                cx="50%"
                cy="50%"
                innerRadius={40}
                outerRadius={70}
                paddingAngle={2}
                dataKey="count"
                nameKey="type"
                label={({ percent }) => `${((percent || 0) * 100).toFixed(0)}%`}
                labelLine={false}
              >
                {data.byType.map((_, index) => (
                  <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                ))}
              </Pie>
              <Tooltip
                contentStyle={{
                  backgroundColor: '#1F2937',
                  border: 'none',
                  borderRadius: '8px',
                  color: '#F9FAFB',
                }}
                formatter={(value, name) => [`${(value as number).toLocaleString()} errors`, name as string]}
              />
              <Legend
                layout="vertical"
                align="right"
                verticalAlign="middle"
                wrapperStyle={{ fontSize: '11px' }}
              />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}

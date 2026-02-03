'use client';

import { Gauge } from 'lucide-react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend } from 'recharts';
import { SaturationMetrics } from '@/types/metrics';
import { MetricCard } from './MetricCard';

interface SaturationPanelProps {
  data: SaturationMetrics;
}

function GaugeIndicator({ value, label, color }: { value: number; label: string; color: string }) {
  const getStatus = (val: number): 'healthy' | 'warning' | 'critical' => {
    if (val < 60) return 'healthy';
    if (val < 80) return 'warning';
    return 'critical';
  };

  const status = getStatus(value);
  const statusColors = {
    healthy: 'bg-green-500',
    warning: 'bg-yellow-500',
    critical: 'bg-red-500',
  };

  return (
    <div className="flex flex-col items-center">
      <div className="relative w-24 h-24">
        <svg className="w-24 h-24 transform -rotate-90" viewBox="0 0 100 100">
          <circle
            cx="50"
            cy="50"
            r="40"
            fill="none"
            stroke="#374151"
            strokeWidth="8"
          />
          <circle
            cx="50"
            cy="50"
            r="40"
            fill="none"
            stroke={color}
            strokeWidth="8"
            strokeLinecap="round"
            strokeDasharray={`${value * 2.51} 251`}
          />
        </svg>
        <div className="absolute inset-0 flex items-center justify-center">
          <span className="text-lg font-bold text-gray-900 dark:text-white">{value.toFixed(0)}%</span>
        </div>
      </div>
      <span className="mt-2 text-sm font-medium text-gray-600 dark:text-gray-400">{label}</span>
      <span className={`mt-1 w-2 h-2 rounded-full ${statusColors[status]}`} />
    </div>
  );
}

export function SaturationPanel({ data }: SaturationPanelProps) {
  const getSaturationStatus = (value: number): 'healthy' | 'warning' | 'critical' => {
    if (value < 60) return 'healthy';
    if (value < 80) return 'warning';
    return 'critical';
  };

  return (
    <div className="bg-white dark:bg-zinc-900 rounded-lg shadow-md p-6">
      <div className="flex items-center gap-2 mb-6">
        <Gauge className="w-5 h-5 text-purple-500" />
        <h2 className="text-xl font-semibold text-gray-900 dark:text-white">Saturation</h2>
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        <MetricCard
          title="CPU Usage"
          value={`${data.cpu.toFixed(0)}%`}
          icon={<Gauge className="w-4 h-4" />}
          status={getSaturationStatus(data.cpu)}
        />
        <MetricCard
          title="Memory"
          value={`${data.memory.toFixed(0)}%`}
          icon={<Gauge className="w-4 h-4" />}
          status={getSaturationStatus(data.memory)}
        />
        <MetricCard
          title="DB Connections"
          value={`${data.dbConnections.toFixed(0)}%`}
          icon={<Gauge className="w-4 h-4" />}
          status={getSaturationStatus(data.dbConnections)}
        />
        <MetricCard
          title="Thread Pool"
          value={`${data.threadPool.toFixed(0)}%`}
          icon={<Gauge className="w-4 h-4" />}
          status={getSaturationStatus(data.threadPool)}
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="flex justify-around items-center py-4">
          <GaugeIndicator value={data.cpu} label="CPU" color="#8B5CF6" />
          <GaugeIndicator value={data.memory} label="Memory" color="#3B82F6" />
          <GaugeIndicator value={data.dbConnections} label="DB Conn" color="#10B981" />
        </div>

        <div className="h-64">
          <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-2">
            Resource Utilization (Last 30 minutes)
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
                domain={[0, 100]}
                tickFormatter={(value) => `${value}%`}
              />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#1F2937',
                  border: 'none',
                  borderRadius: '8px',
                  color: '#F9FAFB',
                }}
                formatter={(value) => [`${(value as number).toFixed(1)}%`]}
              />
              <Legend />
              <Line
                type="monotone"
                dataKey="cpu"
                name="CPU"
                stroke="#8B5CF6"
                strokeWidth={2}
                dot={false}
              />
              <Line
                type="monotone"
                dataKey="memory"
                name="Memory"
                stroke="#3B82F6"
                strokeWidth={2}
                dot={false}
              />
              <Line
                type="monotone"
                dataKey="dbConnections"
                name="DB Connections"
                stroke="#10B981"
                strokeWidth={2}
                dot={false}
              />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}

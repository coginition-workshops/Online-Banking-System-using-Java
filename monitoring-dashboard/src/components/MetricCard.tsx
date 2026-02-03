'use client';

import { ReactNode } from 'react';

interface MetricCardProps {
  title: string;
  value: string | number;
  subtitle?: string;
  icon: ReactNode;
  trend?: 'up' | 'down' | 'neutral';
  trendValue?: string;
  status?: 'healthy' | 'warning' | 'critical';
}

export function MetricCard({
  title,
  value,
  subtitle,
  icon,
  trend,
  trendValue,
  status = 'healthy',
}: MetricCardProps) {
  const statusColors = {
    healthy: 'border-l-green-500',
    warning: 'border-l-yellow-500',
    critical: 'border-l-red-500',
  };

  const trendColors = {
    up: 'text-red-500',
    down: 'text-green-500',
    neutral: 'text-gray-500',
  };

  const trendIcons = {
    up: '↑',
    down: '↓',
    neutral: '→',
  };

  return (
    <div
      className={`bg-white dark:bg-zinc-900 rounded-lg shadow-md p-6 border-l-4 ${statusColors[status]}`}
    >
      <div className="flex items-center justify-between mb-2">
        <span className="text-sm font-medium text-gray-500 dark:text-gray-400">{title}</span>
        <span className="text-gray-400 dark:text-gray-500">{icon}</span>
      </div>
      <div className="flex items-baseline gap-2">
        <span className="text-3xl font-bold text-gray-900 dark:text-white">{value}</span>
        {subtitle && (
          <span className="text-sm text-gray-500 dark:text-gray-400">{subtitle}</span>
        )}
      </div>
      {trend && trendValue && (
        <div className={`mt-2 text-sm ${trendColors[trend]}`}>
          <span>{trendIcons[trend]}</span>
          <span className="ml-1">{trendValue}</span>
        </div>
      )}
    </div>
  );
}

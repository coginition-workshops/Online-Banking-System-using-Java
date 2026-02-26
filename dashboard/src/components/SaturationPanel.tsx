"use client";

import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Legend,
} from "recharts";
import { generateSaturationData } from "@/lib/mock-data";

interface GaugeProps {
  label: string;
  value: number;
  max: number;
  color: string;
  unit: string;
  description: string;
}

function Gauge({ label, value, max, color, unit, description }: GaugeProps) {
  const percentage = Math.min((value / max) * 100, 100);
  const status =
    percentage < 60 ? "Healthy" : percentage < 80 ? "Warning" : "Critical";
  const statusColor =
    percentage < 60
      ? "text-emerald-400"
      : percentage < 80
        ? "text-amber-400"
        : "text-red-400";

  return (
    <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-5">
      <div className="flex items-center justify-between mb-3">
        <span className="text-sm text-gray-400 font-medium">{label}</span>
        <span className={`text-xs font-medium ${statusColor}`}>{status}</span>
      </div>
      <div className="flex items-end gap-2 mb-3">
        <span className="text-3xl font-bold text-white">{value}</span>
        <span className="text-sm text-gray-400 mb-1">{unit}</span>
      </div>
      <div className="w-full bg-gray-800 rounded-full h-2.5 mb-2">
        <div
          className="h-2.5 rounded-full transition-all duration-500"
          style={{
            width: `${percentage}%`,
            backgroundColor: color,
          }}
        />
      </div>
      <div className="flex justify-between text-xs text-gray-500">
        <span>{description}</span>
        <span>
          {Math.round(percentage)}% of {max}
          {unit}
        </span>
      </div>
    </div>
  );
}

export default function SaturationPanel() {
  const saturationData = generateSaturationData();

  const latest = saturationData[saturationData.length - 1];

  return (
    <div className="space-y-6">
      {/* Resource Gauges */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        <Gauge
          label="CPU Usage"
          value={latest.cpuUsage}
          max={100}
          color="#3b82f6"
          unit="%"
          description="Application server CPU"
        />
        <Gauge
          label="Memory Usage"
          value={latest.memoryUsage}
          max={100}
          color="#8b5cf6"
          unit="%"
          description="JVM heap utilization"
        />
        <Gauge
          label="DB Connection Pool"
          value={latest.dbConnectionPool}
          max={100}
          color="#f59e0b"
          unit="%"
          description="SQL Server connection pool"
        />
        <Gauge
          label="Thread Pool"
          value={latest.threadPool}
          max={100}
          color="#10b981"
          unit="%"
          description="Servlet container threads"
        />
        <Gauge
          label="Disk I/O"
          value={latest.diskIO}
          max={100}
          color="#06b6d4"
          unit="%"
          description="Transaction log writes"
        />
        <Gauge
          label="Network Bandwidth"
          value={38}
          max={100}
          color="#ec4899"
          unit="%"
          description="Network interface utilization"
        />
      </div>

      {/* Resource Usage Over Time */}
      <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-6">
        <h3 className="text-lg font-semibold text-white mb-1">
          Resource Utilization Trends (24h)
        </h3>
        <p className="text-sm text-gray-400 mb-4">
          CPU, memory, DB connections, and thread pool usage over time
        </p>
        <div className="h-80">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={saturationData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis
                dataKey="timestamp"
                stroke="#64748b"
                fontSize={11}
                tickLine={false}
                interval={3}
              />
              <YAxis
                stroke="#64748b"
                fontSize={11}
                tickLine={false}
                axisLine={false}
                tickFormatter={(v) => `${v}%`}
                domain={[0, 100]}
              />
              <Tooltip
                contentStyle={{
                  backgroundColor: "#1e293b",
                  border: "1px solid #334155",
                  borderRadius: "8px",
                  fontSize: "12px",
                }}
                formatter={(value: number) => [`${value}%`]}
              />
              <Legend />
              <Line
                type="monotone"
                dataKey="cpuUsage"
                stroke="#3b82f6"
                strokeWidth={2}
                dot={false}
                name="CPU"
              />
              <Line
                type="monotone"
                dataKey="memoryUsage"
                stroke="#8b5cf6"
                strokeWidth={2}
                dot={false}
                name="Memory"
              />
              <Line
                type="monotone"
                dataKey="dbConnectionPool"
                stroke="#f59e0b"
                strokeWidth={2}
                dot={false}
                name="DB Pool"
              />
              <Line
                type="monotone"
                dataKey="threadPool"
                stroke="#10b981"
                strokeWidth={2}
                dot={false}
                name="Threads"
              />
              <Line
                type="monotone"
                dataKey="diskIO"
                stroke="#06b6d4"
                strokeWidth={2}
                dot={false}
                name="Disk I/O"
              />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Saturation Alerts */}
      <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-6">
        <h3 className="text-lg font-semibold text-white mb-4">
          Resource Alerts & Thresholds
        </h3>
        <div className="space-y-3">
          {[
            {
              resource: "DB Connection Pool",
              message:
                "Connection pool utilization exceeded 70% threshold at 14:32 UTC. Consider increasing max pool size in DBConnection.java.",
              severity: "warning" as const,
              time: "2h ago",
            },
            {
              resource: "JVM Heap Memory",
              message:
                "Memory usage trending upward. Potential memory leak in Transaction.searchTransaction() - Vector objects not being garbage collected.",
              severity: "warning" as const,
              time: "4h ago",
            },
            {
              resource: "CPU Usage",
              message:
                "Brief CPU spike to 82% during batch transaction inquiry. EnquireTransaction.FetchTransaction() creating excessive DB connections.",
              severity: "info" as const,
              time: "6h ago",
            },
          ].map((alert, i) => (
            <div
              key={i}
              className={`flex items-start gap-3 p-4 rounded-lg border ${
                alert.severity === "warning"
                  ? "bg-amber-500/5 border-amber-500/20"
                  : "bg-blue-500/5 border-blue-500/20"
              }`}
            >
              <div
                className={`mt-0.5 w-2 h-2 rounded-full flex-shrink-0 ${
                  alert.severity === "warning"
                    ? "bg-amber-500"
                    : "bg-blue-500"
                }`}
              />
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <span className="text-sm font-medium text-white">
                    {alert.resource}
                  </span>
                  <span className="text-xs text-gray-500">{alert.time}</span>
                </div>
                <p className="text-xs text-gray-400">{alert.message}</p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

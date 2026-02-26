"use client";

import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from "recharts";
import {
  generateLatencyTimeSeries,
  generateEndpointLatencies,
} from "@/lib/mock-data";

export default function LatencyPanel() {
  const latencyTimeSeries = generateLatencyTimeSeries();
  const endpointLatencies = generateEndpointLatencies();

  return (
    <div className="space-y-6">
      {/* Latency Over Time Chart */}
      <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-6">
        <h3 className="text-lg font-semibold text-white mb-1">
          Average Response Latency (24h)
        </h3>
        <p className="text-sm text-gray-400 mb-4">
          Average response time across all banking endpoints
        </p>
        <div className="h-72">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={latencyTimeSeries}>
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
                tickFormatter={(v) => `${v}ms`}
              />
              <Tooltip
                contentStyle={{
                  backgroundColor: "#1e293b",
                  border: "1px solid #334155",
                  borderRadius: "8px",
                  fontSize: "12px",
                }}
                formatter={(value: number) => [`${value}ms`, "Avg Latency"]}
              />
              <Line
                type="monotone"
                dataKey="value"
                stroke="#3b82f6"
                strokeWidth={2}
                dot={false}
                activeDot={{ r: 4, fill: "#3b82f6" }}
              />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Endpoint Latency Breakdown Table */}
      <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-6">
        <h3 className="text-lg font-semibold text-white mb-1">
          Endpoint Latency Breakdown
        </h3>
        <p className="text-sm text-gray-400 mb-4">
          Percentile latencies for each banking servlet endpoint
        </p>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-gray-800">
                <th className="text-left py-3 px-4 text-gray-400 font-medium">
                  Endpoint
                </th>
                <th className="text-right py-3 px-4 text-gray-400 font-medium">
                  P50
                </th>
                <th className="text-right py-3 px-4 text-gray-400 font-medium">
                  P95
                </th>
                <th className="text-right py-3 px-4 text-gray-400 font-medium">
                  P99
                </th>
                <th className="text-right py-3 px-4 text-gray-400 font-medium">
                  Avg
                </th>
                <th className="text-right py-3 px-4 text-gray-400 font-medium">
                  Status
                </th>
              </tr>
            </thead>
            <tbody>
              {endpointLatencies.map((ep) => (
                <tr
                  key={ep.endpoint}
                  className="border-b border-gray-800/50 hover:bg-gray-800/30 transition-colors"
                >
                  <td className="py-3 px-4 font-mono text-xs text-blue-400">
                    {ep.endpoint}
                  </td>
                  <td className="text-right py-3 px-4 text-gray-300">
                    {ep.p50}ms
                  </td>
                  <td className="text-right py-3 px-4 text-gray-300">
                    {ep.p95}ms
                  </td>
                  <td className="text-right py-3 px-4 text-gray-300">
                    {ep.p99}ms
                  </td>
                  <td className="text-right py-3 px-4 text-white font-medium">
                    {ep.avg}ms
                  </td>
                  <td className="text-right py-3 px-4">
                    <span
                      className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium ${
                        ep.p99 < 500
                          ? "bg-emerald-500/10 text-emerald-400"
                          : ep.p99 < 800
                            ? "bg-amber-500/10 text-amber-400"
                            : "bg-red-500/10 text-red-400"
                      }`}
                    >
                      {ep.p99 < 500
                        ? "Healthy"
                        : ep.p99 < 800
                          ? "Warning"
                          : "Critical"}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

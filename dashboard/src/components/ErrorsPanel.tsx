"use client";

import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Legend,
  PieChart,
  Pie,
  Cell,
} from "recharts";
import {
  generateErrorData,
  generateEndpointErrorRates,
} from "@/lib/mock-data";

const ERROR_COLORS = ["#ef4444", "#f59e0b", "#8b5cf6", "#6366f1"];

export default function ErrorsPanel() {
  const errorData = generateErrorData();
  const endpointErrors = generateEndpointErrorRates();

  const totalErrors = errorData.reduce((sum, d) => sum + d.total, 0);
  const errorBreakdown = [
    {
      name: "Auth Errors",
      value: errorData.reduce((sum, d) => sum + d.authErrors, 0),
    },
    {
      name: "Validation Errors",
      value: errorData.reduce((sum, d) => sum + d.validationErrors, 0),
    },
    {
      name: "SQL Errors",
      value: errorData.reduce((sum, d) => sum + d.sqlErrors, 0),
    },
    {
      name: "Server Errors",
      value: errorData.reduce((sum, d) => sum + d.serverErrors, 0),
    },
  ];

  return (
    <div className="space-y-6">
      {/* Error Summary */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-5">
          <p className="text-sm text-gray-400 mb-1">Total Errors (24h)</p>
          <p className="text-3xl font-bold text-red-400">{totalErrors}</p>
        </div>
        <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-5">
          <p className="text-sm text-gray-400 mb-1">Error Rate</p>
          <p className="text-3xl font-bold text-amber-400">1.58%</p>
        </div>
        <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-5">
          <p className="text-sm text-gray-400 mb-1">Top Error Source</p>
          <p className="text-xl font-bold text-white">LoginServlet</p>
          <p className="text-xs text-gray-400 mt-1">
            Authentication failures
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Error Time Series */}
        <div className="lg:col-span-2 bg-gray-900/50 border border-gray-800 rounded-xl p-6">
          <h3 className="text-lg font-semibold text-white mb-1">
            Errors Over Time (24h)
          </h3>
          <p className="text-sm text-gray-400 mb-4">
            Error count by category per hour
          </p>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={errorData}>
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
                />
                <Tooltip
                  contentStyle={{
                    backgroundColor: "#1e293b",
                    border: "1px solid #334155",
                    borderRadius: "8px",
                    fontSize: "12px",
                  }}
                />
                <Legend />
                <Area
                  type="monotone"
                  dataKey="authErrors"
                  stackId="1"
                  stroke="#ef4444"
                  fill="#ef4444"
                  fillOpacity={0.3}
                  name="Auth Errors"
                />
                <Area
                  type="monotone"
                  dataKey="validationErrors"
                  stackId="1"
                  stroke="#f59e0b"
                  fill="#f59e0b"
                  fillOpacity={0.3}
                  name="Validation"
                />
                <Area
                  type="monotone"
                  dataKey="sqlErrors"
                  stackId="1"
                  stroke="#8b5cf6"
                  fill="#8b5cf6"
                  fillOpacity={0.3}
                  name="SQL Errors"
                />
                <Area
                  type="monotone"
                  dataKey="serverErrors"
                  stackId="1"
                  stroke="#6366f1"
                  fill="#6366f1"
                  fillOpacity={0.3}
                  name="Server Errors"
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Error Distribution Pie */}
        <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-6">
          <h3 className="text-lg font-semibold text-white mb-1">
            Error Distribution
          </h3>
          <p className="text-sm text-gray-400 mb-4">Breakdown by category</p>
          <div className="h-56">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={errorBreakdown}
                  cx="50%"
                  cy="50%"
                  innerRadius={50}
                  outerRadius={80}
                  paddingAngle={4}
                  dataKey="value"
                >
                  {errorBreakdown.map((_, index) => (
                    <Cell
                      key={`cell-${index}`}
                      fill={ERROR_COLORS[index % ERROR_COLORS.length]}
                    />
                  ))}
                </Pie>
                <Tooltip
                  contentStyle={{
                    backgroundColor: "#1e293b",
                    border: "1px solid #334155",
                    borderRadius: "8px",
                    fontSize: "12px",
                  }}
                />
              </PieChart>
            </ResponsiveContainer>
          </div>
          <div className="space-y-2 mt-2">
            {errorBreakdown.map((item, i) => (
              <div key={item.name} className="flex items-center justify-between text-xs">
                <div className="flex items-center gap-2">
                  <div
                    className="w-2.5 h-2.5 rounded-full"
                    style={{ backgroundColor: ERROR_COLORS[i] }}
                  />
                  <span className="text-gray-400">{item.name}</span>
                </div>
                <span className="text-gray-300 font-medium">{item.value}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Endpoint Error Rate Table */}
      <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-6">
        <h3 className="text-lg font-semibold text-white mb-1">
          Endpoint Error Rates
        </h3>
        <p className="text-sm text-gray-400 mb-4">
          Error rates per banking servlet endpoint
        </p>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-gray-800">
                <th className="text-left py-3 px-4 text-gray-400 font-medium">
                  Endpoint
                </th>
                <th className="text-right py-3 px-4 text-gray-400 font-medium">
                  Requests
                </th>
                <th className="text-right py-3 px-4 text-gray-400 font-medium">
                  Errors
                </th>
                <th className="text-right py-3 px-4 text-gray-400 font-medium">
                  Error Rate
                </th>
                <th className="text-left py-3 px-4 text-gray-400 font-medium">
                  Last Error
                </th>
              </tr>
            </thead>
            <tbody>
              {endpointErrors.map((ep) => (
                <tr
                  key={ep.endpoint}
                  className="border-b border-gray-800/50 hover:bg-gray-800/30 transition-colors"
                >
                  <td className="py-3 px-4 font-mono text-xs text-blue-400">
                    {ep.endpoint}
                  </td>
                  <td className="text-right py-3 px-4 text-gray-300">
                    {ep.totalRequests.toLocaleString()}
                  </td>
                  <td className="text-right py-3 px-4 text-gray-300">
                    {ep.errorCount}
                  </td>
                  <td className="text-right py-3 px-4">
                    <span
                      className={`font-medium ${
                        ep.errorRate < 1
                          ? "text-emerald-400"
                          : ep.errorRate < 2.5
                            ? "text-amber-400"
                            : "text-red-400"
                      }`}
                    >
                      {ep.errorRate}%
                    </span>
                  </td>
                  <td className="py-3 px-4 text-xs text-gray-400 max-w-xs truncate">
                    {ep.lastError}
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

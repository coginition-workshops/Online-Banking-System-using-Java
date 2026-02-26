"use client";

import {
  AreaChart,
  Area,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Legend,
} from "recharts";
import { generateTrafficData } from "@/lib/mock-data";

export default function TrafficPanel() {
  const trafficData = generateTrafficData();

  const totals = trafficData.reduce(
    (acc, d) => ({
      requests: acc.requests + d.requests,
      logins: acc.logins + d.logins,
      deposits: acc.deposits + d.deposits,
      withdrawals: acc.withdrawals + d.withdrawals,
      transfers: acc.transfers + d.transfers,
    }),
    { requests: 0, logins: 0, deposits: 0, withdrawals: 0, transfers: 0 }
  );

  return (
    <div className="space-y-6">
      {/* Traffic Summary Cards */}
      <div className="grid grid-cols-2 md:grid-cols-5 gap-4">
        {[
          {
            label: "Total Requests",
            value: totals.requests.toLocaleString(),
            color: "text-blue-400",
          },
          {
            label: "Logins",
            value: totals.logins.toLocaleString(),
            color: "text-emerald-400",
          },
          {
            label: "Deposits",
            value: totals.deposits.toLocaleString(),
            color: "text-purple-400",
          },
          {
            label: "Withdrawals",
            value: totals.withdrawals.toLocaleString(),
            color: "text-amber-400",
          },
          {
            label: "Transfers",
            value: totals.transfers.toLocaleString(),
            color: "text-cyan-400",
          },
        ].map((item) => (
          <div
            key={item.label}
            className="bg-gray-900/50 border border-gray-800 rounded-xl p-4 text-center"
          >
            <p className="text-xs text-gray-400 mb-1">{item.label}</p>
            <p className={`text-2xl font-bold ${item.color}`}>{item.value}</p>
            <p className="text-xs text-gray-500 mt-1">Last 24h</p>
          </div>
        ))}
      </div>

      {/* Total Requests Over Time */}
      <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-6">
        <h3 className="text-lg font-semibold text-white mb-1">
          Request Volume (24h)
        </h3>
        <p className="text-sm text-gray-400 mb-4">
          Total HTTP requests per hour across all banking servlets
        </p>
        <div className="h-72">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={trafficData}>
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
                dataKey="requests"
                stroke="#3b82f6"
                fill="#3b82f6"
                fillOpacity={0.15}
                strokeWidth={2}
                name="Total Requests"
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Transaction Breakdown */}
      <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-6">
        <h3 className="text-lg font-semibold text-white mb-1">
          Transaction Breakdown (24h)
        </h3>
        <p className="text-sm text-gray-400 mb-4">
          Deposits, withdrawals, and transfers per hour
        </p>
        <div className="h-72">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={trafficData}>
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
              <Bar
                dataKey="deposits"
                fill="#8b5cf6"
                name="Deposits"
                radius={[2, 2, 0, 0]}
              />
              <Bar
                dataKey="withdrawals"
                fill="#f59e0b"
                name="Withdrawals"
                radius={[2, 2, 0, 0]}
              />
              <Bar
                dataKey="transfers"
                fill="#06b6d4"
                name="Transfers"
                radius={[2, 2, 0, 0]}
              />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}

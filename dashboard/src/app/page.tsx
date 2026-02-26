"use client";

import { useState } from "react";
import MetricCard from "@/components/MetricCard";
import LatencyPanel from "@/components/LatencyPanel";
import TrafficPanel from "@/components/TrafficPanel";
import ErrorsPanel from "@/components/ErrorsPanel";
import SaturationPanel from "@/components/SaturationPanel";
import { generateSummaryMetrics } from "@/lib/mock-data";

type Tab = "overview" | "latency" | "traffic" | "errors" | "saturation";

const tabs: { id: Tab; label: string; color: string }[] = [
  { id: "overview", label: "Overview", color: "text-white" },
  { id: "latency", label: "Latency", color: "text-blue-400" },
  { id: "traffic", label: "Traffic", color: "text-emerald-400" },
  { id: "errors", label: "Errors", color: "text-red-400" },
  { id: "saturation", label: "Saturation", color: "text-amber-400" },
];

function ClockIcon() {
  return (
    <svg
      className="w-5 h-5"
      fill="none"
      stroke="currentColor"
      viewBox="0 0 24 24"
    >
      <path
        strokeLinecap="round"
        strokeLinejoin="round"
        strokeWidth={2}
        d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"
      />
    </svg>
  );
}

function ChartIcon() {
  return (
    <svg
      className="w-5 h-5"
      fill="none"
      stroke="currentColor"
      viewBox="0 0 24 24"
    >
      <path
        strokeLinecap="round"
        strokeLinejoin="round"
        strokeWidth={2}
        d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"
      />
    </svg>
  );
}

function AlertIcon() {
  return (
    <svg
      className="w-5 h-5"
      fill="none"
      stroke="currentColor"
      viewBox="0 0 24 24"
    >
      <path
        strokeLinecap="round"
        strokeLinejoin="round"
        strokeWidth={2}
        d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4.5c-.77-.833-2.694-.833-3.464 0L3.34 16.5c-.77.833.192 2.5 1.732 2.5z"
      />
    </svg>
  );
}

function GaugeIcon() {
  return (
    <svg
      className="w-5 h-5"
      fill="none"
      stroke="currentColor"
      viewBox="0 0 24 24"
    >
      <path
        strokeLinecap="round"
        strokeLinejoin="round"
        strokeWidth={2}
        d="M13 10V3L4 14h7v7l9-11h-7z"
      />
    </svg>
  );
}

export default function Dashboard() {
  const [activeTab, setActiveTab] = useState<Tab>("overview");
  const metrics = generateSummaryMetrics();

  return (
    <div className="min-h-screen bg-[#0a0f1c]">
      {/* Header */}
      <header className="border-b border-gray-800 bg-gray-900/50 backdrop-blur-sm sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            <div className="flex items-center gap-3">
              <div className="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center">
                <svg
                  className="w-5 h-5 text-white"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"
                  />
                </svg>
              </div>
              <div>
                <h1 className="text-lg font-bold text-white">
                  Golden Signals Dashboard
                </h1>
                <p className="text-xs text-gray-400">
                  Online Banking System Monitoring
                </p>
              </div>
            </div>
            <div className="flex items-center gap-4">
              <div className="flex items-center gap-2">
                <div className="w-2 h-2 bg-emerald-500 rounded-full animate-pulse" />
                <span className="text-xs text-gray-400">Live</span>
              </div>
              <span className="text-xs text-gray-500">
                Last updated: {new Date().toLocaleTimeString()}
              </span>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        {/* Navigation Tabs */}
        <nav className="flex gap-1 mb-6 bg-gray-900/50 p-1 rounded-xl border border-gray-800 w-fit">
          {tabs.map((tab) => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`px-4 py-2 rounded-lg text-sm font-medium transition-all ${
                activeTab === tab.id
                  ? "bg-gray-800 text-white shadow-sm"
                  : "text-gray-400 hover:text-gray-300 hover:bg-gray-800/50"
              }`}
            >
              {tab.label}
            </button>
          ))}
        </nav>

        {/* Overview Tab */}
        {activeTab === "overview" && (
          <div className="space-y-6">
            {/* Summary Metric Cards */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
              <MetricCard
                title="Avg Latency"
                value={metrics.avgLatency}
                unit="ms"
                trend={metrics.latencyTrend}
                icon={<ClockIcon />}
                color="blue"
              />
              <MetricCard
                title="Total Requests (24h)"
                value={metrics.totalRequests.toLocaleString()}
                trend={metrics.requestsTrend}
                icon={<ChartIcon />}
                color="green"
              />
              <MetricCard
                title="Error Rate"
                value={metrics.errorRate}
                unit="%"
                trend={metrics.errorTrend}
                icon={<AlertIcon />}
                color="red"
              />
              <MetricCard
                title="CPU Saturation"
                value={metrics.cpuSaturation}
                unit="%"
                trend={metrics.saturationTrend}
                icon={<GaugeIcon />}
                color="yellow"
              />
            </div>

            {/* Secondary Metrics */}
            <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
              <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-5">
                <p className="text-sm text-gray-400 mb-1">Active Users</p>
                <p className="text-2xl font-bold text-white">
                  {metrics.activeUsers}
                </p>
              </div>
              <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-5">
                <p className="text-sm text-gray-400 mb-1">DB Connections</p>
                <p className="text-2xl font-bold text-white">
                  {metrics.dbConnections}
                  <span className="text-sm text-gray-400 ml-1">/ 30</span>
                </p>
              </div>
              <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-5">
                <p className="text-sm text-gray-400 mb-1">Uptime</p>
                <p className="text-2xl font-bold text-emerald-400">
                  {metrics.uptime}
                </p>
              </div>
              <div className="bg-gray-900/50 border border-gray-800 rounded-xl p-5">
                <p className="text-sm text-gray-400 mb-1">Health Score</p>
                <div className="flex items-end gap-2">
                  <p className="text-2xl font-bold text-white">
                    {metrics.healthScore}
                  </p>
                  <p className="text-sm text-gray-400 mb-0.5">/ 100</p>
                </div>
                <div className="w-full bg-gray-800 rounded-full h-1.5 mt-2">
                  <div
                    className="h-1.5 rounded-full bg-emerald-500"
                    style={{ width: `${metrics.healthScore}%` }}
                  />
                </div>
              </div>
            </div>

            {/* All four signals preview */}
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              <div
                className="bg-gray-900/50 border border-gray-800 rounded-xl p-6 cursor-pointer hover:border-blue-500/30 transition-colors"
                onClick={() => setActiveTab("latency")}
              >
                <div className="flex items-center gap-2 mb-2">
                  <div className="w-3 h-3 bg-blue-500 rounded-full" />
                  <h3 className="text-base font-semibold text-white">
                    Latency
                  </h3>
                </div>
                <p className="text-sm text-gray-400 mb-3">
                  How long it takes to service requests to LoginServlet,
                  Transaction endpoints, and AccountOverview.
                </p>
                <div className="flex gap-4 text-sm">
                  <div>
                    <span className="text-gray-500">P50:</span>{" "}
                    <span className="text-white">112ms</span>
                  </div>
                  <div>
                    <span className="text-gray-500">P95:</span>{" "}
                    <span className="text-white">295ms</span>
                  </div>
                  <div>
                    <span className="text-gray-500">P99:</span>{" "}
                    <span className="text-amber-400">604ms</span>
                  </div>
                </div>
              </div>

              <div
                className="bg-gray-900/50 border border-gray-800 rounded-xl p-6 cursor-pointer hover:border-emerald-500/30 transition-colors"
                onClick={() => setActiveTab("traffic")}
              >
                <div className="flex items-center gap-2 mb-2">
                  <div className="w-3 h-3 bg-emerald-500 rounded-full" />
                  <h3 className="text-base font-semibold text-white">
                    Traffic
                  </h3>
                </div>
                <p className="text-sm text-gray-400 mb-3">
                  Request volume across banking operations: logins, deposits,
                  withdrawals, and transfers.
                </p>
                <div className="flex gap-4 text-sm">
                  <div>
                    <span className="text-gray-500">RPS:</span>{" "}
                    <span className="text-white">14.2</span>
                  </div>
                  <div>
                    <span className="text-gray-500">Peak:</span>{" "}
                    <span className="text-white">28.5</span>
                  </div>
                  <div>
                    <span className="text-gray-500">24h:</span>{" "}
                    <span className="text-emerald-400">59.6K</span>
                  </div>
                </div>
              </div>

              <div
                className="bg-gray-900/50 border border-gray-800 rounded-xl p-6 cursor-pointer hover:border-red-500/30 transition-colors"
                onClick={() => setActiveTab("errors")}
              >
                <div className="flex items-center gap-2 mb-2">
                  <div className="w-3 h-3 bg-red-500 rounded-full" />
                  <h3 className="text-base font-semibold text-white">
                    Errors
                  </h3>
                </div>
                <p className="text-sm text-gray-400 mb-3">
                  Error rates including SQLException, authentication failures,
                  and validation errors from servlets.
                </p>
                <div className="flex gap-4 text-sm">
                  <div>
                    <span className="text-gray-500">Rate:</span>{" "}
                    <span className="text-amber-400">1.58%</span>
                  </div>
                  <div>
                    <span className="text-gray-500">24h:</span>{" "}
                    <span className="text-white">834</span>
                  </div>
                  <div>
                    <span className="text-gray-500">Top:</span>{" "}
                    <span className="text-red-400">Auth</span>
                  </div>
                </div>
              </div>

              <div
                className="bg-gray-900/50 border border-gray-800 rounded-xl p-6 cursor-pointer hover:border-amber-500/30 transition-colors"
                onClick={() => setActiveTab("saturation")}
              >
                <div className="flex items-center gap-2 mb-2">
                  <div className="w-3 h-3 bg-amber-500 rounded-full" />
                  <h3 className="text-base font-semibold text-white">
                    Saturation
                  </h3>
                </div>
                <p className="text-sm text-gray-400 mb-3">
                  Resource utilization: CPU, JVM heap memory, SQL Server DB
                  connection pool, and servlet threads.
                </p>
                <div className="flex gap-4 text-sm">
                  <div>
                    <span className="text-gray-500">CPU:</span>{" "}
                    <span className="text-white">47%</span>
                  </div>
                  <div>
                    <span className="text-gray-500">Mem:</span>{" "}
                    <span className="text-amber-400">62%</span>
                  </div>
                  <div>
                    <span className="text-gray-500">DB:</span>{" "}
                    <span className="text-white">55%</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Signal-specific tabs */}
        {activeTab === "latency" && <LatencyPanel />}
        {activeTab === "traffic" && <TrafficPanel />}
        {activeTab === "errors" && <ErrorsPanel />}
        {activeTab === "saturation" && <SaturationPanel />}
      </main>

      {/* Footer */}
      <footer className="border-t border-gray-800 mt-8 py-4">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <p className="text-xs text-gray-500 text-center">
            Golden Signals Dashboard for Online Banking System (Java Servlet) |
            Monitoring: Latency, Traffic, Errors, Saturation
          </p>
        </div>
      </footer>
    </div>
  );
}

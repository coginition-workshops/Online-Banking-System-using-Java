"use client";

import { BarChart, Bar, XAxis, YAxis, ResponsiveContainer, Tooltip, Cell, PieChart, Pie } from "recharts";
import { services, getOverallHealth, getAnomalyStats, getLintStats } from "@/lib/data";

export default function OverviewStats() {
  const health = getOverallHealth();
  const anomalyStats = getAnomalyStats();
  const lintStats = getLintStats();

  const healthData = [
    { name: "Healthy", value: health.healthy, color: "#10b981" },
    { name: "Degraded", value: health.degraded, color: "#f59e0b" },
    { name: "Critical", value: health.critical, color: "#ef4444" },
  ];

  const anomalyBySeverity = [
    { name: "Critical", value: anomalyStats.bySeverity.critical, color: "#ef4444" },
    { name: "High", value: anomalyStats.bySeverity.high, color: "#f97316" },
    { name: "Medium", value: anomalyStats.bySeverity.medium, color: "#f59e0b" },
    { name: "Low", value: anomalyStats.bySeverity.low, color: "#3b82f6" },
  ];

  const anomalyByType = [
    { name: "Security", value: anomalyStats.byType.security, color: "#ef4444" },
    { name: "Reliability", value: anomalyStats.byType.reliability, color: "#f97316" },
    { name: "Performance", value: anomalyStats.byType.performance, color: "#8b5cf6" },
    { name: "Code Quality", value: anomalyStats.byType["code-quality"], color: "#3b82f6" },
  ];

  const sloComplianceData = services.map((s) => ({
    name: s.name.replace(" Service", ""),
    availability: s.slo.availability.current,
    target: s.slo.availability.target,
  }));

  return (
    <div className="space-y-6">
      {/* Top Stats Row */}
      <div className="grid grid-cols-2 md:grid-cols-5 gap-4">
        <div className="bg-white dark:bg-zinc-900 rounded-xl border border-zinc-200 dark:border-zinc-800 p-4">
          <p className="text-3xl font-bold text-zinc-900 dark:text-zinc-100">{services.length}</p>
          <p className="text-xs text-zinc-500 mt-1">Total Services</p>
        </div>
        <div className="bg-emerald-50 dark:bg-emerald-900/20 rounded-xl border border-emerald-200 dark:border-emerald-800 p-4">
          <p className="text-3xl font-bold text-emerald-600">{health.healthy}</p>
          <p className="text-xs text-emerald-600 mt-1">Healthy</p>
        </div>
        <div className="bg-amber-50 dark:bg-amber-900/20 rounded-xl border border-amber-200 dark:border-amber-800 p-4">
          <p className="text-3xl font-bold text-amber-600">{health.degraded}</p>
          <p className="text-xs text-amber-600 mt-1">Degraded</p>
        </div>
        <div className="bg-red-50 dark:bg-red-900/20 rounded-xl border border-red-200 dark:border-red-800 p-4">
          <p className="text-3xl font-bold text-red-600">{health.critical}</p>
          <p className="text-xs text-red-600 mt-1">Critical</p>
        </div>
        <div className="bg-zinc-50 dark:bg-zinc-800 rounded-xl border border-zinc-200 dark:border-zinc-700 p-4">
          <p className="text-3xl font-bold text-zinc-700 dark:text-zinc-300">{anomalyStats.total}</p>
          <p className="text-xs text-zinc-500 mt-1">Anomalies Found</p>
        </div>
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {/* Service Health Pie */}
        <div className="bg-white dark:bg-zinc-900 rounded-xl border border-zinc-200 dark:border-zinc-800 p-4">
          <h3 className="text-sm font-semibold text-zinc-700 dark:text-zinc-300 mb-3">Service Health</h3>
          <ResponsiveContainer width="100%" height={180}>
            <PieChart>
              <Pie
                data={healthData}
                cx="50%"
                cy="50%"
                innerRadius={50}
                outerRadius={70}
                paddingAngle={3}
                dataKey="value"
              >
                {healthData.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={entry.color} />
                ))}
              </Pie>
              <Tooltip
                contentStyle={{ background: "#18181b", border: "1px solid #3f3f46", borderRadius: "8px", fontSize: "12px" }}
                itemStyle={{ color: "#e4e4e7" }}
              />
            </PieChart>
          </ResponsiveContainer>
          <div className="flex justify-center gap-4 mt-2">
            {healthData.map((d) => (
              <div key={d.name} className="flex items-center gap-1.5">
                <div className="w-2 h-2 rounded-full" style={{ backgroundColor: d.color }} />
                <span className="text-xs text-zinc-500">{d.name} ({d.value})</span>
              </div>
            ))}
          </div>
        </div>

        {/* Anomaly Severity Bar */}
        <div className="bg-white dark:bg-zinc-900 rounded-xl border border-zinc-200 dark:border-zinc-800 p-4">
          <h3 className="text-sm font-semibold text-zinc-700 dark:text-zinc-300 mb-3">Anomalies by Severity</h3>
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={anomalyBySeverity}>
              <XAxis dataKey="name" tick={{ fontSize: 11 }} />
              <YAxis tick={{ fontSize: 11 }} />
              <Tooltip
                contentStyle={{ background: "#18181b", border: "1px solid #3f3f46", borderRadius: "8px", fontSize: "12px" }}
                itemStyle={{ color: "#e4e4e7" }}
              />
              <Bar dataKey="value" radius={[4, 4, 0, 0]}>
                {anomalyBySeverity.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={entry.color} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </div>

        {/* Anomaly Type Bar */}
        <div className="bg-white dark:bg-zinc-900 rounded-xl border border-zinc-200 dark:border-zinc-800 p-4">
          <h3 className="text-sm font-semibold text-zinc-700 dark:text-zinc-300 mb-3">Anomalies by Type</h3>
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={anomalyByType}>
              <XAxis dataKey="name" tick={{ fontSize: 11 }} />
              <YAxis tick={{ fontSize: 11 }} />
              <Tooltip
                contentStyle={{ background: "#18181b", border: "1px solid #3f3f46", borderRadius: "8px", fontSize: "12px" }}
                itemStyle={{ color: "#e4e4e7" }}
              />
              <Bar dataKey="value" radius={[4, 4, 0, 0]}>
                {anomalyByType.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={entry.color} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Lint Stats Summary */}
      <div className="bg-white dark:bg-zinc-900 rounded-xl border border-zinc-200 dark:border-zinc-800 p-4">
        <h3 className="text-sm font-semibold text-zinc-700 dark:text-zinc-300 mb-3">Lint & Code Quality Summary</h3>
        <div className="grid grid-cols-4 gap-4 text-center">
          <div>
            <p className="text-2xl font-bold text-red-600">{lintStats.errors}</p>
            <p className="text-xs text-zinc-500">Lint Errors</p>
          </div>
          <div>
            <p className="text-2xl font-bold text-amber-600">{lintStats.warnings}</p>
            <p className="text-xs text-zinc-500">Lint Warnings</p>
          </div>
          <div>
            <p className="text-2xl font-bold text-zinc-700 dark:text-zinc-300">{lintStats.total}</p>
            <p className="text-xs text-zinc-500">Unique Rules Triggered</p>
          </div>
          <div>
            <p className="text-2xl font-bold text-zinc-700 dark:text-zinc-300">{lintStats.totalOccurrences}</p>
            <p className="text-xs text-zinc-500">Total Occurrences</p>
          </div>
        </div>
      </div>

      {/* SLO Compliance */}
      <div className="bg-white dark:bg-zinc-900 rounded-xl border border-zinc-200 dark:border-zinc-800 p-4">
        <h3 className="text-sm font-semibold text-zinc-700 dark:text-zinc-300 mb-3">Availability SLO Compliance by Service</h3>
        <ResponsiveContainer width="100%" height={200}>
          <BarChart data={sloComplianceData} layout="vertical">
            <XAxis type="number" domain={[99, 100]} tick={{ fontSize: 11 }} />
            <YAxis type="category" dataKey="name" tick={{ fontSize: 11 }} width={140} />
            <Tooltip
              contentStyle={{ background: "#18181b", border: "1px solid #3f3f46", borderRadius: "8px", fontSize: "12px" }}
              itemStyle={{ color: "#e4e4e7" }}
              formatter={(value?: number | string) => [`${value}%`, "Availability"]}
            />
            <Bar dataKey="availability" radius={[0, 4, 4, 0]}>
              {sloComplianceData.map((entry, index) => (
                <Cell
                  key={`cell-${index}`}
                  fill={entry.availability >= entry.target ? "#10b981" : entry.availability >= entry.target - 0.1 ? "#f59e0b" : "#ef4444"}
                />
              ))}
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}

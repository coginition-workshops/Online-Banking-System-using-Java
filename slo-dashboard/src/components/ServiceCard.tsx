"use client";

import StatusBadge from "./StatusBadge";
import SLOGauge from "./SLOGauge";
import TrendChart from "./TrendChart";
import type { ServiceSLO } from "@/lib/data";

interface ServiceCardProps {
  service: ServiceSLO;
}

export default function ServiceCard({ service }: ServiceCardProps) {
  const { slo, errorBudget } = service;
  const budgetPercent = Math.round((errorBudget.remaining / errorBudget.total) * 100);
  const budgetColor = budgetPercent > 50 ? "text-emerald-500" : budgetPercent > 20 ? "text-amber-500" : "text-red-500";
  const burnRateColor = errorBudget.burnRate > 3 ? "text-red-500" : errorBudget.burnRate > 1.5 ? "text-amber-500" : "text-emerald-500";

  return (
    <div className="bg-white dark:bg-zinc-900 rounded-xl border border-zinc-200 dark:border-zinc-800 p-5 shadow-sm hover:shadow-md transition-shadow">
      <div className="flex items-start justify-between mb-4">
        <div>
          <h3 className="text-base font-semibold text-zinc-900 dark:text-zinc-100">{service.name}</h3>
          <p className="text-xs text-zinc-500 mt-0.5">{service.category}</p>
        </div>
        <StatusBadge status={service.status} />
      </div>

      <p className="text-xs text-zinc-500 dark:text-zinc-400 mb-4 line-clamp-2">{service.description}</p>

      <div className="grid grid-cols-2 gap-3 mb-4">
        <SLOGauge label="Availability" current={slo.availability.current} target={slo.availability.target} />
        <SLOGauge label="Error Rate" current={slo.errorRate.current} target={slo.errorRate.target} inverted />
        <SLOGauge label="Latency P50" current={slo.latency.currentP50Ms} target={slo.latency.targetP50Ms} unit="ms" inverted />
        <SLOGauge label="Latency P99" current={slo.latency.currentP99Ms} target={slo.latency.targetP99Ms} unit="ms" inverted />
      </div>

      <div className="mb-4">
        <p className="text-xs text-zinc-500 mb-1">Availability Trend (30d)</p>
        <TrendChart data={slo.availability.trend} target={slo.availability.target} />
      </div>

      <div className="flex items-center justify-between pt-3 border-t border-zinc-100 dark:border-zinc-800">
        <div>
          <span className="text-[10px] text-zinc-400 uppercase tracking-wider">Error Budget</span>
          <p className={`text-sm font-bold ${budgetColor}`}>
            {budgetPercent > 0 ? `${budgetPercent}%` : "Exhausted"} remaining
          </p>
        </div>
        <div className="text-right">
          <span className="text-[10px] text-zinc-400 uppercase tracking-wider">Burn Rate</span>
          <p className={`text-sm font-bold ${burnRateColor}`}>{errorBudget.burnRate}x</p>
        </div>
      </div>

      {service.incidents.length > 0 && (
        <div className="mt-3 pt-3 border-t border-zinc-100 dark:border-zinc-800">
          <p className="text-[10px] text-zinc-400 uppercase tracking-wider mb-1">Recent Incidents ({service.incidents.length})</p>
          <div className="text-xs text-zinc-500">
            {service.incidents[0].description.substring(0, 80)}...
          </div>
        </div>
      )}

      <div className="mt-3 pt-3 border-t border-zinc-100 dark:border-zinc-800">
        <p className="text-[10px] text-zinc-400 uppercase tracking-wider mb-1">Source Files</p>
        <div className="flex flex-wrap gap-1">
          {service.sourceFiles.map((f) => (
            <span key={f} className="text-[10px] bg-zinc-100 dark:bg-zinc-800 px-1.5 py-0.5 rounded font-mono">{f}</span>
          ))}
        </div>
      </div>
    </div>
  );
}

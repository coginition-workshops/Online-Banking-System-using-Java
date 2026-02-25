"use client";

import { useState } from "react";
import SeverityBadge from "./SeverityBadge";
import type { Anomaly } from "@/lib/data";

interface AnomalyTableProps {
  anomalies: Anomaly[];
}

export default function AnomalyTable({ anomalies }: AnomalyTableProps) {
  const [filter, setFilter] = useState<string>("all");
  const [expandedId, setExpandedId] = useState<string | null>(null);

  const types = ["all", "security", "reliability", "performance", "code-quality"];
  const filtered = filter === "all" ? anomalies : anomalies.filter((a) => a.type === filter);

  return (
    <div>
      <div className="flex gap-2 mb-4 flex-wrap">
        {types.map((t) => (
          <button
            key={t}
            onClick={() => setFilter(t)}
            className={`px-3 py-1.5 rounded-lg text-xs font-medium transition-colors ${
              filter === t
                ? "bg-zinc-900 text-white dark:bg-white dark:text-zinc-900"
                : "bg-zinc-100 text-zinc-600 hover:bg-zinc-200 dark:bg-zinc-800 dark:text-zinc-400 dark:hover:bg-zinc-700"
            }`}
          >
            {t === "all" ? "All" : t.charAt(0).toUpperCase() + t.slice(1).replace("-", " ")}
            <span className="ml-1 opacity-60">
              ({t === "all" ? anomalies.length : anomalies.filter((a) => a.type === t).length})
            </span>
          </button>
        ))}
      </div>

      <div className="space-y-2">
        {filtered.map((anomaly) => (
          <div
            key={anomaly.id}
            className="bg-white dark:bg-zinc-900 border border-zinc-200 dark:border-zinc-800 rounded-lg overflow-hidden"
          >
            <button
              onClick={() => setExpandedId(expandedId === anomaly.id ? null : anomaly.id)}
              className="w-full px-4 py-3 flex items-center gap-3 text-left hover:bg-zinc-50 dark:hover:bg-zinc-800/50 transition-colors"
            >
              <span className="text-xs font-mono text-zinc-400 w-16 shrink-0">{anomaly.id}</span>
              <SeverityBadge severity={anomaly.severity} />
              <span className="text-sm font-medium text-zinc-900 dark:text-zinc-100 flex-1">{anomaly.title}</span>
              <span className="text-xs text-zinc-500">{anomaly.serviceName}</span>
              <svg
                className={`w-4 h-4 text-zinc-400 transition-transform ${expandedId === anomaly.id ? "rotate-180" : ""}`}
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
              >
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
              </svg>
            </button>

            {expandedId === anomaly.id && (
              <div className="px-4 pb-4 border-t border-zinc-100 dark:border-zinc-800 pt-3">
                <p className="text-sm text-zinc-600 dark:text-zinc-400 mb-3">{anomaly.description}</p>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-3 mb-3">
                  <div>
                    <p className="text-[10px] text-zinc-400 uppercase tracking-wider mb-1">Affected Files</p>
                    <div className="flex flex-wrap gap-1">
                      {anomaly.affectedFiles.map((f) => (
                        <span key={f} className="text-xs bg-zinc-100 dark:bg-zinc-800 px-2 py-0.5 rounded font-mono">{f}</span>
                      ))}
                    </div>
                  </div>
                  <div>
                    <p className="text-[10px] text-zinc-400 uppercase tracking-wider mb-1">Affected Methods</p>
                    <div className="flex flex-wrap gap-1">
                      {anomaly.affectedMethods.map((m) => (
                        <span key={m} className="text-xs bg-zinc-100 dark:bg-zinc-800 px-2 py-0.5 rounded font-mono">{m}</span>
                      ))}
                    </div>
                  </div>
                </div>

                <div className="bg-emerald-50 dark:bg-emerald-900/20 border border-emerald-200 dark:border-emerald-800 rounded-lg p-3">
                  <p className="text-[10px] text-emerald-600 dark:text-emerald-400 uppercase tracking-wider mb-1 font-semibold">Recommendation</p>
                  <p className="text-sm text-emerald-800 dark:text-emerald-300">{anomaly.recommendation}</p>
                </div>

                {anomaly.cweId && (
                  <p className="text-xs text-zinc-400 mt-2">
                    Reference: <span className="font-mono">{anomaly.cweId}</span>
                  </p>
                )}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}

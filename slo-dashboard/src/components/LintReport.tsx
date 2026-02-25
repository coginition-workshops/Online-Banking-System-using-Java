"use client";

import SeverityBadge from "./SeverityBadge";
import type { LintIssue } from "@/lib/data";
import { commonMistakesHistory } from "@/lib/data";

interface LintReportProps {
  issues: LintIssue[];
}

export default function LintReport({ issues }: LintReportProps) {
  const errors = issues.filter((i) => i.severity === "error");
  const warnings = issues.filter((i) => i.severity === "warning");
  const totalOccurrences = issues.reduce((sum, i) => sum + i.occurrences, 0);

  const categoryCount: Record<string, number> = {};
  issues.forEach((i) => {
    categoryCount[i.category] = (categoryCount[i.category] || 0) + i.occurrences;
  });

  return (
    <div className="space-y-6">
      {/* Summary Stats */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div className="bg-red-50 dark:bg-red-900/20 rounded-lg p-4 border border-red-200 dark:border-red-800">
          <p className="text-2xl font-bold text-red-600">{errors.length}</p>
          <p className="text-xs text-red-500">Errors</p>
        </div>
        <div className="bg-amber-50 dark:bg-amber-900/20 rounded-lg p-4 border border-amber-200 dark:border-amber-800">
          <p className="text-2xl font-bold text-amber-600">{warnings.length}</p>
          <p className="text-xs text-amber-500">Warnings</p>
        </div>
        <div className="bg-zinc-50 dark:bg-zinc-800 rounded-lg p-4 border border-zinc-200 dark:border-zinc-700">
          <p className="text-2xl font-bold text-zinc-700 dark:text-zinc-300">{issues.length}</p>
          <p className="text-xs text-zinc-500">Unique Rules</p>
        </div>
        <div className="bg-zinc-50 dark:bg-zinc-800 rounded-lg p-4 border border-zinc-200 dark:border-zinc-700">
          <p className="text-2xl font-bold text-zinc-700 dark:text-zinc-300">{totalOccurrences}</p>
          <p className="text-xs text-zinc-500">Total Occurrences</p>
        </div>
      </div>

      {/* Issues by Category */}
      <div>
        <h3 className="text-sm font-semibold text-zinc-700 dark:text-zinc-300 mb-3">Issues by Category</h3>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
          {Object.entries(categoryCount)
            .sort(([, a], [, b]) => b - a)
            .map(([category, count]) => (
              <div key={category} className="bg-white dark:bg-zinc-900 border border-zinc-200 dark:border-zinc-800 rounded-lg p-3">
                <p className="text-lg font-bold text-zinc-800 dark:text-zinc-200">{count}</p>
                <p className="text-xs text-zinc-500">{category}</p>
              </div>
            ))}
        </div>
      </div>

      {/* Lint Issues Table */}
      <div>
        <h3 className="text-sm font-semibold text-zinc-700 dark:text-zinc-300 mb-3">All Lint Issues</h3>
        <div className="bg-white dark:bg-zinc-900 border border-zinc-200 dark:border-zinc-800 rounded-lg overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-zinc-50 dark:bg-zinc-800 border-b border-zinc-200 dark:border-zinc-700">
                  <th className="text-left px-4 py-2 text-xs font-semibold text-zinc-500">Severity</th>
                  <th className="text-left px-4 py-2 text-xs font-semibold text-zinc-500">Rule</th>
                  <th className="text-left px-4 py-2 text-xs font-semibold text-zinc-500">File:Line</th>
                  <th className="text-left px-4 py-2 text-xs font-semibold text-zinc-500">Message</th>
                  <th className="text-right px-4 py-2 text-xs font-semibold text-zinc-500">Count</th>
                </tr>
              </thead>
              <tbody>
                {issues.map((issue) => (
                  <tr key={issue.id} className="border-b border-zinc-100 dark:border-zinc-800 hover:bg-zinc-50 dark:hover:bg-zinc-800/50">
                    <td className="px-4 py-2.5">
                      <span className={`inline-flex items-center px-2 py-0.5 rounded text-xs font-semibold ${
                        issue.severity === "error"
                          ? "bg-red-100 dark:bg-red-900/30 text-red-700 dark:text-red-400"
                          : "bg-amber-100 dark:bg-amber-900/30 text-amber-700 dark:text-amber-400"
                      }`}>
                        {issue.severity}
                      </span>
                    </td>
                    <td className="px-4 py-2.5 font-mono text-xs text-zinc-600 dark:text-zinc-400">{issue.rule}</td>
                    <td className="px-4 py-2.5 font-mono text-xs text-zinc-600 dark:text-zinc-400">{issue.file}:{issue.line}</td>
                    <td className="px-4 py-2.5 text-xs text-zinc-700 dark:text-zinc-300">{issue.message}</td>
                    <td className="px-4 py-2.5 text-right font-bold text-zinc-700 dark:text-zinc-300">{issue.occurrences}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Common Mistakes History */}
      <div>
        <h3 className="text-sm font-semibold text-zinc-700 dark:text-zinc-300 mb-3">Common Mistakes (Historical Patterns)</h3>
        <div className="space-y-2">
          {commonMistakesHistory.map((mistake, idx) => (
            <div key={idx} className="bg-white dark:bg-zinc-900 border border-zinc-200 dark:border-zinc-800 rounded-lg p-4 flex items-center gap-4">
              <SeverityBadge severity={mistake.severity} />
              <div className="flex-1">
                <p className="text-sm font-medium text-zinc-800 dark:text-zinc-200">{mistake.pattern}</p>
                <p className="text-xs text-zinc-500">Services: {mistake.services.join(", ")}</p>
              </div>
              <div className="text-right">
                <p className="text-lg font-bold text-zinc-700 dark:text-zinc-300">{mistake.occurrences}</p>
                <p className="text-[10px] text-zinc-400">occurrences</p>
              </div>
              <div className="text-right min-w-[80px]">
                <span className={`text-xs font-medium ${
                  mistake.trend === "increasing" ? "text-red-500" : mistake.trend === "decreasing" ? "text-emerald-500" : "text-zinc-400"
                }`}>
                  {mistake.trend === "increasing" ? "Increasing" : mistake.trend === "decreasing" ? "Decreasing" : "Stable"}
                </span>
                <p className="text-[10px] text-zinc-400">since {mistake.firstSeen}</p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

"use client";

import { useState } from "react";
import Navigation from "@/components/Navigation";
import OverviewStats from "@/components/OverviewStats";
import ServiceCard from "@/components/ServiceCard";
import AnomalyTable from "@/components/AnomalyTable";
import LintReport from "@/components/LintReport";
import { services, anomalies, lintIssues } from "@/lib/data";

export default function Home() {
  const [activeTab, setActiveTab] = useState("overview");

  return (
    <div className="min-h-screen bg-zinc-50 dark:bg-zinc-950">
      <Navigation activeTab={activeTab} onTabChange={setActiveTab} />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        {activeTab === "overview" && (
          <div>
            <div className="mb-6">
              <h2 className="text-xl font-bold text-zinc-900 dark:text-zinc-100">System Overview</h2>
              <p className="text-sm text-zinc-500 mt-1">
                SLO compliance dashboard for the Online Banking System — monitoring {services.length} services with {anomalies.length} anomalies detected.
              </p>
            </div>
            <OverviewStats />
          </div>
        )}

        {activeTab === "services" && (
          <div>
            <div className="mb-6">
              <h2 className="text-xl font-bold text-zinc-900 dark:text-zinc-100">Service SLOs</h2>
              <p className="text-sm text-zinc-500 mt-1">
                Detailed SLO metrics, error budgets, and trends for each banking service.
              </p>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
              {services.map((service) => (
                <ServiceCard key={service.id} service={service} />
              ))}
            </div>
          </div>
        )}

        {activeTab === "anomalies" && (
          <div>
            <div className="mb-6">
              <h2 className="text-xl font-bold text-zinc-900 dark:text-zinc-100">Anomaly & Issue Analysis</h2>
              <p className="text-sm text-zinc-500 mt-1">
                {anomalies.length} anomalies detected across {services.length} services. Filter by type to focus on specific categories.
              </p>
            </div>

            {/* Summary cards */}
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
              <div className="bg-red-50 dark:bg-red-900/20 rounded-xl border border-red-200 dark:border-red-800 p-4">
                <p className="text-2xl font-bold text-red-600">{anomalies.filter((a) => a.type === "security").length}</p>
                <p className="text-xs text-red-500">Security Issues</p>
              </div>
              <div className="bg-orange-50 dark:bg-orange-900/20 rounded-xl border border-orange-200 dark:border-orange-800 p-4">
                <p className="text-2xl font-bold text-orange-600">{anomalies.filter((a) => a.type === "reliability").length}</p>
                <p className="text-xs text-orange-500">Reliability Issues</p>
              </div>
              <div className="bg-purple-50 dark:bg-purple-900/20 rounded-xl border border-purple-200 dark:border-purple-800 p-4">
                <p className="text-2xl font-bold text-purple-600">{anomalies.filter((a) => a.type === "performance").length}</p>
                <p className="text-xs text-purple-500">Performance Issues</p>
              </div>
              <div className="bg-blue-50 dark:bg-blue-900/20 rounded-xl border border-blue-200 dark:border-blue-800 p-4">
                <p className="text-2xl font-bold text-blue-600">{anomalies.filter((a) => a.type === "code-quality").length}</p>
                <p className="text-xs text-blue-500">Code Quality Issues</p>
              </div>
            </div>

            <AnomalyTable anomalies={anomalies} />
          </div>
        )}

        {activeTab === "lint" && (
          <div>
            <div className="mb-6">
              <h2 className="text-xl font-bold text-zinc-900 dark:text-zinc-100">Lint & Code Quality Report</h2>
              <p className="text-sm text-zinc-500 mt-1">
                Code linting results with historical common mistakes tracking across all services.
              </p>
            </div>
            <LintReport issues={lintIssues} />
          </div>
        )}
      </main>

      <footer className="border-t border-zinc-200 dark:border-zinc-800 py-4 mt-8">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
          <p className="text-xs text-zinc-400">
            SLO Dashboard for Online Banking System — Last updated: {new Date().toLocaleString()}
          </p>
        </div>
      </footer>
    </div>
  );
}

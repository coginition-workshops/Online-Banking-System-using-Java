"use client";

interface SLOGaugeProps {
  label: string;
  current: number;
  target: number;
  unit?: string;
  inverted?: boolean; // true for metrics where lower is better (error rate, latency)
}

export default function SLOGauge({ label, current, target, unit = "%", inverted = false }: SLOGaugeProps) {
  const isMetTarget = inverted ? current <= target : current >= target;
  const ratio = inverted
    ? target === 0 ? (current === 0 ? 1 : 0) : Math.max(0, Math.min(1, target / current))
    : target === 0 ? 1 : Math.min(1, current / target);
  const percentage = Math.round(ratio * 100);

  const colorClass = isMetTarget
    ? "text-emerald-500"
    : ratio > 0.95
      ? "text-amber-500"
      : "text-red-500";

  const bgClass = isMetTarget
    ? "bg-emerald-500"
    : ratio > 0.95
      ? "bg-amber-500"
      : "bg-red-500";

  return (
    <div className="flex flex-col gap-1.5">
      <div className="flex justify-between items-baseline">
        <span className="text-xs text-zinc-500 font-medium">{label}</span>
        <span className={`text-sm font-bold ${colorClass}`}>
          {current}{unit}
        </span>
      </div>
      <div className="w-full h-2 bg-zinc-200 dark:bg-zinc-700 rounded-full overflow-hidden">
        <div
          className={`h-full rounded-full transition-all duration-500 ${bgClass}`}
          style={{ width: `${percentage}%` }}
        />
      </div>
      <div className="flex justify-between">
        <span className="text-[10px] text-zinc-400">Target: {target}{unit}</span>
        <span className={`text-[10px] font-medium ${isMetTarget ? "text-emerald-600" : "text-red-500"}`}>
          {isMetTarget ? "Met" : "Breached"}
        </span>
      </div>
    </div>
  );
}

"use client";

interface MetricCardProps {
  title: string;
  value: string | number;
  unit?: string;
  trend?: number;
  icon: React.ReactNode;
  color: "green" | "blue" | "red" | "yellow" | "purple";
}

const colorMap = {
  green: {
    bg: "bg-emerald-500/10",
    border: "border-emerald-500/20",
    text: "text-emerald-400",
    icon: "text-emerald-500",
  },
  blue: {
    bg: "bg-blue-500/10",
    border: "border-blue-500/20",
    text: "text-blue-400",
    icon: "text-blue-500",
  },
  red: {
    bg: "bg-red-500/10",
    border: "border-red-500/20",
    text: "text-red-400",
    icon: "text-red-500",
  },
  yellow: {
    bg: "bg-amber-500/10",
    border: "border-amber-500/20",
    text: "text-amber-400",
    icon: "text-amber-500",
  },
  purple: {
    bg: "bg-purple-500/10",
    border: "border-purple-500/20",
    text: "text-purple-400",
    icon: "text-purple-500",
  },
};

export default function MetricCard({
  title,
  value,
  unit,
  trend,
  icon,
  color,
}: MetricCardProps) {
  const colors = colorMap[color];

  return (
    <div
      className={`${colors.bg} ${colors.border} border rounded-xl p-5 transition-all hover:scale-[1.02] hover:shadow-lg`}
    >
      <div className="flex items-center justify-between mb-3">
        <span className="text-sm text-gray-400 font-medium">{title}</span>
        <span className={`${colors.icon}`}>{icon}</span>
      </div>
      <div className="flex items-end gap-2">
        <span className="text-3xl font-bold text-white">{value}</span>
        {unit && <span className="text-sm text-gray-400 mb-1">{unit}</span>}
      </div>
      {trend !== undefined && (
        <div className="mt-2 flex items-center gap-1">
          <span
            className={`text-xs font-medium ${trend >= 0 ? "text-emerald-400" : "text-red-400"}`}
          >
            {trend >= 0 ? "\u2191" : "\u2193"} {Math.abs(trend)}%
          </span>
          <span className="text-xs text-gray-500">vs last period</span>
        </div>
      )}
    </div>
  );
}

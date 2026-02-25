"use client";

import { LineChart, Line, ResponsiveContainer, Tooltip, ReferenceLine } from "recharts";

interface TrendChartProps {
  data: number[];
  target?: number;
  color?: string;
  height?: number;
  inverted?: boolean;
}

export default function TrendChart({ data, target, color = "#10b981", height = 60, inverted = false }: TrendChartProps) {
  const chartData = data.map((value, index) => ({ day: index + 1, value }));

  const isBreached = target !== undefined
    ? inverted
      ? data[data.length - 1] > target
      : data[data.length - 1] < target
    : false;

  const lineColor = isBreached ? "#ef4444" : color;

  return (
    <ResponsiveContainer width="100%" height={height}>
      <LineChart data={chartData}>
        <Tooltip
          contentStyle={{ background: "#18181b", border: "1px solid #3f3f46", borderRadius: "8px", fontSize: "12px" }}
          labelStyle={{ color: "#a1a1aa" }}
          itemStyle={{ color: "#e4e4e7" }}
          formatter={(value?: number | string) => [typeof value === "number" ? value.toFixed(2) : String(value ?? ""), "Value"]}
          labelFormatter={(label) => `Day ${label}`}
        />
        {target !== undefined && (
          <ReferenceLine y={target} stroke="#6b7280" strokeDasharray="3 3" />
        )}
        <Line
          type="monotone"
          dataKey="value"
          stroke={lineColor}
          strokeWidth={2}
          dot={false}
          activeDot={{ r: 3 }}
        />
      </LineChart>
    </ResponsiveContainer>
  );
}

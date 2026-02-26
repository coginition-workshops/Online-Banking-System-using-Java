import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Golden Signals Dashboard - Online Banking System",
  description:
    "Monitoring dashboard for the four golden signals: Latency, Traffic, Errors, and Saturation",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="antialiased">{children}</body>
    </html>
  );
}

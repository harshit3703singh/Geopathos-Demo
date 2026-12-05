import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Station Dashboard | GeoPathos",
  description: "GeoPathos station monitoring dashboard.",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}

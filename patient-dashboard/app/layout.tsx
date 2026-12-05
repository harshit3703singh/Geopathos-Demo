import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Patient Dashboard | GeoPathos",
  description: "GeoPathos patient directory demo dashboard.",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}

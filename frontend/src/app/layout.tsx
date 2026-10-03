import type { Metadata, Viewport } from "next";

import { RegistroServiceWorker } from "@/componentes/RegistroServiceWorker";

import "./globals.css";

export const metadata: Metadata = {
  title: { default: "SIPE", template: "%s · SIPE" },
  description: "Sistema de Inspeção Preventiva de Extintores — IFBA",
  applicationName: "SIPE",
  appleWebApp: { capable: true, title: "SIPE", statusBarStyle: "default" },
  icons: { icon: "/icones/icone.svg", apple: "/icones/icone.svg" },
};

export const viewport: Viewport = {
  themeColor: "#1f6e2c",
  width: "device-width",
  initialScale: 1,
};

export default function LayoutRaiz({ children }: { children: React.ReactNode }) {
  return (
    <html lang="pt-BR">
      <body>
        {children}
        <RegistroServiceWorker />
      </body>
    </html>
  );
}

import type { Metadata, Viewport } from "next";
import { Public_Sans } from "next/font/google";

import { RegistroServiceWorker } from "@/componentes/RegistroServiceWorker";

import "./globals.css";

/** Public Sans: desenhada para serviços públicos; servida pelo próprio app (funciona offline no PWA). */
const publicSans = Public_Sans({ subsets: ["latin"], variable: "--fonte-public-sans", display: "swap" });

export const metadata: Metadata = {
  title: { default: "SIPE", template: "%s · SIPE" },
  description: "Sistema de Inspeção Preventiva de Extintores — IFBA",
  applicationName: "SIPE",
  appleWebApp: { capable: true, title: "SIPE", statusBarStyle: "default" },
  icons: { icon: "/icones/icone.svg", apple: "/icones/icone.svg" },
};

export const viewport: Viewport = {
  themeColor: [
    { media: "(prefers-color-scheme: light)", color: "#ffffff" },
    { media: "(prefers-color-scheme: dark)", color: "#1a201b" },
  ],
  width: "device-width",
  initialScale: 1,
};

export default function LayoutRaiz({ children }: { children: React.ReactNode }) {
  return (
    <html lang="pt-BR" className={publicSans.variable}>
      <body>
        {children}
        <RegistroServiceWorker />
      </body>
    </html>
  );
}

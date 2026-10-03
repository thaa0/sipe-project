import type { Metadata, Viewport } from "next";
import { IBM_Plex_Mono, IBM_Plex_Sans } from "next/font/google";

import { RegistroServiceWorker } from "@/componentes/RegistroServiceWorker";

import "./globals.css";

/**
 * IBM Plex Sans (texto) e Plex Mono (códigos e datas): desenho técnico e institucional, legível em telas pequenas.
 * Servidas pelo próprio app (next/font), então funcionam offline no PWA.
 */
const plex = IBM_Plex_Sans({
  subsets: ["latin"],
  weight: ["400", "500", "600", "700"],
  variable: "--fonte-plex",
  display: "swap",
});
const plexMono = IBM_Plex_Mono({ subsets: ["latin"], weight: ["500", "600"], variable: "--fonte-plex-mono", display: "swap" });

export const metadata: Metadata = {
  title: { default: "SIPE", template: "%s · SIPE" },
  description: "Sistema de Inspeção Preventiva de Extintores do IFBA",
  applicationName: "SIPE",
  appleWebApp: { capable: true, title: "SIPE", statusBarStyle: "default" },
  icons: { icon: "/icones/icone.svg", apple: "/icones/icone.svg" },
};

export const viewport: Viewport = {
  themeColor: [
    { media: "(prefers-color-scheme: light)", color: "#0f2a1d" },
    { media: "(prefers-color-scheme: dark)", color: "#0b1a12" },
  ],
  width: "device-width",
  initialScale: 1,
};

export default function LayoutRaiz({ children }: { children: React.ReactNode }) {
  return (
    <html lang="pt-BR" className={`${plex.variable} ${plexMono.variable}`}>
      <body>
        {children}
        <RegistroServiceWorker />
      </body>
    </html>
  );
}

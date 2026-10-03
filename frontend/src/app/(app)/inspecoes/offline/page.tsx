import type { Metadata } from "next";
import { Suspense } from "react";

import { InspecaoOffline } from "@/componentes/offline/InspecaoOffline";

export const metadata: Metadata = { title: "Inspeção sem internet" };

/** Tela 100% no navegador: o service worker a serve do cache quando não há rede (SIPE-23). */
export default function PaginaInspecaoOffline() {
  return (
    <Suspense>
      <InspecaoOffline />
    </Suspense>
  );
}

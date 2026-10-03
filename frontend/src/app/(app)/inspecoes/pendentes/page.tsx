import type { Metadata } from "next";

import { ListaPendentes } from "@/componentes/offline/ListaPendentes";

export const metadata: Metadata = { title: "Pendentes de sincronização" };

/** Tela 100% no navegador, disponível sem rede (SIPE-23). */
export default function PaginaPendentes() {
  return <ListaPendentes />;
}

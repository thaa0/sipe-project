import type { Metadata } from "next";

import { GerenciadorChecklist } from "@/componentes/checklist/GerenciadorChecklist";
import type { ItemChecklist } from "@/lib/cliente/modelos";
import { buscarNaApi } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Checklist de inspeção" };

export default async function PaginaChecklist() {
  const itens = await buscarNaApi<ItemChecklist[]>("checklist/itens?somente_ativos=false");
  return <GerenciadorChecklist iniciais={itens} />;
}

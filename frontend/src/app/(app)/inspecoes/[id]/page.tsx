import type { Metadata } from "next";
import { notFound } from "next/navigation";

import { DetalheInspecao } from "@/componentes/inspecoes/DetalheInspecao";
import type { DetalheInspecao as Detalhe } from "@/lib/cliente/modelos";
import { buscarNaApiOpcional } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Inspeção" };

type Props = { params: Promise<{ id: string }> };

export default async function PaginaDetalheInspecao({ params }: Props) {
  const { id } = await params;
  const inspecao = await buscarNaApiOpcional<Detalhe>(`inspecoes/${encodeURIComponent(id)}`);
  if (!inspecao) {
    notFound();
  }
  return <DetalheInspecao inspecao={inspecao} />;
}

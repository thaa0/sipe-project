import type { Metadata } from "next";

import { DetalheExtintor } from "@/componentes/extintores/DetalheExtintor";
import type { Extintor } from "@/lib/cliente/modelos";
import { buscarNaApi } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Extintor" };

type Props = { params: Promise<{ id: string }> };

export default async function PaginaDetalheExtintor({ params }: Props) {
  const { id } = await params;
  return <DetalheExtintor inicial={await buscarNaApi<Extintor>(`extintores/${encodeURIComponent(id)}`)} />;
}

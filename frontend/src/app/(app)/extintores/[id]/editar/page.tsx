import type { Metadata } from "next";

import { EdicaoExtintor } from "@/componentes/extintores/EdicaoExtintor";
import type { Extintor } from "@/lib/cliente/modelos";
import { buscarNaApi } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Editar extintor" };

type Props = { params: Promise<{ id: string }> };

export default async function PaginaEditarExtintor({ params }: Props) {
  const { id } = await params;
  const extintor = await buscarNaApi<Extintor>(`extintores/${encodeURIComponent(id)}`);
  return <EdicaoExtintor extintor={extintor} />;
}

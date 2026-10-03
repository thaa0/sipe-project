import type { Metadata } from "next";
import { notFound } from "next/navigation";

import { HistoricoInspecoes } from "@/componentes/inspecoes/HistoricoInspecoes";
import type { HistoricoInspecoes as Historico } from "@/lib/cliente/modelos";
import { buscarNaApiOpcional, obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Histórico de inspeções" };

type Props = { params: Promise<{ idExtintor: string }>; searchParams: Promise<{ page?: string }> };

/** Histórico do extintor: o Gestor chega pelo detalhe do extintor; o Inspetor, pela leitura do QR. */
export default async function PaginaHistoricoInspecoes({ params, searchParams }: Props) {
  const { idExtintor } = await params;
  const pagina = Math.max(1, Number.parseInt((await searchParams).page ?? "1", 10) || 1);
  const [historico, usuario] = await Promise.all([
    buscarNaApiOpcional<Historico>(`extintores/${encodeURIComponent(idExtintor)}/inspecoes?page=${pagina}&size=20`),
    obterUsuarioLogado(),
  ]);
  if (!historico) {
    notFound();
  }
  const voltar =
    usuario.perfil === "gestor"
      ? { href: `/extintores/${historico.extintor.id_extintor}`, rotulo: historico.extintor.cod_extintor }
      : { href: "/inspecoes/escanear", rotulo: "Escanear" };
  return <HistoricoInspecoes historico={historico} voltar={voltar} />;
}

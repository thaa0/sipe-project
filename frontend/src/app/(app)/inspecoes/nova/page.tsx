import type { Metadata } from "next";

import { ContextoInspecao } from "@/componentes/inspecoes/ContextoInspecao";
import { ExtintorNaoAbriu } from "@/componentes/inspecoes/ExtintorNaoAbriu";
import { ehUuid, MENSAGEM_NAO_ENCONTRADO, MENSAGEM_QR_INVALIDO } from "@/lib/inspecao";
import type { ContextoInspecao as Contexto } from "@/lib/cliente/modelos";
import { buscarNaApiOpcional } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Nova inspeção" };

type Props = { searchParams: Promise<{ extintor?: string; cod?: string }> };

/** Formulário de inspeção aberto pelo QR (?extintor=<uuid>) ou pelo código digitado (?cod=). */
export default async function PaginaNovaInspecao({ searchParams }: Props) {
  const { extintor, cod } = await searchParams;
  if (extintor !== undefined && !ehUuid(extintor)) {
    return <ExtintorNaoAbriu mensagem={MENSAGEM_QR_INVALIDO} />;
  }
  const caminho = extintor
    ? `inspecao/extintor/${encodeURIComponent(extintor.trim())}`
    : cod?.trim()
      ? `inspecao/extintor?cod=${encodeURIComponent(cod.trim())}`
      : null;
  const contexto = caminho ? await buscarNaApiOpcional<Contexto>(caminho) : null;
  return contexto ? <ContextoInspecao contexto={contexto} /> : <ExtintorNaoAbriu mensagem={MENSAGEM_NAO_ENCONTRADO} />;
}

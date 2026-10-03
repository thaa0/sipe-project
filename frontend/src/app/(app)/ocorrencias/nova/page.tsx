import type { Metadata } from "next";
import { redirect } from "next/navigation";

import { ExtintorNaoAbriu } from "@/componentes/inspecoes/ExtintorNaoAbriu";
import { FormularioOcorrencia } from "@/componentes/ocorrencias/FormularioOcorrencia";
import { TituloPagina } from "@/componentes/TituloPagina";
import type { ContextoInspecao, Extintor } from "@/lib/cliente/modelos";
import { ehUuid, MENSAGEM_NAO_ENCONTRADO } from "@/lib/inspecao";
import { buscarNaApiOpcional, obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Nova ocorrência" };

type Props = { searchParams: Promise<{ extintor?: string }> };

type DadosExtintor = { id_extintor: string; cod_extintor: string; localizacao: string };

/**
 * Ocorrência sobre um extintor ativo (SIPE-26). O Gestor chega pelo detalhe do extintor; o Inspetor, pela leitura
 * do QR. Cada perfil consulta o extintor pelo endpoint que tem permissão de usar.
 */
export default async function PaginaNovaOcorrencia({ searchParams }: Props) {
  const { extintor: id } = await searchParams;
  const usuario = await obterUsuarioLogado();
  if (usuario.perfil === "admin") {
    redirect("/acesso-negado");
  }
  let extintor: DadosExtintor | null = null;
  if (id && ehUuid(id)) {
    const caminho = encodeURIComponent(id.trim());
    if (usuario.perfil === "gestor") {
      const encontrado = await buscarNaApiOpcional<Extintor>(`extintores/${caminho}`);
      extintor = encontrado?.ativo ? encontrado : null;
    } else {
      extintor = await buscarNaApiOpcional<ContextoInspecao>(`inspecao/extintor/${caminho}`);
    }
  }
  if (!extintor) {
    return <ExtintorNaoAbriu mensagem={MENSAGEM_NAO_ENCONTRADO} />;
  }
  const voltar =
    usuario.perfil === "gestor"
      ? { href: `/extintores/${extintor.id_extintor}`, rotulo: "Voltar ao extintor" }
      : { href: "/inspecoes/escanear", rotulo: "Escanear próximo extintor" };
  return (
    <>
      <TituloPagina titulo="Nova ocorrência" descricao="Uso emergencial, dano, extravio ou outro evento." />
      <FormularioOcorrencia
        extintor={{ id_extintor: extintor.id_extintor, cod_extintor: extintor.cod_extintor, localizacao: extintor.localizacao }}
        voltar={voltar}
      />
    </>
  );
}

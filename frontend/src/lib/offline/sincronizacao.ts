"use client";

import { useSyncExternalStore } from "react";

import {
  atualizarPendente,
  expirada,
  listarPendentes,
  removerPendente,
  rotuloIdentificador,
  type InspecaoPendente,
  type SyncStatus,
} from "./pendentes";

/** Disparado quando a fila muda, para contagens e listas se atualizarem. */
export const EVENTO_FILA = "sipe:fila-pendentes";

export const MENSAGEM_NAO_REGISTRADA = "Extintor não encontrado ou desativado; o Gestor foi avisado por e-mail.";

/** O que aconteceu com o envio de uma pendência. */
export type ResultadoEnvio =
  | { tipo: "registrada" }
  | { tipo: "nao_registrada"; motivo: string }
  | { tipo: "invalida"; mensagem: string } // 422: não adianta reenviar
  | { tipo: "indisponivel" } // 5xx/503: tenta de novo depois
  | { tipo: "sem_rede" }
  | { tipo: "sem_sessao" };

/**
 * Máquina de estados do sync_status (SIPE-24): pendente → enviando → sincronizado | erro; falha de rede, sessão ou
 * servidor volta a pendente (será reenviada).
 */
export function proximoStatus(resultado: ResultadoEnvio): SyncStatus {
  switch (resultado.tipo) {
    case "registrada":
    case "nao_registrada":
      return "sincronizado";
    case "invalida":
      return "erro";
    default:
      return "pendente";
  }
}

export type ResumoSincronizacao = {
  sincronizadas: number;
  naoRegistradas: string[];
  comErro: number;
  /** Parou antes do fim por falta de rede ou de sessão. */
  interrompida: "sem_rede" | "sem_sessao" | null;
};

/** Envia uma pendência ao BFF (POST /api/inspecoes/sincronizacao, multipart). */
export async function enviarPendente(pendente: InspecaoPendente): Promise<ResultadoEnvio> {
  const dados = {
    identificador_extintor: pendente.identificador_extintor,
    origem_identificador: pendente.origem_identificador,
    data_inspecao: pendente.data_inspecao,
    observacao_geral: pendente.observacao_geral,
    recarga_realizada_em: pendente.recarga_realizada_em,
    teste_hidrostatico_realizado_em: pendente.teste_hidrostatico_realizado_em,
    respostas: pendente.respostas,
  };
  const corpo = new FormData();
  corpo.append("dados", new Blob([JSON.stringify(dados)], { type: "application/json" }));
  if (pendente.foto_anexo) {
    corpo.append("foto", pendente.foto_anexo, "foto.jpg");
  }
  let resposta: Response;
  try {
    resposta = await fetch("/api/inspecoes/sincronizacao", {
      method: "POST",
      body: corpo,
      headers: { accept: "application/json" },
      cache: "no-store",
    });
  } catch {
    return { tipo: "sem_rede" };
  }
  // O BFF já renova o access token com o refresh; 401 aqui é sessão encerrada.
  if (resposta.status === 401 || resposta.status === 403) {
    return { tipo: "sem_sessao" };
  }
  const corpoResposta = await resposta.json().catch(() => null);
  if (resposta.status === 201) {
    return { tipo: "registrada" };
  }
  if (resposta.status === 200 && corpoResposta?.resultado === "nao_registrada") {
    return { tipo: "nao_registrada", motivo: corpoResposta.motivo };
  }
  if (resposta.status >= 400 && resposta.status < 500) {
    return { tipo: "invalida", mensagem: corpoResposta?.mensagem ?? "A inspeção foi recusada pelo sistema." };
  }
  return { tipo: "indisponivel" };
}

// Estado compartilhado entre a faixa do topo e a tela de pendentes.
type Estado = { sincronizando: boolean; resumo: ResumoSincronizacao | null };
let estado: Estado = { sincronizando: false, resumo: null };
const ouvintes = new Set<() => void>();
let emAndamento: Promise<ResumoSincronizacao> | null = null;

function definir(novo: Partial<Estado>) {
  estado = { ...estado, ...novo };
  ouvintes.forEach((ouvinte) => ouvinte());
}

export function useSincronizacao(): Estado {
  return useSyncExternalStore(
    (ouvinte) => {
      ouvintes.add(ouvinte);
      return () => ouvintes.delete(ouvinte);
    },
    () => estado,
    () => estado,
  );
}

export function dispensarResumo() {
  definir({ resumo: null });
}

/**
 * Envia as pendências uma a uma, em ordem de data da inspeção. Chamadas simultâneas (evento online, abertura do app,
 * botão) compartilham a mesma execução. As com erro de validação ficam visíveis e não são reenviadas.
 */
export function sincronizarPendentes(enviar = enviarPendente): Promise<ResumoSincronizacao> {
  emAndamento ??= executar(enviar).finally(() => {
    emAndamento = null;
  });
  return emAndamento;
}

async function executar(enviar: (p: InspecaoPendente) => Promise<ResultadoEnvio>): Promise<ResumoSincronizacao> {
  const resumo: ResumoSincronizacao = { sincronizadas: 0, naoRegistradas: [], comErro: 0, interrompida: null };
  // "enviando" que ficou para trás (app fechado no meio) volta à fila. Passou de 24 h: não envia (será apagada).
  const fila = (await listarPendentes()).filter(
    (p) => (p.sync_status === "pendente" || p.sync_status === "enviando") && !expirada(p),
  );
  if (fila.length === 0) {
    return resumo;
  }
  definir({ sincronizando: true });
  try {
    for (const pendente of fila) {
      const id = pendente.id_local!;
      await atualizarPendente(id, { sync_status: "enviando" });
      const resultado = await enviar(pendente);
      const status = proximoStatus(resultado);
      if (status === "sincronizado") {
        await atualizarPendente(id, { sync_status: "sincronizado", erro_msg: null });
        await removerPendente(id);
        if (resultado.tipo === "registrada") {
          resumo.sincronizadas++;
        } else {
          resumo.naoRegistradas.push(rotuloIdentificador(pendente.origem_identificador, pendente.identificador_extintor));
        }
      } else if (status === "erro") {
        await atualizarPendente(id, { sync_status: "erro", erro_msg: (resultado as { mensagem: string }).mensagem });
        resumo.comErro++;
      } else {
        await atualizarPendente(id, { sync_status: "pendente" });
        if (resultado.tipo === "sem_rede" || resultado.tipo === "sem_sessao") {
          resumo.interrompida = resultado.tipo;
          break;
        }
      }
    }
  } finally {
    window.dispatchEvent(new Event(EVENTO_FILA));
    const houveAlgo = resumo.sincronizadas + resumo.naoRegistradas.length + resumo.comErro > 0 || resumo.interrompida;
    definir({ sincronizando: false, resumo: houveAlgo ? resumo : estado.resumo });
  }
  return resumo;
}

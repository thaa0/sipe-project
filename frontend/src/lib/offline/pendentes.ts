import type { StatusItem } from "@/lib/cliente/modelos";

import { operar, STORE_PENDENTES } from "./banco";

/** Limite offline (Fonte §3.4): pendência não sincronizada em 24 h é apagada do aparelho. */
export const LIMITE_OFFLINE_MS = 24 * 60 * 60 * 1000;

export type OrigemIdentificador = "qr_id" | "cod_manual";
export type SyncStatus = "pendente" | "enviando" | "sincronizado" | "erro";

/** Registro da store Inspecao_Pendente, com os campos da Fonte §8. */
export type InspecaoPendente = {
  id_local?: number;
  identificador_extintor: string;
  origem_identificador: OrigemIdentificador;
  data_inspecao: string;
  respostas: { item_checklist_id: string; status: StatusItem; observacao: string | null }[];
  observacao_geral: string | null;
  foto_anexo: Blob | null;
  recarga_realizada_em: string | null;
  teste_hidrostatico_realizado_em: string | null;
  sync_status: SyncStatus;
  erro_msg: string | null;
  criado_em: string;
};

export type NovaPendente = Omit<InspecaoPendente, "id_local" | "sync_status" | "erro_msg" | "criado_em">;

/** Como mostrar o extintor de uma pendência: o código digitado, ou o início do UUID lido no QR. */
export function rotuloIdentificador(origem: OrigemIdentificador, identificador: string): string {
  return origem === "cod_manual" ? identificador : `QR ${identificador.slice(0, 8)}…`;
}

export async function salvarPendente(dados: NovaPendente, agora = new Date()): Promise<InspecaoPendente> {
  const registro: InspecaoPendente = {
    ...dados,
    sync_status: "pendente",
    erro_msg: null,
    criado_em: agora.toISOString(),
  };
  const id = await operar(STORE_PENDENTES, "readwrite", (s) => s.add(registro));
  return { ...registro, id_local: id as number };
}

/** Em ordem de data da inspeção (a ordem de envio da SIPE-24). */
export async function listarPendentes(): Promise<InspecaoPendente[]> {
  const todas = await operar<InspecaoPendente[]>(STORE_PENDENTES, "readonly", (s) => s.getAll());
  return todas.sort((a, b) => Date.parse(a.data_inspecao) - Date.parse(b.data_inspecao));
}

export async function atualizarPendente(id: number, mudancas: Partial<InspecaoPendente>): Promise<void> {
  const atual = await operar<InspecaoPendente | undefined>(STORE_PENDENTES, "readonly", (s) => s.get(id));
  if (atual) {
    await operar(STORE_PENDENTES, "readwrite", (s) => s.put({ ...atual, ...mudancas, id_local: id }));
  }
}

export async function removerPendente(id: number): Promise<void> {
  await operar(STORE_PENDENTES, "readwrite", (s) => s.delete(id));
}

export function expirada(pendente: InspecaoPendente, agora = new Date()): boolean {
  return agora.getTime() - Date.parse(pendente.criado_em) > LIMITE_OFFLINE_MS;
}

/** Tempo que ainda resta para sincronizar (0 quando já expirou). */
export function tempoRestanteMs(pendente: InspecaoPendente, agora = new Date()): number {
  return Math.max(0, Date.parse(pendente.criado_em) + LIMITE_OFFLINE_MS - agora.getTime());
}

/** Ex.: "23 h 10 min", "45 min", "menos de 1 min". */
export function formatarTempoRestante(ms: number): string {
  const minutos = Math.floor(ms / 60_000);
  if (minutos < 1) return "menos de 1 min";
  const horas = Math.floor(minutos / 60);
  const resto = minutos % 60;
  return horas === 0 ? `${resto} min` : resto === 0 ? `${horas} h` : `${horas} h ${resto} min`;
}

/** Apaga as pendências com mais de 24 h. Devolve quantas foram apagadas. */
export async function removerExpiradas(agora = new Date()): Promise<number> {
  const expiradas = (await listarPendentes()).filter((p) => p.sync_status !== "sincronizado" && expirada(p, agora));
  for (const pendente of expiradas) {
    await removerPendente(pendente.id_local!);
  }
  return expiradas.length;
}

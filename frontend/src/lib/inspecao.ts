import type { StatusItem } from "./cliente/modelos";

/**
 * Regras da inspeção no app: o QR da etiqueta guarda só o UUID do extintor.
 */
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

export function ehUuid(texto: string): boolean {
  return UUID.test(texto.trim());
}

/** Destino do formulário a partir do conteúdo lido no QR; null quando o QR não é de um extintor do SIPE. */
export function destinoDoQr(conteudo: string): string | null {
  return ehUuid(conteudo) ? `/inspecoes/nova?extintor=${conteudo.trim().toLowerCase()}` : null;
}

/** Destino do formulário a partir do código digitado; null quando vazio. */
export function destinoDoCodigo(codigo: string): string | null {
  const limpo = codigo.trim();
  return limpo ? `/inspecoes/nova?cod=${encodeURIComponent(limpo)}` : null;
}

export const MENSAGEM_QR_INVALIDO = "QR inválido: este código não é de um extintor do SIPE.";
export const MENSAGEM_NAO_ENCONTRADO = "Extintor não encontrado ou desativado.";

export type Resposta = { status: StatusItem | null; observacao: string };

/** Itens do checklist ainda sem resposta (o envio fica bloqueado até responder todos). */
export function itensSemResposta(ids: string[], respostas: Record<string, Resposta>): string[] {
  return ids.filter((id) => !respostas[id]?.status);
}

/** Data e hora do aparelho em ISO-8601 com o fuso local (ex.: 2026-10-03T14:30:00-03:00). */
export function agoraComFuso(data = new Date()): string {
  const dois = (n: number) => String(Math.abs(n)).padStart(2, "0");
  const minutos = -data.getTimezoneOffset();
  const fuso = `${minutos >= 0 ? "+" : "-"}${dois(Math.trunc(minutos / 60))}:${dois(minutos % 60)}`;
  return (
    `${data.getFullYear()}-${dois(data.getMonth() + 1)}-${dois(data.getDate())}` +
    `T${dois(data.getHours())}:${dois(data.getMinutes())}:${dois(data.getSeconds())}${fuso}`
  );
}

/** Data de hoje no aparelho (AAAA-MM-DD), para os campos de recarga e teste. */
export function hojeLocal(data = new Date()): string {
  return agoraComFuso(data).slice(0, 10);
}

/**
 * Regras do início da inspeção: o QR da etiqueta guarda só o UUID do extintor.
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

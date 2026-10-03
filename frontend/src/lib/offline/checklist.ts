import type { ContextoInspecao } from "@/lib/cliente/modelos";

import { operar, STORE_CHECKLIST } from "./banco";

export type ItemEmCache = ContextoInspecao["checklist"][number];
export type ChecklistEmCache = { itens: ItemEmCache[]; atualizado_em: string };

const CHAVE = "ativo";

/** Guarda o checklist ativo baixado online; o formulário offline usa esta cópia. */
export async function guardarChecklist(itens: ItemEmCache[], agora = new Date()): Promise<void> {
  await operar(STORE_CHECKLIST, "readwrite", (s) =>
    s.put({ chave: CHAVE, itens: [...itens].sort((a, b) => a.ordem - b.ordem), atualizado_em: agora.toISOString() }),
  );
}

/** null quando o app nunca foi aberto online neste aparelho. */
export async function lerChecklist(): Promise<ChecklistEmCache | null> {
  const registro = await operar<(ChecklistEmCache & { chave: string }) | undefined>(STORE_CHECKLIST, "readonly", (s) =>
    s.get(CHAVE),
  );
  return registro ? { itens: registro.itens, atualizado_em: registro.atualizado_em } : null;
}

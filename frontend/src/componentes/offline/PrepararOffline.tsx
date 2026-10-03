"use client";

import { useEffect } from "react";

import type { ContextoInspecao } from "@/lib/cliente/modelos";
import { guardarChecklist } from "@/lib/offline/checklist";
import { guardarPaginasOffline } from "@/lib/offline/paginas";

/**
 * Online, deixa o aparelho pronto para inspecionar sem internet (SIPE-23): baixa o checklist ativo para o
 * IndexedDB e guarda as páginas offline. Falhas são silenciosas; a tela offline avisa se faltar o checklist.
 */
export function PrepararOffline() {
  useEffect(() => {
    if (!navigator.onLine) {
      return;
    }
    fetch("/api/checklist/itens?somente_ativos=true", { headers: { accept: "application/json" }, cache: "no-store" })
      .then((resposta) => (resposta.ok ? resposta.json() : Promise.reject(resposta.status)))
      .then((itens: ContextoInspecao["checklist"]) =>
        guardarChecklist(itens.map(({ id_item_checklist, descricao, ordem }) => ({ id_item_checklist, descricao, ordem }))),
      )
      .catch(() => undefined);
    guardarPaginasOffline().catch(() => undefined);
  }, []);
  return null;
}

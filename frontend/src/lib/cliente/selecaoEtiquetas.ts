"use client";

import { useCallback, useEffect, useState } from "react";

/** Extintores escolhidos para gerar etiquetas: id → código. Guardado na sessão para valer entre páginas. */
export type Selecao = Record<string, string>;

const CHAVE = "sipe:selecao-etiquetas";

function ler(): Selecao {
  try {
    return JSON.parse(sessionStorage.getItem(CHAVE) ?? "{}") as Selecao;
  } catch {
    return {};
  }
}

function gravar(selecao: Selecao) {
  try {
    sessionStorage.setItem(CHAVE, JSON.stringify(selecao));
  } catch {
    // Sem sessionStorage (modo privado, por exemplo) a seleção vale só para a página atual.
  }
}

export function useSelecaoEtiquetas() {
  const [selecao, setSelecao] = useState<Selecao>({});

  useEffect(() => {
    // Lido depois da montagem: no servidor não há sessionStorage.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setSelecao(ler());
  }, []);

  const atualizar = useCallback((nova: Selecao) => {
    setSelecao(nova);
    gravar(nova);
  }, []);

  return {
    selecao,
    quantidade: Object.keys(selecao).length,
    alternar: (id: string, codigo: string) => {
      const nova = { ...selecao };
      if (nova[id]) delete nova[id];
      else nova[id] = codigo;
      atualizar(nova);
    },
    definirVarios: (itens: { id: string; codigo: string }[], marcado: boolean) => {
      const nova = { ...selecao };
      for (const { id, codigo } of itens) {
        if (marcado) nova[id] = codigo;
        else delete nova[id];
      }
      atualizar(nova);
    },
    limpar: () => atualizar({}),
  };
}

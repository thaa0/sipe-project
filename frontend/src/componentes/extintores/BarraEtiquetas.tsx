"use client";

import { useState } from "react";

import { baixarArquivo, ErroApi, salvarArquivo } from "@/lib/cliente/api";

import estilos from "./ListaExtintores.module.css";

type Props = { ids: string[]; aoLimpar: () => void };

/** Barra fixa da seleção: quantos extintores, limpar e gerar o PDF de etiquetas (SIPE-19). */
export function BarraEtiquetas({ ids, aoLimpar }: Props) {
  const [gerando, setGerando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  async function gerar() {
    setGerando(true);
    setErro(null);
    try {
      salvarArquivo(await baixarArquivo("extintores/etiquetas", { ids }), "etiquetas-extintores.pdf");
    } catch (e) {
      setErro(e instanceof ErroApi ? e.message : "Não foi possível gerar as etiquetas.");
    } finally {
      setGerando(false);
    }
  }

  return (
    <div className={estilos.barraSelecao} role="region" aria-label="Etiquetas">
      {erro && (
        <p role="alert" className="aviso aviso-erro" style={{ margin: 0, width: "100%" }}>
          {erro}
        </p>
      )}
      <span aria-live="polite">
        {ids.length === 1 ? "1 selecionado" : `${ids.length} selecionados`}
      </span>
      <button type="button" className="botao botao-secundario" onClick={aoLimpar} disabled={ids.length === 0}>
        Limpar
      </button>
      <button type="button" className="botao botao-primario" onClick={gerar} disabled={ids.length === 0 || gerando}>
        {gerando ? "Gerando PDF…" : "Gerar etiquetas"}
      </button>
    </div>
  );
}

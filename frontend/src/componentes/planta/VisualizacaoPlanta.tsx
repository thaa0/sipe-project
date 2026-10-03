"use client";

import { useState } from "react";

import type { MetadadosPlanta } from "@/lib/cliente/modelos";

import { TituloPagina } from "../TituloPagina";
import estilos from "./Planta.module.css";
import { Posicionamento } from "./Posicionamento";

type Modo = "visualizar" | "posicionar";

/** Planta para o Gestor: visualizar (SIPE-18) e posicionar extintores (SIPE-17). */
export function VisualizacaoPlanta({ metadados }: { metadados: MetadadosPlanta | null }) {
  const [modo, setModo] = useState<Modo>("visualizar");

  if (!metadados) {
    return (
      <>
        <TituloPagina titulo="Planta baixa" />
        <p className={`cartao ${estilos.vazio}`}>O Administrador ainda não enviou a planta baixa do campus.</p>
      </>
    );
  }

  const urlImagem = `/api/planta-baixa?v=${encodeURIComponent(metadados.atualizado_em)}`;
  return (
    <>
      <TituloPagina titulo="Planta baixa" />
      <div role="tablist" aria-label="Modo da planta" className={estilos.abas}>
        {(["visualizar", "posicionar"] as const).map((opcao) => (
          <button
            key={opcao}
            type="button"
            role="tab"
            aria-selected={modo === opcao}
            onClick={() => setModo(opcao)}
          >
            {opcao === "visualizar" ? "Visualizar" : "Posicionar"}
          </button>
        ))}
      </div>
      {modo === "posicionar" ? (
        <Posicionamento urlImagem={urlImagem} />
      ) : (
        <div className={`cartao ${estilos.quadro}`}>
          {/* eslint-disable-next-line @next/next/no-img-element -- imagem da API via BFF, com sessão */}
          <img src={urlImagem} alt="Planta baixa do campus" className={estilos.imagem} />
        </div>
      )}
    </>
  );
}

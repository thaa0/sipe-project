"use client";

import Link from "next/link";

import type { Extintor, MetadadosPlanta } from "@/lib/cliente/modelos";

import { TituloPagina } from "../TituloPagina";
import { MapaPlanta } from "./MapaPlanta";
import estilos from "./Planta.module.css";

function acoesDoInspetor(extintor: Extintor) {
  return (
    <div className={estilos.acoesInspetor}>
      <Link href={`/inspecoes/nova?extintor=${extintor.id_extintor}`} className="botao botao-primario botao-bloco">
        Inspecionar este extintor
      </Link>
      <Link href={`/inspecoes/historico/${extintor.id_extintor}`} className="botao botao-secundario botao-bloco">
        Ver inspeções anteriores
      </Link>
    </div>
  );
}

/**
 * Planta para o Inspetor (SIPE-31): acha o extintor no mapa, vê o resumo e abre a inspeção por ali, como
 * alternativa à leitura do QR. Somente leitura (posicionar é do Gestor).
 */
export function PlantaInspetor({ metadados }: { metadados: MetadadosPlanta | null }) {
  return (
    <>
      <TituloPagina titulo="Planta baixa" descricao="Toque num extintor para ver o resumo e inspecioná-lo." />
      {metadados ? (
        <MapaPlanta
          urlImagem={`/api/planta-baixa?v=${encodeURIComponent(metadados.atualizado_em)}`}
          acoes={acoesDoInspetor}
          mensagemSemExtintores="Nenhum extintor marcado na planta ainda. Use Escanear para abrir a inspeção pelo QR."
        />
      ) : (
        <p className={`cartao ${estilos.vazio}`}>O Administrador ainda não enviou a planta baixa do campus.</p>
      )}
    </>
  );
}

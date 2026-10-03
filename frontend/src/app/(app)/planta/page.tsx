import type { Metadata } from "next";

import { EnvioPlanta } from "@/componentes/planta/EnvioPlanta";
import { PlantaInspetor } from "@/componentes/planta/PlantaInspetor";
import { VisualizacaoPlanta } from "@/componentes/planta/VisualizacaoPlanta";
import type { MetadadosPlanta } from "@/lib/cliente/modelos";
import { buscarNaApiOpcional, obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Planta baixa" };

/**
 * Admin envia a planta (SIPE-16); Gestor visualiza e posiciona os extintores (SIPE-17/18); Inspetor visualiza e abre
 * a inspeção pelo mapa (SIPE-31).
 */
export default async function PaginaPlanta() {
  const [usuario, metadados] = await Promise.all([
    obterUsuarioLogado(),
    buscarNaApiOpcional<MetadadosPlanta>("planta-baixa/metadados"),
  ]);
  if (usuario.perfil === "admin") {
    return <EnvioPlanta inicial={metadados} />;
  }
  return usuario.perfil === "inspetor" ? (
    <PlantaInspetor metadados={metadados} />
  ) : (
    <VisualizacaoPlanta metadados={metadados} />
  );
}

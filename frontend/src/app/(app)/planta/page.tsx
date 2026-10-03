import type { Metadata } from "next";

import { EnvioPlanta } from "@/componentes/planta/EnvioPlanta";
import { VisualizacaoPlanta } from "@/componentes/planta/VisualizacaoPlanta";
import type { MetadadosPlanta } from "@/lib/cliente/modelos";
import { buscarNaApiOpcional, obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Planta baixa" };

/** Admin envia a planta (SIPE-16); Gestor visualiza e posiciona os extintores (SIPE-17/18). */
export default async function PaginaPlanta() {
  const [usuario, metadados] = await Promise.all([
    obterUsuarioLogado(),
    buscarNaApiOpcional<MetadadosPlanta>("planta-baixa/metadados"),
  ]);
  return usuario.perfil === "admin" ? (
    <EnvioPlanta inicial={metadados} />
  ) : (
    <VisualizacaoPlanta metadados={metadados} />
  );
}

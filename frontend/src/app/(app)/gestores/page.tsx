import type { Metadata } from "next";

import { PainelUsuarios } from "@/componentes/usuarios/PainelUsuarios";
import type { Usuario } from "@/lib/cliente/modelos";
import { buscarNaApi, obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Gestores" };

export default async function PaginaGestores() {
  const [usuarios, logado] = await Promise.all([buscarNaApi<Usuario[]>("gestores"), obterUsuarioLogado()]);
  return <PainelUsuarios recurso="gestores" iniciais={usuarios} idUsuarioLogado={logado.id_usuario} />;
}

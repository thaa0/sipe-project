import type { Metadata } from "next";

import { PainelUsuarios } from "@/componentes/usuarios/PainelUsuarios";
import type { Usuario } from "@/lib/cliente/modelos";
import { buscarNaApi, obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Inspetores" };

export default async function PaginaInspetores() {
  const [usuarios, logado] = await Promise.all([buscarNaApi<Usuario[]>("inspetores"), obterUsuarioLogado()]);
  return <PainelUsuarios recurso="inspetores" iniciais={usuarios} idUsuarioLogado={logado.id_usuario} />;
}

import type { Metadata } from "next";

import { FormularioConfiguracao } from "@/componentes/FormularioConfiguracao";
import { TituloPagina } from "@/componentes/TituloPagina";
import type { Configuracao } from "@/lib/cliente/modelos";
import { buscarNaApi } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Configurações da instância" };

export default async function PaginaConfiguracoes() {
  const configuracao = await buscarNaApi<Configuracao>("configuracao");
  return (
    <>
      <TituloPagina titulo="Configurações da instância" descricao="Parâmetros que valem para todo o campus." />
      <FormularioConfiguracao inicial={configuracao} />
    </>
  );
}

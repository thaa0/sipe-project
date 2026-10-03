import type { Metadata } from "next";

import { RegrasVencimento } from "@/componentes/RegrasVencimento";
import { TituloPagina } from "@/componentes/TituloPagina";
import type { RegraVencimento } from "@/lib/cliente/modelos";
import { buscarNaApi, obterUsuarioLogado } from "@/lib/servidor/usuario-logado";

export const metadata: Metadata = { title: "Regras de vencimento" };

export default async function PaginaRegrasVencimento() {
  const [regras, usuario] = await Promise.all([
    buscarNaApi<RegraVencimento[]>("regras-vencimento"),
    obterUsuarioLogado(),
  ]);
  const podeEditar = usuario.perfil === "admin";
  return (
    <>
      <TituloPagina
        titulo="Regras de vencimento"
        descricao={
          podeEditar
            ? "Prazos em meses, por tipo de agente. Valem para os próximos cálculos de vencimento."
            : "Prazos em meses, por tipo de agente. Apenas o Administrador pode alterá-los."
        }
      />
      <RegrasVencimento iniciais={regras} podeEditar={podeEditar} />
    </>
  );
}

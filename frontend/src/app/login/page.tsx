import type { Metadata } from "next";

import { FormularioLogin } from "@/componentes/FormularioLogin";
import { IconeExtintor } from "@/componentes/Icones";

import estilos from "./login.module.css";

export const metadata: Metadata = { title: "Entrar" };

type Props = { searchParams: Promise<{ destino?: string }> };

export default async function PaginaLogin({ searchParams }: Props) {
  const { destino } = await searchParams;
  return (
    <main className={estilos.pagina}>
      <section className={estilos.marca}>
        <span className={estilos.logo}>
          <IconeExtintor width={40} height={40} />
        </span>
        <h1>SIPE</h1>
        <p>Sistema de Inspeção Preventiva de Extintores</p>
        <span className={estilos.instituicao}>
          Instituto Federal de Educação, Ciência e Tecnologia da Bahia
        </span>
      </section>
      <div className={estilos.lado}>
        <section className={`cartao ${estilos.cartao}`}>
          <div className={estilos.cartaoTitulo}>
            <h2>Entrar</h2>
            <p>Use o e-mail institucional e a senha cadastrada.</p>
          </div>
          <FormularioLogin destino={destinoSeguro(destino)} />
        </section>
        <footer className={estilos.rodape}>Instituto Federal de Educação, Ciência e Tecnologia da Bahia</footer>
      </div>
    </main>
  );
}

/** Aceita só caminhos internos, para o login não virar redirecionamento aberto. */
function destinoSeguro(destino: string | undefined): string {
  return destino && destino.startsWith("/") && !destino.startsWith("//") ? destino : "/";
}

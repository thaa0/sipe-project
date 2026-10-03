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
          <IconeExtintor width={44} height={44} />
        </span>
        <h1>SIPE</h1>
        <p>Inspeção Preventiva de Extintores</p>
        <span className={estilos.instituicao} aria-hidden="true">
          IFBA
        </span>
      </section>
      <div className={estilos.lado}>
        <section className={`cartao ${estilos.cartao}`}>
          <h2>Entrar</h2>
          <FormularioLogin destino={destinoSeguro(destino)} />
        </section>
        <footer className={estilos.rodape}>IFBA</footer>
      </div>
    </main>
  );
}

/** Aceita só caminhos internos, para o login não virar redirecionamento aberto. */
function destinoSeguro(destino: string | undefined): string {
  return destino && destino.startsWith("/") && !destino.startsWith("//") ? destino : "/";
}

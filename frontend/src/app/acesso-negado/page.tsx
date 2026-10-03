import type { Metadata } from "next";
import Link from "next/link";

import { IconeCadeado } from "@/componentes/Icones";

import estilos from "../pagina-simples.module.css";

export const metadata: Metadata = { title: "Acesso negado" };

export default function PaginaAcessoNegado() {
  return (
    <main className={estilos.pagina}>
      <div className={`cartao ${estilos.cartao}`}>
        <span className={estilos.icone}>
          <IconeCadeado width={32} height={32} />
        </span>
        <h1>Acesso negado</h1>
        <p>Seu perfil não tem permissão para abrir esta página.</p>
        <Link href="/" className="botao botao-primario botao-bloco">
          Voltar ao início
        </Link>
      </div>
    </main>
  );
}

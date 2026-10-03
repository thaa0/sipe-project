import type { Metadata } from "next";

import { IconeExtintor } from "@/componentes/Icones";

import estilos from "../pagina-simples.module.css";

export const metadata: Metadata = { title: "Sem conexão" };

export default function PaginaOffline() {
  return (
    <main className={estilos.pagina}>
      <div className={`cartao ${estilos.cartao}`}>
        <span className={estilos.icone}>
          <IconeExtintor width={32} height={32} />
        </span>
        <h1>Sem conexão</h1>
        <p>Não foi possível carregar esta página. Verifique sua internet e tente novamente.</p>
        <p>Sem conexão, só as inspeções funcionam (ocorrências e as demais telas precisam de internet).</p>
        {/* Navegação completa de propósito: sem rede, quem responde é o service worker (Link tentaria a API do Next). */}
        {/* eslint-disable-next-line @next/next/no-html-link-for-pages */}
        <a href="/inspecoes/offline" className="botao botao-primario">
          Inspecionar sem internet
        </a>
      </div>
    </main>
  );
}

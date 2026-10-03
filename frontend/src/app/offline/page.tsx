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
      </div>
    </main>
  );
}

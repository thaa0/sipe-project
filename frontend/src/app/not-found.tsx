import Link from "next/link";

import { IconePlanta } from "@/componentes/Icones";

import estilos from "./pagina-simples.module.css";

export default function NaoEncontrado() {
  return (
    <main className={estilos.pagina}>
      <div className={`cartao ${estilos.cartao}`}>
        <span className={estilos.icone}>
          <IconePlanta width={32} height={32} />
        </span>
        <h1>Página não encontrada</h1>
        <p>O endereço que você abriu não existe.</p>
        <Link href="/" className="botao botao-primario botao-bloco">
          Voltar ao início
        </Link>
      </div>
    </main>
  );
}

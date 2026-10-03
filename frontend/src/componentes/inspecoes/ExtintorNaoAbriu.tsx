import Link from "next/link";

import { TituloPagina } from "@/componentes/TituloPagina";

/** QR inválido ou extintor inexistente/desativado: explica e volta para a leitura. */
export function ExtintorNaoAbriu({ mensagem }: { mensagem: string }) {
  return (
    <div className="pilha formulario-estreito">
      <TituloPagina titulo="Nova inspeção" />
      <p className="aviso aviso-erro" role="alert">
        {mensagem}
      </p>
      <Link href="/inspecoes/escanear" className="botao botao-primario">
        Escanear de novo
      </Link>
    </div>
  );
}

import type { Metadata } from "next";

import { LeitorQr } from "@/componentes/inspecoes/LeitorQr";
import { TituloPagina } from "@/componentes/TituloPagina";

export const metadata: Metadata = { title: "Escanear" };

export default function PaginaEscanear() {
  return (
    <>
      <TituloPagina titulo="Escanear" descricao="Leia o QR code da etiqueta para abrir a inspeção do extintor." />
      <LeitorQr />
    </>
  );
}

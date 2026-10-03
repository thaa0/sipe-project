import type { Metadata } from "next";

import Link from "next/link";

import { LeitorQr } from "@/componentes/inspecoes/LeitorQr";
import { PrepararOffline } from "@/componentes/offline/PrepararOffline";
import { TituloPagina } from "@/componentes/TituloPagina";

import estilos from "./escanear.module.css";

export const metadata: Metadata = { title: "Escanear" };

export default function PaginaEscanear() {
  return (
    <>
      <TituloPagina titulo="Escanear" descricao="Leia o QR code da etiqueta para abrir a inspeção do extintor." />
      <PrepararOffline />
      <LeitorQr />
      <div className={estilos.alternativas}>
        <p className="texto-auxiliar">
          Prefere achar pelo mapa? <Link href="/planta">Escolher na planta</Link>
        </p>
        <p className="texto-auxiliar">
          Sem sinal no local? <Link href="/inspecoes/offline">Inspecionar sem internet</Link>
        </p>
      </div>
    </>
  );
}

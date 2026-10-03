import type { MetadadosPlanta } from "@/lib/cliente/modelos";

import { TituloPagina } from "../TituloPagina";
import estilos from "./Planta.module.css";

/** Planta para o Gestor (SIPE-16). Marcadores e posicionamento entram nas SIPE-17/18. */
export function VisualizacaoPlanta({ metadados }: { metadados: MetadadosPlanta | null }) {
  return (
    <>
      <TituloPagina titulo="Planta baixa" />
      {metadados ? (
        <div className={`cartao ${estilos.quadro}`}>
          {/* eslint-disable-next-line @next/next/no-img-element -- imagem da API via BFF, com sessão */}
          <img
            src={`/api/planta-baixa?v=${encodeURIComponent(metadados.atualizado_em)}`}
            alt="Planta baixa do campus"
            className={estilos.imagem}
          />
        </div>
      ) : (
        <p className={`cartao ${estilos.vazio}`}>O Administrador ainda não enviou a planta baixa do campus.</p>
      )}
    </>
  );
}

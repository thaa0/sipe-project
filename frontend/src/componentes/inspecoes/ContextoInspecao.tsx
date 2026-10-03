import Link from "next/link";

import { NOME_TIPO_AGENTE, type ContextoInspecao as Contexto } from "@/lib/cliente/modelos";

import estilos from "./ContextoInspecao.module.css";
import { FormularioInspecao } from "./FormularioInspecao";
import { MarcarPontoNaPlanta } from "./MarcarPontoNaPlanta";

/** Tela da inspeção: qual extintor está sendo inspecionado e o formulário do checklist (SIPE-21). */
export function ContextoInspecao({ contexto }: { contexto: Contexto }) {
  return (
    <div className={estilos.contexto}>
      <div className={estilos.navegacao}>
        <Link href="/inspecoes/escanear" className="link-voltar">
          Escanear outro
        </Link>
        <div className={estilos.atalhos}>
          <Link href={`/inspecoes/historico/${contexto.id_extintor}`} className={estilos.historico}>
            Ver inspeções anteriores
          </Link>
          <Link href={`/ocorrencias/nova?extintor=${contexto.id_extintor}`} className={estilos.historico}>
            Registrar ocorrência
          </Link>
        </div>
      </div>

      <header className={`cartao ${estilos.extintor}`}>
        <p className={estilos.rotulo}>Inspeção do extintor</p>
        <h1>{contexto.cod_extintor}</h1>
        <dl className={estilos.dados}>
          <div>
            <dt>Tipo</dt>
            <dd>{NOME_TIPO_AGENTE[contexto.tipo_agente]}</dd>
          </div>
          <div>
            <dt>Capacidade</dt>
            <dd>{contexto.capacidade}</dd>
          </div>
          <div className={estilos.local}>
            <dt>Localização</dt>
            <dd>{contexto.localizacao}</dd>
          </div>
        </dl>
      </header>

      {!contexto.posicionado && (
        <MarcarPontoNaPlanta idExtintor={contexto.id_extintor} codExtintor={contexto.cod_extintor} />
      )}

      <FormularioInspecao contexto={contexto} />
    </div>
  );
}

import Link from "next/link";

import { NOME_TIPO_AGENTE, type ContextoInspecao as Contexto } from "@/lib/cliente/modelos";

import estilos from "./ContextoInspecao.module.css";

/** Cabeçalho da inspeção: qual extintor está sendo inspecionado e o que verificar nele. */
export function ContextoInspecao({ contexto }: { contexto: Contexto }) {
  return (
    <div className={estilos.contexto}>
      <Link href="/inspecoes/escanear" className="link-voltar">
        Escanear outro
      </Link>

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

      <section className="cartao" aria-labelledby="titulo-checklist">
        <h2 id="titulo-checklist" className={estilos.subtitulo}>
          Checklist
        </h2>
        {contexto.checklist.length > 0 ? (
          <ol className={estilos.itens}>
            {contexto.checklist.map((item) => (
              <li key={item.id_item_checklist}>{item.descricao}</li>
            ))}
          </ol>
        ) : (
          <p className="texto-auxiliar">Nenhum item ativo no checklist. Fale com o Gestor.</p>
        )}
      </section>
    </div>
  );
}

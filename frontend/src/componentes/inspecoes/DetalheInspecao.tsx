import Link from "next/link";

import type { DetalheInspecao as Detalhe } from "@/lib/cliente/modelos";
import { formatarDataHora, formatarDataSimples } from "@/lib/formatacao";

import estilos from "./DetalheInspecao.module.css";
import { SeloStatusInspecao } from "./SeloStatusInspecao";
import { SeloStatusItem } from "./SeloStatusItem";

/**
 * Inspeção registrada (SIPE-22), somente leitura: itens com o texto da época, observações, recarga/teste e foto.
 */
export function DetalheInspecao({ inspecao }: { inspecao: Detalhe }) {
  return (
    <article className={estilos.detalhe}>
      <Link href={`/inspecoes/historico/${inspecao.extintor.id_extintor}`} className="link-voltar">
        Inspeções do {inspecao.extintor.cod_extintor}
      </Link>

      <header className={`cartao ${estilos.cabecalho}`}>
        <p className={estilos.rotulo}>Inspeção do extintor {inspecao.extintor.cod_extintor}</p>
        <h1>{formatarDataHora(inspecao.data_inspecao)}</h1>
        <p className={estilos.resultado}>
          Resultado: <SeloStatusInspecao status={inspecao.status_geral} />
        </p>
        <dl className={estilos.dados}>
          <div>
            <dt>Inspetor</dt>
            <dd>{inspecao.inspetor.nome}</dd>
          </div>
          <div>
            <dt>Recarga realizada</dt>
            <dd>{inspecao.recarga_realizada_em ? formatarDataSimples(inspecao.recarga_realizada_em) : "Não"}</dd>
          </div>
          <div>
            <dt>Teste hidrostático realizado</dt>
            <dd>
              {inspecao.teste_hidrostatico_realizado_em
                ? formatarDataSimples(inspecao.teste_hidrostatico_realizado_em)
                : "Não"}
            </dd>
          </div>
        </dl>
      </header>

      <section className="cartao" aria-labelledby="titulo-itens">
        <h2 id="titulo-itens" className={estilos.subtitulo}>
          Checklist
        </h2>
        <ol className={estilos.itens}>
          {inspecao.itens.map((item) => (
            <li key={item.id_item_checklist} className={estilos.item}>
              <span className={estilos.descricao}>{item.descricao_item}</span>
              <SeloStatusItem status={item.status} />
              {item.observacao && <p className={estilos.observacao}>{item.observacao}</p>}
            </li>
          ))}
        </ol>
      </section>

      {(inspecao.observacao_geral || inspecao.tem_foto) && (
        <section className={`cartao ${estilos.final}`} aria-labelledby="titulo-final">
          <h2 id="titulo-final" className={estilos.subtitulo}>
            Observação e foto
          </h2>
          {inspecao.observacao_geral && <p className={estilos.textoLivre}>{inspecao.observacao_geral}</p>}
          {inspecao.tem_foto && (
            <a href={`/api/inspecoes/${inspecao.id_inspecao}/foto`} target="_blank" rel="noopener" className={estilos.foto}>
              {/* eslint-disable-next-line @next/next/no-img-element -- imagem da API via BFF, com sessão */}
              <img
                src={`/api/inspecoes/${inspecao.id_inspecao}/foto`}
                alt={`Foto anexada à inspeção de ${formatarDataHora(inspecao.data_inspecao)}`}
                loading="lazy"
              />
              <span>Abrir foto em tamanho real</span>
            </a>
          )}
        </section>
      )}
    </article>
  );
}

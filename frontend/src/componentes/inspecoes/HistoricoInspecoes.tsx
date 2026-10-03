import Link from "next/link";

import type { HistoricoInspecoes as Historico } from "@/lib/cliente/modelos";
import { formatarDataHora } from "@/lib/formatacao";

import { TituloPagina } from "../TituloPagina";
import estilos from "./HistoricoInspecoes.module.css";
import { SeloStatusInspecao } from "./SeloStatusInspecao";

type Props = { historico: Historico; voltar: { href: string; rotulo: string } };

/** Histórico de inspeções de um extintor (SIPE-22), da mais recente para a mais antiga. Somente leitura. */
export function HistoricoInspecoes({ historico, voltar }: Props) {
  const { extintor, itens, pagina, total, total_paginas } = historico;
  const base = `/inspecoes/historico/${extintor.id_extintor}`;
  return (
    <>
      <Link href={voltar.href} className="link-voltar">
        {voltar.rotulo}
      </Link>
      <TituloPagina
        titulo={`Inspeções do ${extintor.cod_extintor}`}
        descricao={total === 0 ? undefined : `${total} ${total === 1 ? "inspeção registrada" : "inspeções registradas"}`}
      />

      {itens.length === 0 ? (
        <p className="cartao texto-auxiliar">Nenhuma inspeção registrada para este extintor.</p>
      ) : (
        <ul className={estilos.lista}>
          {itens.map((inspecao) => (
            <li key={inspecao.id_inspecao}>
              <Link href={`/inspecoes/${inspecao.id_inspecao}`} className={`cartao ${estilos.item}`}>
                <span className={estilos.data}>{formatarDataHora(inspecao.data_inspecao)}</span>
                <span className={estilos.inspetor}>{inspecao.inspetor.nome}</span>
                <SeloStatusInspecao status={inspecao.status_geral} />
              </Link>
            </li>
          ))}
        </ul>
      )}

      {total_paginas > 1 && (
        <nav className={estilos.paginacao} aria-label="Paginação">
          {pagina > 1 ? (
            <Link href={`${base}?page=${pagina - 1}`} className="botao botao-secundario">
              Anterior
            </Link>
          ) : (
            <span />
          )}
          <span aria-current="page">
            Página {pagina} de {total_paginas}
          </span>
          {pagina < total_paginas ? (
            <Link href={`${base}?page=${pagina + 1}`} className="botao botao-secundario">
              Próxima
            </Link>
          ) : (
            <span />
          )}
        </nav>
      )}
    </>
  );
}

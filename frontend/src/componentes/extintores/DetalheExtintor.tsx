"use client";

import Link from "next/link";
import { useState } from "react";

import { NOME_TIPO_AGENTE, type Extintor } from "@/lib/cliente/modelos";
import { formatarDataSimples } from "@/lib/formatacao";

import estilos from "./DetalheExtintor.module.css";
import { DesativarExtintor } from "./DesativarExtintor";
import { SeloDesativado } from "./SeloDesativado";
import { SeloSituacao } from "./SeloSituacao";

/**
 * Detalhe do extintor (SIPE-15): todos os campos, os três vencimentos, o QR e as ações.
 */
export function DetalheExtintor({ inicial }: { inicial: Extintor }) {
  const [extintor, setExtintor] = useState(inicial);
  const qr = `/api/extintores/${extintor.id_extintor}/qrcode`;
  const data = (valor: string | null) => (valor ? formatarDataSimples(valor) : "Não houve");

  return (
    <article className={estilos.detalhe} aria-labelledby="titulo-extintor">
      <Link href="/extintores" className="link-voltar">
        Extintores
      </Link>

      <header className={estilos.cabecalho}>
        <div>
          <h1 id="titulo-extintor">{extintor.cod_extintor}</h1>
          <p>{extintor.localizacao}</p>
        </div>
        {extintor.ativo ? <SeloSituacao situacao={extintor.situacao} /> : <SeloDesativado />}
      </header>

      <section className={`cartao ${estilos.vencimentos}`} aria-labelledby="titulo-vencimentos">
        <h2 id="titulo-vencimentos">Próximos vencimentos</h2>
        <dl>
          <div>
            <dt>Recarga</dt>
            <dd>{formatarDataSimples(extintor.vencimentos.recarga)}</dd>
          </div>
          <div>
            <dt>Teste hidrostático</dt>
            <dd>{formatarDataSimples(extintor.vencimentos.teste_hidrostatico)}</dd>
          </div>
          <div>
            <dt>Inspeção</dt>
            <dd>{formatarDataSimples(extintor.vencimentos.inspecao)}</dd>
          </div>
        </dl>
      </section>

      <div className={estilos.colunas}>
        <section className="cartao" aria-labelledby="titulo-dados">
          <h2 id="titulo-dados" className={estilos.subtitulo}>
            Dados
          </h2>
          <dl className={estilos.dados}>
            <dt>Tipo</dt>
            <dd>{NOME_TIPO_AGENTE[extintor.tipo_agente]}</dd>
            <dt>Capacidade</dt>
            <dd>{extintor.capacidade}</dd>
            <dt>Fabricação</dt>
            <dd>{formatarDataSimples(extintor.data_fabricacao)}</dd>
            <dt>Última recarga</dt>
            <dd>{data(extintor.data_ultima_recarga)}</dd>
            <dt>Último teste hidrostático</dt>
            <dd>{data(extintor.data_ultimo_teste_hidrostatico)}</dd>
            <dt>Última inspeção</dt>
            <dd>{formatarDataSimples(extintor.data_ultima_inspecao)}</dd>
          </dl>
        </section>

        <section className={`cartao ${estilos.qr}`} aria-labelledby="titulo-qr">
          <h2 id="titulo-qr" className={estilos.subtitulo}>
            QR code
          </h2>
          {/* eslint-disable-next-line @next/next/no-img-element -- imagem gerada pela API via BFF, com sessão */}
          <img src={qr} alt={`QR code do extintor ${extintor.cod_extintor}`} width={180} height={180} />
          <a href={qr} download={`qr-${extintor.cod_extintor}.png`} className="botao botao-secundario botao-bloco">
            Baixar QR
          </a>
        </section>
      </div>

      <div className={estilos.acoes}>
        <Link href={`/inspecoes/historico/${extintor.id_extintor}`} className="botao botao-secundario">
          Histórico de inspeções
        </Link>
        {extintor.ativo && (
          <>
            <Link href={`/ocorrencias/nova?extintor=${extintor.id_extintor}`} className="botao botao-secundario">
              Registrar ocorrência
            </Link>
            <Link href={`/extintores/${extintor.id_extintor}/editar`} className="botao botao-primario">
              Editar
            </Link>
            <DesativarExtintor extintor={extintor} compacto aoDesativar={setExtintor} />
          </>
        )}
      </div>
    </article>
  );
}

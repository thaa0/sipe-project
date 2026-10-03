"use client";

import Link from "next/link";
import { useEffect, useRef, useState, type ReactNode } from "react";

import { chamarApi, ErroApi } from "@/lib/cliente/api";
import {
  NOME_SITUACAO,
  NOME_TIPO_AGENTE,
  type Extintor,
  type MarcadorPlanta,
  type SituacaoExtintor,
} from "@/lib/cliente/modelos";
import { formatarDataSimples } from "@/lib/formatacao";
import { agrupar, ESCALA_MAXIMA, estiloPosicao } from "@/lib/planta";

import { SeloSituacao } from "../extintores/SeloSituacao";
import { IconeFechar } from "../Icones";
import estilos from "./Planta.module.css";
import { VisorPlanta, type ContextoVisor } from "./VisorPlanta";

/** Cor e símbolo: a situação não depende só da cor. */
export const SIMBOLO_SITUACAO: Record<SituacaoExtintor, string> = {
  em_dia: "✓",
  vencido: "!",
  pendente_recarga: "↻",
};

/** Marcadores mais próximos que isso (na tela) viram um grupo. */
const RAIO_AGRUPAMENTO_PX = 30;
const ZOOM_AO_ABRIR_GRUPO = 3;
const GRAVIDADE: Record<SituacaoExtintor, number> = { vencido: 2, pendente_recarga: 1, em_dia: 0 };

type Props = {
  urlImagem: string;
  /** Ações no resumo do extintor aberto. Padrão (Gestor): "Ver detalhes". O Inspetor abre a inspeção (SIPE-31). */
  acoes?: (extintor: Extintor) => ReactNode;
  /** Texto quando ainda não há extintor posicionado. */
  mensagemSemExtintores?: string;
};

function acoesDoGestor(extintor: Extintor) {
  return (
    <Link href={`/extintores/${extintor.id_extintor}`} className="botao botao-primario botao-bloco">
      Ver detalhes
    </Link>
  );
}

/**
 * Planta com um marcador por extintor ativo posicionado (SIPE-18). Clicar abre o resumo do extintor.
 * Os marcadores usam porcentagem sobre a imagem: continuam no ponto certo quando ela reescala.
 */
export function MapaPlanta({
  urlImagem,
  acoes = acoesDoGestor,
  mensagemSemExtintores = "Nenhum extintor posicionado ainda. Use a aba Posicionar.",
}: Props) {
  const [marcadores, setMarcadores] = useState<MarcadorPlanta[] | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  const [aberto, setAberto] = useState<Extintor | null>(null);
  const [carregando, setCarregando] = useState<string | null>(null);
  const [grupoAberto, setGrupoAberto] = useState<MarcadorPlanta[] | null>(null);
  const tituloPainel = useRef<HTMLHeadingElement>(null);

  useEffect(() => {
    chamarApi<MarcadorPlanta[]>("planta-baixa/extintores")
      .then(setMarcadores)
      .catch((e) => setErro(e instanceof ErroApi ? e.message : "Não foi possível carregar os extintores da planta."));
  }, []);

  useEffect(() => {
    if (aberto) tituloPainel.current?.focus();
  }, [aberto]);

  async function abrir(marcador: MarcadorPlanta) {
    setGrupoAberto(null);
    setCarregando(marcador.id_extintor);
    try {
      setAberto(await chamarApi<Extintor>(`extintores/${marcador.id_extintor}`));
    } catch (e) {
      setErro(e instanceof ErroApi ? e.message : "Não foi possível abrir o extintor.");
    } finally {
      setCarregando(null);
    }
  }

  function desenhar(lista: MarcadorPlanta[], visor: ContextoVisor) {
    const pontos = lista.map((m) => ({ ...m, x: Number(m.posicao_x), y: Number(m.posicao_y) }));
    return agrupar(pontos, visor.larguraConteudo, visor.alturaConteudo, RAIO_AGRUPAMENTO_PX).map((grupo) => {
      if (grupo.itens.length === 1) {
        const marcador = grupo.itens[0];
        return (
          <button
            key={marcador.id_extintor}
            type="button"
            className={estilos.pino}
            data-situacao={marcador.situacao}
            style={estiloPosicao(grupo.centro)}
            aria-label={`${marcador.cod_extintor} — ${NOME_SITUACAO[marcador.situacao]}`}
            aria-pressed={aberto?.id_extintor === marcador.id_extintor}
            aria-busy={carregando === marcador.id_extintor}
            onClick={() => void abrir(marcador)}
          >
            <span aria-hidden="true">{SIMBOLO_SITUACAO[marcador.situacao]}</span>
          </button>
        );
      }
      const pior = grupo.itens.reduce((a, b) => (GRAVIDADE[b.situacao] > GRAVIDADE[a.situacao] ? b : a)).situacao;
      const vencidos = grupo.itens.filter((m) => m.situacao === "vencido").length;
      return (
        <button
          key={grupo.itens.map((m) => m.id_extintor).join()}
          type="button"
          className={estilos.grupo}
          data-situacao={pior}
          style={estiloPosicao(grupo.centro)}
          aria-label={`${grupo.itens.length} extintores próximos${vencidos ? `, ${vencidos} vencidos` : ""}. Toque para aproximar.`}
          onClick={() =>
            visor.escala >= ESCALA_MAXIMA ? setGrupoAberto(grupo.itens) : visor.aproximarEm(grupo.centro, ZOOM_AO_ABRIR_GRUPO)
          }
        >
          {grupo.itens.length}
        </button>
      );
    });
  }

  return (
    <div className={`${estilos.mapa} ${aberto || grupoAberto ? estilos.mapaComPainel : ""}`}>
      <section className={`cartao ${estilos.quadro}`} aria-label="Planta com os extintores">
        <VisorPlanta urlImagem={urlImagem} alt="Planta baixa do campus">
          {(visor: ContextoVisor) => marcadores && desenhar(marcadores, visor)}
        </VisorPlanta>
        <ul className={estilos.legendaSituacoes} aria-label="Legenda">
          {(Object.keys(SIMBOLO_SITUACAO) as SituacaoExtintor[]).map((situacao) => (
            <li key={situacao}>
              <span className={estilos.pinoLegenda} data-situacao={situacao} aria-hidden="true">
                {SIMBOLO_SITUACAO[situacao]}
              </span>
              {NOME_SITUACAO[situacao]}
            </li>
          ))}
        </ul>
        {erro && (
          <p role="alert" className="aviso aviso-erro">
            {erro}
          </p>
        )}
        {marcadores?.length === 0 && (
          <p className={estilos.legenda}>{mensagemSemExtintores}</p>
        )}
      </section>

      {grupoAberto && (
        <section className={`cartao ${estilos.painel}`} aria-labelledby="grupo-titulo">
          <div className={estilos.painelCabecalho}>
            <h2 id="grupo-titulo">{grupoAberto.length} extintores no mesmo ponto</h2>
            <button type="button" className={estilos.fechar} aria-label="Fechar lista" onClick={() => setGrupoAberto(null)}>
              <IconeFechar />
            </button>
          </div>
          <ul className={estilos.listaGrupo}>
            {grupoAberto.map((m) => (
              <li key={m.id_extintor}>
                <button type="button" onClick={() => void abrir(m)}>
                  <span className={estilos.pinoLegenda} data-situacao={m.situacao} aria-hidden="true">
                    {SIMBOLO_SITUACAO[m.situacao]}
                  </span>
                  {m.cod_extintor} — {NOME_SITUACAO[m.situacao]}
                </button>
              </li>
            ))}
          </ul>
        </section>
      )}

      {aberto && (
        <section className={`cartao ${estilos.painel}`} aria-labelledby="painel-titulo">
          <div className={estilos.painelCabecalho}>
            <h2 id="painel-titulo" ref={tituloPainel} tabIndex={-1}>
              {aberto.cod_extintor}
            </h2>
            <button type="button" className={estilos.fechar} aria-label="Fechar resumo" onClick={() => setAberto(null)}>
              <IconeFechar />
            </button>
          </div>
          <SeloSituacao situacao={aberto.situacao} />
          <dl className={estilos.resumo}>
            <dt>Tipo</dt>
            <dd>{NOME_TIPO_AGENTE[aberto.tipo_agente]}</dd>
            <dt>Capacidade</dt>
            <dd>{aberto.capacidade}</dd>
            <dt>Localização</dt>
            <dd>{aberto.localizacao}</dd>
            <dt>Última inspeção</dt>
            <dd>{formatarDataSimples(aberto.data_ultima_inspecao)}</dd>
            <dt>Recarga vence</dt>
            <dd>{formatarDataSimples(aberto.vencimentos.recarga)}</dd>
            <dt>Teste hidrostático</dt>
            <dd>{formatarDataSimples(aberto.vencimentos.teste_hidrostatico)}</dd>
            <dt>Próxima inspeção</dt>
            <dd>{formatarDataSimples(aberto.vencimentos.inspecao)}</dd>
          </dl>
          {acoes(aberto)}
        </section>
      )}
    </div>
  );
}

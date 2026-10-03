"use client";

import Form from "next/form";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { NOME_SITUACAO, NOME_TIPO_AGENTE, type PaginaExtintores } from "@/lib/cliente/modelos";
import { useSelecaoEtiquetas } from "@/lib/cliente/selecaoEtiquetas";
import { consulta, type FiltrosExtintores } from "@/lib/filtrosExtintores";
import { formatarDataSimples } from "@/lib/formatacao";

import { IconeMais } from "../Icones";
import { TituloPagina } from "../TituloPagina";
import { BarraEtiquetas } from "./BarraEtiquetas";
import { DesativarExtintor } from "./DesativarExtintor";
import estilos from "./ListaExtintores.module.css";
import { SeloDesativado } from "./SeloDesativado";
import { SeloSituacao } from "./SeloSituacao";

type Props = { pagina: PaginaExtintores; filtros: FiltrosExtintores };

/**
 * Lista de extintores (SIPE-15): busca, filtros e paginação na URL; ações Ver, Editar e Desativar.
 */
export function ListaExtintores({ pagina, filtros }: Props) {
  const router = useRouter();
  const { selecao, quantidade, alternar, definirVarios, limpar } = useSelecaoEtiquetas();
  const itensDaPagina = pagina.itens.map((e) => ({ id: e.id_extintor, codigo: e.cod_extintor }));
  const todosDaPaginaMarcados = itensDaPagina.length > 0 && itensDaPagina.every(({ id }) => selecao[id]);
  const comFiltro = Boolean(filtros.q || filtros.situacao || filtros.tipo_agente || filtros.ativo !== "true");

  return (
    <>
      <TituloPagina
        titulo="Extintores"
        descricao={`${pagina.total} ${pagina.total === 1 ? "extintor encontrado" : "extintores encontrados"}`}
        acao={
          <div className={estilos.acoesTopo}>
            <Link href="/extintores/importar" className="botao botao-secundario">
              Importar
            </Link>
            <Link href="/extintores/novo" className="botao botao-primario">
              <IconeMais width={20} height={20} />
              <span>Novo extintor</span>
            </Link>
          </div>
        }
      />

      <Form action="" className={`cartao ${estilos.filtros}`} role="search" aria-label="Filtrar extintores">
        <div className={`campo ${estilos.busca}`}>
          <label htmlFor="q">Buscar</label>
          <input id="q" name="q" type="search" defaultValue={filtros.q} placeholder="Código ou localização" />
        </div>
        <div className="campo">
          <label htmlFor="situacao">Situação</label>
          <select id="situacao" name="situacao" defaultValue={filtros.situacao} className={estilos.select}>
            <option value="">Todas</option>
            {Object.entries(NOME_SITUACAO).map(([valor, nome]) => (
              <option key={valor} value={valor}>
                {nome}
              </option>
            ))}
          </select>
        </div>
        <div className="campo">
          <label htmlFor="tipo_agente">Tipo</label>
          <select id="tipo_agente" name="tipo_agente" defaultValue={filtros.tipo_agente} className={estilos.select}>
            <option value="">Todos</option>
            {Object.entries(NOME_TIPO_AGENTE).map(([valor, nome]) => (
              <option key={valor} value={valor}>
                {nome}
              </option>
            ))}
          </select>
        </div>
        <div className="campo">
          <label htmlFor="ativo">Mostrar</label>
          <select id="ativo" name="ativo" defaultValue={filtros.ativo} className={estilos.select}>
            <option value="true">Ativos</option>
            <option value="false">Desativados</option>
            <option value="todos">Todos</option>
          </select>
        </div>
        <div className={estilos.botoesFiltro}>
          <button type="submit" className="botao botao-primario">
            Filtrar
          </button>
          {comFiltro && (
            <Link href="/extintores" className="botao botao-secundario">
              Limpar
            </Link>
          )}
        </div>
      </Form>

      {pagina.itens.length > 0 && (
        <label className={estilos.selecionarTodos}>
          <input
            type="checkbox"
            checked={todosDaPaginaMarcados}
            onChange={(e) => definirVarios(itensDaPagina, e.target.checked)}
          />
          Selecionar todos desta página para etiquetas
        </label>
      )}

      {pagina.itens.length === 0 ? (
        <p className={`cartao ${estilos.vazio}`}>
          {comFiltro ? "Nenhum extintor atende aos filtros." : "Nenhum extintor cadastrado ainda."}
        </p>
      ) : (
        <ul className={estilos.lista} aria-label="Extintores">
          {pagina.itens.map((extintor) => (
            <li key={extintor.id_extintor} className={`cartao ${estilos.item}`} data-situacao={extintor.ativo ? extintor.situacao : "desativado"}>
              <div className={estilos.cabecalhoItem}>
                <label className={estilos.marcar}>
                  <input
                    type="checkbox"
                    checked={Boolean(selecao[extintor.id_extintor])}
                    onChange={() => alternar(extintor.id_extintor, extintor.cod_extintor)}
                    aria-label={`Selecionar ${extintor.cod_extintor} para etiqueta`}
                  />
                </label>
                <Link href={`/extintores/${extintor.id_extintor}`} className={estilos.codigo}>
                  {extintor.cod_extintor}
                </Link>
                {extintor.ativo ? <SeloSituacao situacao={extintor.situacao} /> : <SeloDesativado />}
              </div>
              <p className={estilos.local}>{extintor.localizacao}</p>
              <p className={estilos.meta}>
                {NOME_TIPO_AGENTE[extintor.tipo_agente]} · {extintor.capacidade} · Última inspeção{" "}
                {formatarDataSimples(extintor.data_ultima_inspecao)}
              </p>
              <div className={estilos.acoesItem}>
                <Link href={`/extintores/${extintor.id_extintor}`} className="botao botao-secundario">
                  Ver
                </Link>
                {extintor.ativo && (
                  <>
                    <Link href={`/extintores/${extintor.id_extintor}/editar`} className="botao botao-secundario">
                      Editar
                    </Link>
                    <DesativarExtintor extintor={extintor} compacto aoDesativar={() => router.refresh()} />
                  </>
                )}
              </div>
            </li>
          ))}
        </ul>
      )}

      {pagina.total_paginas > 1 && (
        <nav className={estilos.paginacao} aria-label="Paginação">
          {pagina.pagina > 1 ? (
            <Link href={`/extintores${consulta(filtros, { page: pagina.pagina - 1 })}`} className="botao botao-secundario">
              Anterior
            </Link>
          ) : (
            <span />
          )}
          <span aria-current="page">
            Página {pagina.pagina} de {pagina.total_paginas}
          </span>
          {pagina.pagina < pagina.total_paginas ? (
            <Link href={`/extintores${consulta(filtros, { page: pagina.pagina + 1 })}`} className="botao botao-secundario">
              Próxima
            </Link>
          ) : (
            <span />
          )}
        </nav>
      )}

      {quantidade > 0 && <BarraEtiquetas ids={Object.keys(selecao)} aoLimpar={limpar} />}
    </>
  );
}

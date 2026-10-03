"use client";

import { useRef, useState, type KeyboardEvent, type PointerEvent } from "react";

import { chamarApi, enviarJson, ErroApi } from "@/lib/cliente/api";
import type { Extintor, PaginaExtintores } from "@/lib/cliente/modelos";
import { coordenadaRelativa, deslocar, estiloPosicao, type Coordenada } from "@/lib/planta";

import estilos from "./Planta.module.css";

const PASSO_TECLADO = 0.01;
const ESPERA_BUSCA_MS = 250;

type Props = { urlImagem: string };

/**
 * Posicionar extintores na planta (SIPE-17): escolhe o extintor, toca na planta (ou arrasta o marcador) e confirma.
 */
export function Posicionamento({ urlImagem }: Props) {
  const [busca, setBusca] = useState("");
  const [resultados, setResultados] = useState<Extintor[] | null>(null);
  const [selecionado, setSelecionado] = useState<Extintor | null>(null);
  const [ponto, setPonto] = useState<Coordenada | null>(null);
  const [aviso, setAviso] = useState<{ tipo: "sucesso" | "erro"; texto: string } | null>(null);
  const [salvando, setSalvando] = useState(false);
  const imagem = useRef<HTMLImageElement>(null);
  const arrastando = useRef(false);
  const ultimaBusca = useRef(0);
  const temporizador = useRef<ReturnType<typeof setTimeout> | undefined>(undefined);

  /** Só a resposta da busca mais recente é aplicada (respostas atrasadas são descartadas). */
  async function buscar(texto: string) {
    const numero = ++ultimaBusca.current;
    const q = texto.trim() ? `&q=${encodeURIComponent(texto.trim())}` : "";
    try {
      const pagina = await chamarApi<PaginaExtintores>(`extintores?size=20${q}`);
      if (numero === ultimaBusca.current) setResultados(pagina.itens);
    } catch {
      if (numero === ultimaBusca.current) setResultados([]);
    }
  }

  function aoDigitar(texto: string) {
    setBusca(texto);
    clearTimeout(temporizador.current);
    temporizador.current = setTimeout(() => void buscar(texto), ESPERA_BUSCA_MS);
  }

  function escolher(extintor: Extintor) {
    setSelecionado(extintor);
    setPonto(null);
    setAviso(null);
  }

  function marcar(evento: PointerEvent<HTMLDivElement>) {
    if (!selecionado || !imagem.current) return;
    setPonto(coordenadaRelativa(evento.clientX, evento.clientY, imagem.current.getBoundingClientRect()));
  }

  function aoPressionar(evento: PointerEvent<HTMLDivElement>) {
    if (!selecionado) return;
    arrastando.current = true;
    evento.currentTarget.setPointerCapture?.(evento.pointerId);
    marcar(evento);
  }

  function aoMover(evento: PointerEvent<HTMLDivElement>) {
    if (arrastando.current) marcar(evento);
  }

  function aoSoltar() {
    arrastando.current = false;
  }

  function aoTeclar(evento: KeyboardEvent<HTMLButtonElement>) {
    if (!ponto) return;
    const movimentos: Record<string, [number, number]> = {
      ArrowLeft: [-PASSO_TECLADO, 0],
      ArrowRight: [PASSO_TECLADO, 0],
      ArrowUp: [0, -PASSO_TECLADO],
      ArrowDown: [0, PASSO_TECLADO],
    };
    const movimento = movimentos[evento.key];
    if (movimento) {
      evento.preventDefault();
      setPonto(deslocar(ponto, ...movimento));
    }
  }

  async function confirmar() {
    if (!selecionado || !ponto) return;
    setSalvando(true);
    setAviso(null);
    try {
      const salvo = await enviarJson<Extintor>(`extintores/${selecionado.id_extintor}/posicao`, "PUT", {
        posicao_x: ponto.x,
        posicao_y: ponto.y,
      });
      setSelecionado(salvo);
      setPonto(null);
      setResultados((atuais) => atuais?.map((e) => (e.id_extintor === salvo.id_extintor ? salvo : e)) ?? null);
      setAviso({ tipo: "sucesso", texto: `Posição de ${salvo.cod_extintor} salva.` });
    } catch (e) {
      setAviso({ tipo: "erro", texto: e instanceof ErroApi ? e.message : "Não foi possível salvar a posição." });
    } finally {
      setSalvando(false);
    }
  }

  const posicaoAtual =
    selecionado && selecionado.posicao_x !== null && selecionado.posicao_y !== null
      ? { x: Number(selecionado.posicao_x), y: Number(selecionado.posicao_y) }
      : null;

  return (
    <div className={estilos.posicionar}>
      <section className={`cartao ${estilos.escolha}`} aria-labelledby="titulo-escolha">
        <h2 id="titulo-escolha" className={estilos.subtitulo}>
          1. Escolha o extintor
        </h2>
        <div className="campo">
          <label htmlFor="busca-extintor">Buscar extintor</label>
          <input
            id="busca-extintor"
            type="search"
            value={busca}
            placeholder="Código ou localização"
            onChange={(e) => aoDigitar(e.target.value)}
            onFocus={() => resultados === null && void buscar(busca)}
          />
        </div>
        {resultados && (
          <ul className={estilos.resultados} aria-label="Extintores encontrados">
            {resultados.length === 0 && <li className={estilos.semResultado}>Nenhum extintor encontrado.</li>}
            {resultados.map((extintor) => (
              <li key={extintor.id_extintor}>
                <button
                  type="button"
                  aria-pressed={selecionado?.id_extintor === extintor.id_extintor}
                  onClick={() => escolher(extintor)}
                >
                  <strong>{extintor.cod_extintor}</strong>
                  <span>{extintor.localizacao}</span>
                  <small>{extintor.posicao_x === null ? "Sem posição" : "Já posicionado"}</small>
                </button>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className={`cartao ${estilos.quadro}`} aria-labelledby="titulo-marcar">
        <h2 id="titulo-marcar" className={estilos.subtitulo}>
          2. {selecionado ? `Toque na planta para marcar ${selecionado.cod_extintor}` : "Marque na planta"}
        </h2>
        {aviso && (
          <p role={aviso.tipo === "erro" ? "alert" : "status"} className={`aviso aviso-${aviso.tipo}`}>
            {aviso.texto}
          </p>
        )}
        <div
          className={`${estilos.area} ${selecionado ? estilos.areaAtiva : ""}`}
          data-testid="area-planta"
          onPointerDown={aoPressionar}
          onPointerMove={aoMover}
          onPointerUp={aoSoltar}
          onPointerCancel={aoSoltar}
        >
          {/* eslint-disable-next-line @next/next/no-img-element -- imagem da API via BFF, com sessão */}
          <img ref={imagem} src={urlImagem} alt="Planta baixa do campus" className={estilos.imagem} draggable={false} />
          {posicaoAtual && !ponto && (
            <span className={`${estilos.marcador} ${estilos.marcadorAtual}`} style={estiloPosicao(posicaoAtual)} aria-hidden="true" />
          )}
          {ponto && selecionado && (
            <button
              type="button"
              className={`${estilos.marcador} ${estilos.marcadorNovo}`}
              style={estiloPosicao(ponto)}
              aria-label={`Nova posição de ${selecionado.cod_extintor}. Use as setas para ajustar.`}
              onKeyDown={aoTeclar}
            />
          )}
        </div>
        <p className={estilos.legenda}>
          {selecionado
            ? "Arraste o marcador para ajustar. Marcar de novo substitui a posição anterior."
            : "Escolha um extintor na lista para começar."}
        </p>
        <div className={estilos.acoesPosicao}>
          <button type="button" className="botao botao-secundario" disabled={!ponto} onClick={() => setPonto(null)}>
            Cancelar
          </button>
          <button type="button" className="botao botao-primario" disabled={!ponto || salvando} onClick={confirmar}>
            {salvando ? "Salvando…" : "Confirmar posição"}
          </button>
        </div>
      </section>
    </div>
  );
}

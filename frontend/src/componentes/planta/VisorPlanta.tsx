"use client";

import { useEffect, useRef, useState, type KeyboardEvent, type PointerEvent, type ReactNode } from "react";

import {
  arrastarVisao,
  centralizarEm,
  coordenadaRelativa,
  ESCALA_MAXIMA,
  ESCALA_MINIMA,
  limitarVisao,
  tamanhoConteudo,
  VISAO_INICIAL,
  zoomNoPonto,
  type Coordenada,
  type Medidas,
  type Visao,
} from "@/lib/planta";

import estilos from "./VisorPlanta.module.css";

/** Abaixo disso (px) o gesto é um toque; acima, arrasto. */
const LIMIAR_ARRASTO = 6;
const FATOR_BOTAO = 1.5;
const FATOR_RODA = 1.2;
const PASSO_TECLADO = 40;
const PROPORCAO_PADRAO = 16 / 9;

type Gesto =
  | { tipo: "nenhum" }
  | { tipo: "toque-ou-arrasto"; inicio: { x: number; y: number }; visao: Visao; arrastando: boolean }
  | { tipo: "marcador" }
  | { tipo: "pinca"; distancia: number; visao: Visao };

/** O que os marcadores recebem para se ajustar ao zoom atual. */
export type ContextoVisor = {
  escala: number;
  /** Tamanho da planta na tela agora (px): define quando marcadores se encostam. */
  larguraConteudo: number;
  alturaConteudo: number;
  /** Centraliza a coordenada e aproxima pelo fator (ex.: ao tocar num grupo). */
  aproximarEm: (coordenada: Coordenada, fator: number) => void;
};

type Props = {
  urlImagem: string;
  alt: string;
  /** Toque na planta (e arrasto de elementos com data-arrastavel), em coordenadas relativas 0–1. */
  aoTocar?: (coordenada: Coordenada) => void;
  /** Marcadores em % (left/top) sobre a imagem: acompanham o zoom sem crescer. */
  children?: ReactNode | ((contexto: ContextoVisor) => ReactNode);
};

/**
 * Visor da planta com zoom (pinça, roda do mouse, botões, teclado) e arrasto. Toque curto = marcar;
 * arrastar = mover a planta; arrastar um elemento com data-arrastavel = mover esse elemento.
 */
export function VisorPlanta({ urlImagem, alt, aoTocar, children }: Props) {
  const [visaoBruta, setVisao] = useState<Visao>(VISAO_INICIAL);
  const [proporcao, setProporcao] = useState(PROPORCAO_PADRAO);
  const [tamanhoVisor, setTamanhoVisor] = useState({ largura: 0, altura: 0 });
  const visor = useRef<HTMLDivElement>(null);
  const imagem = useRef<HTMLImageElement>(null);
  const ponteiros = useRef(new Map<number, { x: number; y: number }>());
  const gesto = useRef<Gesto>({ tipo: "nenhum" });
  const ignorarClique = useRef(false);

  const medidasAtuais: Medidas = { ...tamanhoVisor, proporcao };
  const visao = limitarVisao(visaoBruta, medidasAtuais);
  const conteudo = tamanhoConteudo(visao.escala, medidasAtuais);

  /** Medidas lidas na hora (eventos), sem esperar o próximo render. */
  function medir(): Medidas & { esquerda: number; topo: number } {
    const caixa = visor.current?.getBoundingClientRect();
    return {
      largura: caixa?.width ?? 0,
      altura: caixa?.height ?? 0,
      esquerda: caixa?.left ?? 0,
      topo: caixa?.top ?? 0,
      proporcao,
    };
  }

  function coordenada(x: number, y: number): Coordenada | null {
    return imagem.current ? coordenadaRelativa(x, y, imagem.current.getBoundingClientRect()) : null;
  }

  function aproximar(fator: number) {
    const m = medir();
    setVisao((atual) => zoomNoPonto(atual, limitarVisao(atual, m).escala * fator, m.largura / 2, m.altura / 2, m));
  }

  // Acompanha o tamanho do visor (rotação do celular, janela redimensionada).
  useEffect(() => {
    const elemento = visor.current;
    if (!elemento) return;
    const atualizar = () => {
      const caixa = elemento.getBoundingClientRect();
      setTamanhoVisor({ largura: caixa.width, altura: caixa.height });
    };
    atualizar();
    if (typeof ResizeObserver === "undefined") return;
    const observador = new ResizeObserver(atualizar);
    observador.observe(elemento);
    return () => observador.disconnect();
  }, []);

  // Roda do mouse: listener não passivo para impedir a rolagem da página.
  useEffect(() => {
    const elemento = visor.current;
    if (!elemento) return;
    const aoRolar = (evento: WheelEvent) => {
      evento.preventDefault();
      const caixa = elemento.getBoundingClientRect();
      const m = { largura: caixa.width, altura: caixa.height, proporcao };
      const fator = evento.deltaY < 0 ? FATOR_RODA : 1 / FATOR_RODA;
      setVisao((atual) =>
        zoomNoPonto(atual, limitarVisao(atual, m).escala * fator, evento.clientX - caixa.left, evento.clientY - caixa.top, m),
      );
    };
    elemento.addEventListener("wheel", aoRolar, { passive: false });
    return () => elemento.removeEventListener("wheel", aoRolar);
  }, [proporcao]);

  function aoPressionar(evento: PointerEvent<HTMLDivElement>) {
    ponteiros.current.set(evento.pointerId, { x: evento.clientX, y: evento.clientY });
    ignorarClique.current = false;
    if (ponteiros.current.size === 2) {
      const [a, b] = [...ponteiros.current.values()];
      gesto.current = { tipo: "pinca", distancia: Math.hypot(a.x - b.x, a.y - b.y), visao };
      return;
    }
    if (aoTocar && (evento.target as Element).closest?.("[data-arrastavel]")) {
      gesto.current = { tipo: "marcador" };
      evento.currentTarget.setPointerCapture?.(evento.pointerId);
      return;
    }
    gesto.current = { tipo: "toque-ou-arrasto", inicio: { x: evento.clientX, y: evento.clientY }, visao, arrastando: false };
  }

  function aoMover(evento: PointerEvent<HTMLDivElement>) {
    if (!ponteiros.current.has(evento.pointerId)) return;
    ponteiros.current.set(evento.pointerId, { x: evento.clientX, y: evento.clientY });
    const atual = gesto.current;
    const m = medir();

    if (atual.tipo === "pinca" && ponteiros.current.size === 2) {
      const [a, b] = [...ponteiros.current.values()];
      const fator = Math.hypot(a.x - b.x, a.y - b.y) / atual.distancia;
      const centroX = (a.x + b.x) / 2 - m.esquerda;
      const centroY = (a.y + b.y) / 2 - m.topo;
      setVisao(zoomNoPonto(atual.visao, atual.visao.escala * fator, centroX, centroY, m));
    } else if (atual.tipo === "marcador") {
      const c = coordenada(evento.clientX, evento.clientY);
      if (c) aoTocar?.(c);
    } else if (atual.tipo === "toque-ou-arrasto") {
      const ddx = evento.clientX - atual.inicio.x;
      const ddy = evento.clientY - atual.inicio.y;
      let arrastando = atual.arrastando;
      if (!arrastando && Math.hypot(ddx, ddy) > LIMIAR_ARRASTO) {
        // Só captura quando vira arrasto: assim um toque curto ainda chega como clique aos marcadores.
        arrastando = true;
        gesto.current = { ...atual, arrastando };
        evento.currentTarget.setPointerCapture?.(evento.pointerId);
      }
      if (arrastando) setVisao(arrastarVisao(atual.visao, ddx, ddy, m));
    }
  }

  function aoSoltar(evento: PointerEvent<HTMLDivElement>) {
    const atual = gesto.current;
    ponteiros.current.delete(evento.pointerId);
    if (atual.tipo === "toque-ou-arrasto") {
      if (atual.arrastando) {
        ignorarClique.current = true;
      } else if (aoTocar && !(evento.target as Element).closest?.("button")) {
        const c = coordenada(atual.inicio.x, atual.inicio.y);
        if (c) aoTocar(c);
      }
    }
    if (atual.tipo === "pinca") ignorarClique.current = true;
    if (ponteiros.current.size === 0) gesto.current = { tipo: "nenhum" };
  }

  function aoTeclar(evento: KeyboardEvent<HTMLDivElement>) {
    if (evento.target !== evento.currentTarget) return;
    const m = medir();
    const setas: Record<string, [number, number]> = {
      ArrowLeft: [PASSO_TECLADO, 0],
      ArrowRight: [-PASSO_TECLADO, 0],
      ArrowUp: [0, PASSO_TECLADO],
      ArrowDown: [0, -PASSO_TECLADO],
    };
    if (evento.key === "+" || evento.key === "=") aproximar(FATOR_BOTAO);
    else if (evento.key === "-") aproximar(1 / FATOR_BOTAO);
    else if (evento.key === "0") setVisao(VISAO_INICIAL);
    else if (setas[evento.key]) setVisao((v) => arrastarVisao(v, ...setas[evento.key], m));
    else return;
    evento.preventDefault();
  }

  const contexto: ContextoVisor = {
    escala: visao.escala,
    larguraConteudo: conteudo.largura,
    alturaConteudo: conteudo.altura,
    aproximarEm: (c, fator) => setVisao(centralizarEm(c, visao.escala * fator, medidasAtuais)),
  };

  return (
    <div className={estilos.contorno}>
      <div
        ref={visor}
        className={`${estilos.visor} ${visao.escala > 1 ? estilos.ampliado : ""} ${aoTocar ? estilos.marcando : ""}`}
        // Altura pela largura medida e pela proporção da imagem; o CSS limita (min/max-height).
        // Sem aspect-ratio de propósito: em navegadores mais antigos ele alarga o visor além da tela.
        style={tamanhoVisor.largura ? { height: `${tamanhoVisor.largura / proporcao}px` } : undefined}
        data-testid="area-planta"
        tabIndex={0}
        role="group"
        aria-label={`${alt}. Zoom ${Math.round(visao.escala * 100)}%. Use + e − para aproximar e as setas para mover.`}
        onPointerDown={aoPressionar}
        onPointerMove={aoMover}
        onPointerUp={aoSoltar}
        onPointerCancel={aoSoltar}
        onKeyDown={aoTeclar}
        onClickCapture={(evento) => {
          if (ignorarClique.current) {
            evento.stopPropagation();
            evento.preventDefault();
            ignorarClique.current = false;
          }
        }}
      >
        <div
          className={estilos.palco}
          style={{ width: `${visao.escala * 100}%`, transform: `translate(${visao.dx}px, ${visao.dy}px)` }}
        >
          {/* eslint-disable-next-line @next/next/no-img-element -- imagem da API via BFF, com sessão */}
          <img
            ref={imagem}
            src={urlImagem}
            alt={alt}
            className={estilos.imagem}
            draggable={false}
            onLoad={(e) => {
              const { naturalWidth, naturalHeight } = e.currentTarget;
              if (naturalWidth && naturalHeight) setProporcao(naturalWidth / naturalHeight);
            }}
          />
          {typeof children === "function" ? children(contexto) : children}
        </div>
      </div>

      <div className={estilos.controles} aria-label="Zoom da planta" role="toolbar">
        <button type="button" onClick={() => aproximar(FATOR_BOTAO)} disabled={visao.escala >= ESCALA_MAXIMA} aria-label="Aproximar">
          +
        </button>
        <span aria-live="polite">{Math.round(visao.escala * 100)}%</span>
        <button type="button" onClick={() => aproximar(1 / FATOR_BOTAO)} disabled={visao.escala <= ESCALA_MINIMA} aria-label="Afastar">
          −
        </button>
        <button type="button" onClick={() => setVisao(VISAO_INICIAL)} disabled={visao.escala === 1} aria-label="Ver a planta inteira">
          ⤢
        </button>
      </div>
    </div>
  );
}

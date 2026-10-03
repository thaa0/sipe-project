"use client";

import { useState, type KeyboardEvent } from "react";

import { chamarApi, enviarJson, ErroApi } from "@/lib/cliente/api";
import type { MetadadosPlanta } from "@/lib/cliente/modelos";
import { useConectado } from "@/lib/conexao";
import { deslocar, estiloPosicao, type Coordenada } from "@/lib/planta";

import estilosPlanta from "../planta/Planta.module.css";
import { VisorPlanta } from "../planta/VisorPlanta";
import estilos from "./MarcarPontoNaPlanta.module.css";

const PASSO_TECLADO = 0.01;

type Estado =
  | { etapa: "convite" }
  | { etapa: "carregando" }
  | { etapa: "sem-planta" }
  | { etapa: "marcando" }
  | { etapa: "salvo" };

type Props = { idExtintor: string; codExtintor: string };

/**
 * Durante a inspeção online, o Inspetor marca na planta o ponto de um extintor que ainda não tem posição (SIPE-31).
 * Opcional: não interfere no registro da inspeção. Offline não aparece.
 */
export function MarcarPontoNaPlanta({ idExtintor, codExtintor }: Props) {
  const conectado = useConectado();
  const [estado, setEstado] = useState<Estado>({ etapa: "convite" });
  const [ponto, setPonto] = useState<Coordenada | null>(null);
  const [salvando, setSalvando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  if (!conectado && estado.etapa !== "salvo") {
    return null;
  }

  async function abrir() {
    setEstado({ etapa: "carregando" });
    setErro(null);
    try {
      await chamarApi<MetadadosPlanta>("planta-baixa/metadados");
      setEstado({ etapa: "marcando" });
    } catch (e) {
      if (e instanceof ErroApi && e.status === 404) {
        setEstado({ etapa: "sem-planta" });
      } else {
        setErro(e instanceof ErroApi ? e.message : "Não foi possível abrir a planta.");
        setEstado({ etapa: "convite" });
      }
    }
  }

  async function confirmar() {
    if (!ponto) return;
    setSalvando(true);
    setErro(null);
    try {
      await enviarJson(`inspecao/extintor/${idExtintor}/posicao`, "PUT", { posicao_x: ponto.x, posicao_y: ponto.y });
      setEstado({ etapa: "salvo" });
    } catch (e) {
      setErro(e instanceof ErroApi ? e.message : "Não foi possível salvar o ponto.");
    } finally {
      setSalvando(false);
    }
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
      evento.stopPropagation();
      setPonto(deslocar(ponto, ...movimento));
    }
  }

  if (estado.etapa === "salvo") {
    return (
      <p className="aviso aviso-sucesso" role="status">
        Ponto do extintor {codExtintor} marcado na planta.
      </p>
    );
  }

  if (estado.etapa === "sem-planta") {
    return (
      <p className="aviso aviso-info">
        Este extintor ainda não está marcado na planta, mas a planta baixa ainda não foi enviada pelo Administrador.
      </p>
    );
  }

  if (estado.etapa !== "marcando") {
    return (
      <section className={`cartao ${estilos.convite}`} aria-labelledby="titulo-sem-ponto">
        <div>
          <h2 id="titulo-sem-ponto" className={estilos.titulo}>
            Este extintor ainda não está marcado na planta
          </h2>
          <p className="texto-auxiliar">Se souber onde ele fica, marque o ponto agora. É opcional.</p>
          {erro && (
            <p className="erro-campo" role="alert">
              {erro}
            </p>
          )}
        </div>
        <button
          type="button"
          className="botao botao-secundario"
          disabled={estado.etapa === "carregando"}
          onClick={() => void abrir()}
        >
          {estado.etapa === "carregando" ? "Abrindo a planta…" : "Marcar na planta"}
        </button>
      </section>
    );
  }

  return (
    <section className={`cartao ${estilosPlanta.quadro}`} aria-labelledby="titulo-marcar-ponto">
      <h2 id="titulo-marcar-ponto" className={estilosPlanta.subtitulo}>
        Toque na planta onde fica o extintor {codExtintor}
      </h2>
      {erro && (
        <p className="aviso aviso-erro" role="alert">
          {erro}
        </p>
      )}
      <VisorPlanta urlImagem="/api/planta-baixa" alt="Planta baixa do campus" aoTocar={setPonto}>
        {ponto && (
          <button
            type="button"
            data-arrastavel
            className={`${estilosPlanta.marcador} ${estilosPlanta.marcadorNovo}`}
            style={estiloPosicao(ponto)}
            aria-label={`Ponto do extintor ${codExtintor}. Use as setas para ajustar.`}
            onKeyDown={aoTeclar}
          />
        )}
      </VisorPlanta>
      <p className={estilosPlanta.legenda}>
        Toque para marcar; arraste o marcador para ajustar. Use o zoom (+ ou dois dedos) para mais precisão.
      </p>
      <div className={estilosPlanta.acoesPosicao}>
        <button
          type="button"
          className="botao botao-secundario"
          onClick={() => {
            setPonto(null);
            setErro(null);
            setEstado({ etapa: "convite" });
          }}
        >
          Cancelar
        </button>
        <button type="button" className="botao botao-primario" disabled={!ponto || salvando} onClick={confirmar}>
          {salvando ? "Salvando…" : "Confirmar ponto"}
        </button>
      </div>
    </section>
  );
}

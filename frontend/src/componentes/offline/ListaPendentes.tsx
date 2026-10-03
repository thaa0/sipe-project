"use client";

import { useCallback, useEffect, useState } from "react";

import { useConectado } from "@/lib/conexao";
import { formatarDataHora } from "@/lib/formatacao";
import {
  formatarTempoRestante,
  listarPendentes,
  rotuloIdentificador,
  tempoRestanteMs,
  type InspecaoPendente,
} from "@/lib/offline/pendentes";
import { EVENTO_FILA, sincronizarPendentes, useSincronizacao } from "@/lib/offline/sincronizacao";

import { TituloPagina } from "../TituloPagina";
import estilos from "./ListaPendentes.module.css";
import { ResumoSincronizacao } from "./ResumoSincronizacao";

const NOME_STATUS: Record<InspecaoPendente["sync_status"], string> = {
  pendente: "Aguardando envio",
  enviando: "Enviando…",
  sincronizado: "Enviada",
  erro: "Erro no envio",
};

/**
 * Inspeções salvas no aparelho que ainda não foram enviadas (SIPE-23), com o prazo de 24 horas, e o envio manual
 * (SIPE-24).
 */
export function ListaPendentes() {
  const conectado = useConectado();
  const { sincronizando } = useSincronizacao();
  const [pendentes, setPendentes] = useState<InspecaoPendente[] | null>(null);
  const [agora, setAgora] = useState(() => new Date());

  const carregar = useCallback(() => {
    listarPendentes().then(setPendentes, () => setPendentes([]));
  }, []);

  useEffect(() => {
    carregar();
    const temporizador = setInterval(() => setAgora(new Date()), 60_000);
    window.addEventListener(EVENTO_FILA, carregar);
    return () => {
      clearInterval(temporizador);
      window.removeEventListener(EVENTO_FILA, carregar);
    };
  }, [carregar]);

  const naFila = pendentes?.filter((p) => p.sync_status !== "sincronizado") ?? [];

  return (
    <>
      <TituloPagina
        titulo="Pendentes de sincronização"
        descricao={
          naFila.length === 0
            ? undefined
            : `${naFila.length} ${naFila.length === 1 ? "inspeção salva" : "inspeções salvas"} neste aparelho`
        }
        acao={
          naFila.length > 0 ? (
            <button
              type="button"
              className="botao botao-primario"
              disabled={!conectado || sincronizando}
              onClick={() => void sincronizarPendentes()}
            >
              {sincronizando ? "Enviando…" : "Sincronizar agora"}
            </button>
          ) : undefined
        }
      />
      <ResumoSincronizacao />
      {!conectado && naFila.length > 0 && (
        <p className="texto-auxiliar">Sem internet: o envio acontece sozinho quando a conexão voltar.</p>
      )}
      {pendentes === null ? (
        <p className="texto-auxiliar">Carregando…</p>
      ) : naFila.length === 0 ? (
        <p className="cartao texto-auxiliar">Nenhuma inspeção aguardando envio.</p>
      ) : (
        <>
          <p className="aviso aviso-alerta">
            Fique online antes que o prazo acabe: depois de 24 horas, a inspeção é apagada do aparelho.
          </p>
          <ul className={estilos.lista}>
            {naFila.map((p) => (
              <li key={p.id_local} className={`cartao ${estilos.item}`}>
                <span className={estilos.identificador}>
                  {rotuloIdentificador(p.origem_identificador, p.identificador_extintor)}
                </span>
                <span className={estilos.status}>{NOME_STATUS[p.sync_status]}</span>
                <span className="texto-auxiliar">Inspecionado em {formatarDataHora(p.data_inspecao)}</span>
                <span className={estilos.prazo}>
                  Prazo para enviar: {formatarTempoRestante(tempoRestanteMs(p, agora))}
                </span>
                {p.erro_msg && <span className="erro-campo">{p.erro_msg}</span>}
              </li>
            ))}
          </ul>
        </>
      )}
    </>
  );
}

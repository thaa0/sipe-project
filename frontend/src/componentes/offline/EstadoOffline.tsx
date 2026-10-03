"use client";

import Link from "next/link";
import { useCallback, useEffect, useState } from "react";

import { useConectado } from "@/lib/conexao";
import { listarPendentes, removerExpiradas } from "@/lib/offline/pendentes";
import { EVENTO_FILA, sincronizarPendentes, useSincronizacao } from "@/lib/offline/sincronizacao";

import estilos from "./EstadoOffline.module.css";
import { ResumoSincronizacao } from "./ResumoSincronizacao";

export { EVENTO_FILA };
const CHAVE_EXPIRADAS = "sipe-pendentes-expiradas";
const INTERVALO_MS = 5 * 60 * 1000;

function lerExpiradas(): number {
  try {
    return Number(localStorage.getItem(CHAVE_EXPIRADAS) ?? 0);
  } catch {
    return 0;
  }
}

/**
 * Faixa do Inspetor (SIPE-23/24): mostra quando está sem internet e quantas inspeções aguardam envio, apaga as que
 * passaram de 24 h (ao abrir o app e a cada 5 minutos) e sincroniza ao abrir o app e quando a conexão volta.
 */
export function EstadoOffline() {
  const conectado = useConectado();
  const { sincronizando, resumo } = useSincronizacao();
  const [pendentes, setPendentes] = useState(0);
  const [expiradas, setExpiradas] = useState(0);

  const atualizar = useCallback(async () => {
    try {
      const apagadas = await removerExpiradas();
      if (apagadas > 0) {
        try {
          localStorage.setItem(CHAVE_EXPIRADAS, String(lerExpiradas() + apagadas));
        } catch {
          // sem localStorage: o aviso aparece só nesta tela
        }
      }
      setExpiradas(lerExpiradas() || apagadas);
      setPendentes((await listarPendentes()).filter((p) => p.sync_status !== "sincronizado").length);
    } catch {
      // IndexedDB indisponível (navegação privada antiga): o modo offline não funciona, mas o app segue online.
    }
  }, []);

  // Ao abrir o app e sempre que a conexão volta (evento online), envia o que estiver na fila.
  useEffect(() => {
    if (conectado) {
      sincronizarPendentes().catch(() => undefined);
    }
  }, [conectado]);

  useEffect(() => {
    // Sincroniza com sistemas externos (IndexedDB e localStorage); o setState só ocorre após a leitura assíncrona.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    void atualizar();
    const temporizador = setInterval(() => void atualizar(), INTERVALO_MS);
    window.addEventListener(EVENTO_FILA, atualizar);
    return () => {
      clearInterval(temporizador);
      window.removeEventListener(EVENTO_FILA, atualizar);
    };
  }, [atualizar]);

  function dispensarAviso() {
    try {
      localStorage.removeItem(CHAVE_EXPIRADAS);
    } catch {
      // ignora
    }
    setExpiradas(0);
  }

  if (conectado && pendentes === 0 && expiradas === 0 && !sincronizando && !resumo) {
    return null;
  }
  return (
    <div className={estilos.faixa}>
      {expiradas > 0 && (
        <div className="aviso aviso-erro" role="alert">
          <span>
            {expiradas === 1
              ? "1 inspeção pendente foi apagada"
              : `${expiradas} inspeções pendentes foram apagadas`}{" "}
            porque passou de 24 horas sem sincronizar. Refaça a inspeção desses extintores.
          </span>
          <button type="button" className="botao botao-secundario" onClick={dispensarAviso}>
            Entendi
          </button>
        </div>
      )}
      <ResumoSincronizacao />
      {(!conectado || pendentes > 0 || sincronizando) && (
        <p className={estilos.estado} role="status">
          {!conectado && <span className={estilos.semRede}>Sem internet</span>}
          {sincronizando && <span>Enviando inspeções…</span>}
          {pendentes > 0 && !sincronizando && (
            <Link href="/inspecoes/pendentes" className={estilos.pendentes}>
              {pendentes === 1 ? "1 inspeção aguardando envio" : `${pendentes} inspeções aguardando envio`}
            </Link>
          )}
        </p>
      )}
    </div>
  );
}

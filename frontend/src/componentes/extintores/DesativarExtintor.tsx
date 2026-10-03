"use client";

import { useState } from "react";

import { chamarApi, ErroApi } from "@/lib/cliente/api";
import type { Extintor } from "@/lib/cliente/modelos";

import { DialogoConfirmacao } from "../DialogoConfirmacao";

type Props = {
  extintor: Pick<Extintor, "id_extintor" | "cod_extintor">;
  aoDesativar: (extintor: Extintor) => void;
  /** Aparência do gatilho: botão inteiro (detalhe) ou compacto (linha da lista). */
  compacto?: boolean;
};

/**
 * Desativação do extintor (SIPE-14), sempre com confirmação. Não há reativação no MVP.
 */
export function DesativarExtintor({ extintor, aoDesativar, compacto = false }: Props) {
  const [confirmando, setConfirmando] = useState(false);
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  async function desativar() {
    setConfirmando(false);
    setEnviando(true);
    setErro(null);
    try {
      aoDesativar(await chamarApi<Extintor>(`extintores/${extintor.id_extintor}/desativar`, { method: "POST" }));
    } catch (e) {
      setErro(e instanceof ErroApi ? e.message : "Não foi possível desativar.");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <>
      <button
        type="button"
        className={compacto ? "botao botao-secundario" : "botao botao-secundario botao-bloco"}
        onClick={() => setConfirmando(true)}
        disabled={enviando}
        aria-label={`Desativar ${extintor.cod_extintor}`}
        style={{ color: "var(--erro)" }}
      >
        {enviando ? "Desativando…" : "Desativar"}
      </button>
      {erro && (
        <p role="alert" className="aviso aviso-erro" style={{ margin: "8px 0 0" }}>
          {erro}
        </p>
      )}
      <DialogoConfirmacao
        aberto={confirmando}
        titulo={`Desativar ${extintor.cod_extintor}?`}
        mensagem="O extintor sai das listagens e dos alertas e não aceita novas inspeções nem ocorrências. O histórico é mantido. Esta ação não pode ser desfeita pelo sistema."
        textoConfirmar="Desativar"
        aoConfirmar={desativar}
        aoCancelar={() => setConfirmando(false)}
      />
    </>
  );
}

"use client";

import { useEffect, useRef } from "react";

type Props = {
  aberto: boolean;
  titulo: string;
  mensagem: string;
  textoConfirmar: string;
  aoConfirmar: () => void;
  aoCancelar: () => void;
};

/** Confirmação modal com o elemento nativo <dialog>. */
export function DialogoConfirmacao({ aberto, titulo, mensagem, textoConfirmar, aoConfirmar, aoCancelar }: Props) {
  const dialogo = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const elemento = dialogo.current;
    if (!elemento) return;
    // jsdom (testes) não implementa showModal/close; nesse caso, usa o atributo open.
    if (aberto && !elemento.open) {
      if (typeof elemento.showModal === "function") elemento.showModal();
      else elemento.setAttribute("open", "");
    }
    if (!aberto && elemento.open) {
      if (typeof elemento.close === "function") elemento.close();
      else elemento.removeAttribute("open");
    }
  }, [aberto]);

  return (
    <dialog
      ref={dialogo}
      aria-labelledby="dialogo-titulo"
      onCancel={(e) => {
        e.preventDefault();
        aoCancelar();
      }}
      style={{
        width: "min(420px, calc(100vw - 32px))",
        border: "none",
        borderRadius: 12,
        padding: 20,
        background: "var(--superficie)",
        color: "var(--texto)",
        boxShadow: "0 12px 40px rgb(0 0 0 / 0.25)",
      }}
    >
      {aberto && (
        <div style={{ display: "grid", gap: 12 }}>
          <h2 id="dialogo-titulo" style={{ fontSize: "1.15rem" }}>
            {titulo}
          </h2>
          <p style={{ margin: 0, color: "var(--texto-suave)" }}>{mensagem}</p>
          <div style={{ display: "flex", gap: 8, justifyContent: "flex-end", flexWrap: "wrap" }}>
            <button type="button" className="botao botao-secundario" onClick={aoCancelar}>
              Cancelar
            </button>
            <button type="button" className="botao botao-primario" onClick={aoConfirmar}>
              {textoConfirmar}
            </button>
          </div>
        </div>
      )}
    </dialog>
  );
}

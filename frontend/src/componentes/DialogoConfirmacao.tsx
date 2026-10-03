"use client";

import { useEffect, useRef } from "react";

import estilos from "./DialogoConfirmacao.module.css";

type Props = {
  aberto: boolean;
  titulo: string;
  mensagem: string;
  textoConfirmar: string;
  aoConfirmar: () => void;
  aoCancelar: () => void;
};

/** Confirmação modal com o elemento nativo <dialog>. Hoje só confirma ações destrutivas (desativar). */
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
      className={estilos.dialogo}
    >
      {aberto && (
        <div className={estilos.corpo}>
          <h2 id="dialogo-titulo">{titulo}</h2>
          <p>{mensagem}</p>
          <div className={estilos.acoes}>
            <button type="button" className="botao botao-secundario" onClick={aoCancelar}>
              Cancelar
            </button>
            <button type="button" className="botao botao-perigo" onClick={aoConfirmar}>
              {textoConfirmar}
            </button>
          </div>
        </div>
      )}
    </dialog>
  );
}

"use client";

import { useEffect } from "react";

import { IconeAlerta, IconeRecarregar } from "@/componentes/Icones";

import estilos from "./app.module.css";

/** Falha inesperada ao carregar uma página (ex.: API fora do ar). 401/403 continuam redirecionando. */
export default function ErroPagina({ error, retry }: { error: Error & { digest?: string }; retry: () => void }) {
  useEffect(() => {
    console.error(error);
  }, [error]);

  return (
    <div className={`cartao ${estilos.erro}`} role="alert">
      <span className={estilos.erroIcone}>
        <IconeAlerta />
      </span>
      <h1>Não foi possível carregar esta página</h1>
      <p>O sistema pode estar indisponível ou sua conexão caiu. Seus dados não foram alterados.</p>
      <button type="button" className="botao botao-primario" onClick={() => retry()}>
        <IconeRecarregar width={20} height={20} />
        Tentar novamente
      </button>
    </div>
  );
}

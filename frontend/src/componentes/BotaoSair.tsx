"use client";

import { useState } from "react";

import estilos from "./Cabecalho.module.css";
import { IconeSair } from "./Icones";

export function BotaoSair() {
  const [saindo, setSaindo] = useState(false);

  async function sair() {
    setSaindo(true);
    await fetch("/api/auth/logout", { method: "POST" }).catch(() => undefined);
    // Recarga completa de propósito: descarta o cache do roteador com páginas da sessão encerrada.
    // eslint-disable-next-line @next/next/no-location-assign-relative-destination
    window.location.assign("/login");
  }

  return (
    <button
      type="button"
      onClick={sair}
      disabled={saindo}
      aria-label="Sair"
      title="Sair"
      className={estilos.sair}
    >
      <IconeSair />
    </button>
  );
}

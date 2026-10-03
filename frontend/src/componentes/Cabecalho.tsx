import Link from "next/link";

import type { UsuarioLogado } from "@/lib/cliente/modelos";
import { NOME_PERFIL } from "@/lib/permissoes";

import { BotaoSair } from "./BotaoSair";
import estilos from "./Cabecalho.module.css";
import { IconeExtintorMenu } from "./Icones";

type Props = { usuario: UsuarioLogado; children: React.ReactNode };

export function Cabecalho({ usuario, children }: Props) {
  return (
    <header className={estilos.cabecalho}>
      <div className={estilos.barra}>
        <Link href="/" className={estilos.marca} aria-label="SIPE — início">
          <span className={estilos.logo}>
            <IconeExtintorMenu width={22} height={22} />
          </span>
          <span className={estilos.marcaTexto}>
            <strong>SIPE</strong>
            <small>Inspeção de extintores</small>
          </span>
        </Link>
        {children}
        <div className={estilos.usuario}>
          <span className={estilos.avatar} aria-hidden="true">
            {iniciais(usuario.nome)}
          </span>
          <span className={estilos.identificacao}>
            <strong>{usuario.nome}</strong>
            <span>{NOME_PERFIL[usuario.perfil]}</span>
          </span>
          <BotaoSair />
        </div>
      </div>
    </header>
  );
}

/** "Maria das Dores Lima" → "ML": só para o avatar (decorativo). */
function iniciais(nome: string): string {
  const partes = nome.trim().split(/\s+/);
  return ((partes[0]?.[0] ?? "") + (partes.length > 1 ? partes[partes.length - 1][0] : "")).toUpperCase();
}

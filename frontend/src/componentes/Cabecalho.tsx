import Link from "next/link";

import type { UsuarioLogado } from "@/lib/cliente/modelos";
import { NOME_PERFIL } from "@/lib/permissoes";

import { BotaoSair } from "./BotaoSair";
import estilos from "./Cabecalho.module.css";
import { IconeExtintor } from "./Icones";

type Props = { usuario: UsuarioLogado; children: React.ReactNode };

export function Cabecalho({ usuario, children }: Props) {
  return (
    <header className={estilos.cabecalho}>
      <div className={estilos.barra}>
        <Link href="/" className={estilos.marca} aria-label="SIPE — início">
          <span className={estilos.logo}>
            <IconeExtintor width={22} height={22} />
          </span>
          <span>SIPE</span>
        </Link>
        {children}
        <div className={estilos.usuario}>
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

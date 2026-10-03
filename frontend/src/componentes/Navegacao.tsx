"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

import { rotasDoPerfil, type Perfil } from "@/lib/permissoes";

import { ICONES_ROTA } from "./Icones";
import estilos from "./Navegacao.module.css";

/**
 * Menu por perfil: só mostra o que o perfil pode acessar (mesma matriz usada pelo proxy).
 * No celular é uma barra inferior; a partir de 768px fica no cabeçalho.
 */
export function Navegacao({ perfil }: { perfil: Perfil }) {
  const caminhoAtual = usePathname();
  return (
    <nav className={estilos.navegacao} aria-label="Menu principal">
      <ul>
        {rotasDoPerfil(perfil).map((rota) => {
          const Icone = ICONES_ROTA[rota.icone];
          const ativa = rota.caminho === "/" ? caminhoAtual === "/" : caminhoAtual.startsWith(rota.caminho);
          return (
            <li key={rota.caminho}>
              <Link href={rota.caminho} aria-current={ativa ? "page" : undefined}>
                <Icone />
                <span>{rota.rotuloMenu ?? rota.rotulo}</span>
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}

"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useEffect, useRef, useState } from "react";

import { rotasDoPerfil, type Perfil, type Rota } from "@/lib/permissoes";

import { ICONES_ROTA, IconeMaisMenu } from "./Icones";
import estilos from "./Navegacao.module.css";

/** No celular cabem 5 posições: com mais rotas, 4 ficam na barra e o resto vai para "Mais". */
const LIMITE_BARRA = 5;
const VISIVEIS_COM_MAIS = 4;

function ativa(rota: Rota, caminho: string): boolean {
  return rota.caminho === "/" ? caminho === "/" : caminho === rota.caminho || caminho.startsWith(rota.caminho + "/");
}

/**
 * Menu por perfil: só mostra o que o perfil pode acessar (mesma matriz usada pelo proxy).
 * No celular é uma barra inferior (com "Mais" quando necessário); a partir de 768px fica no cabeçalho.
 */
export function Navegacao({ perfil }: { perfil: Perfil }) {
  const caminhoAtual = usePathname();
  const rotas = rotasDoPerfil(perfil);
  const comMais = rotas.length > LIMITE_BARRA;
  const extras = comMais ? rotas.slice(VISIVEIS_COM_MAIS) : [];
  // Guarda a rota em que o menu foi aberto: ao navegar, ele fecha sozinho (estado derivado, sem efeito).
  const [abertoEm, setAbertoEm] = useState<string | null>(null);
  const maisAberto = abertoEm === caminhoAtual;
  const setMaisAberto = (aberto: boolean) => setAbertoEm(aberto ? caminhoAtual : null);
  const menu = useRef<HTMLLIElement>(null);

  useEffect(() => {
    if (!maisAberto) return;
    const fecharFora = (evento: PointerEvent) => {
      if (!menu.current?.contains(evento.target as Node)) setAbertoEm(null);
    };
    const fecharEsc = (evento: KeyboardEvent) => evento.key === "Escape" && setAbertoEm(null);
    document.addEventListener("pointerdown", fecharFora);
    document.addEventListener("keydown", fecharEsc);
    return () => {
      document.removeEventListener("pointerdown", fecharFora);
      document.removeEventListener("keydown", fecharEsc);
    };
  }, [maisAberto]);

  const link = (rota: Rota) => {
    const Icone = ICONES_ROTA[rota.icone];
    const atual = ativa(rota, caminhoAtual);
    return (
      <Link href={rota.caminho} aria-current={atual ? "page" : undefined}>
        {/* Item ativo com ícone preenchido: a marcação não depende só da cor. */}
        <Icone weight={atual ? "fill" : "regular"} />
        <span>{rota.rotuloMenu ?? rota.rotulo}</span>
      </Link>
    );
  };

  return (
    <nav className={estilos.navegacao} aria-label="Menu principal">
      <ul>
        {rotas.map((rota, indice) => (
          <li key={rota.caminho} className={comMais && indice >= VISIVEIS_COM_MAIS ? estilos.extra : undefined}>
            {link(rota)}
          </li>
        ))}
        {comMais && (
          <li ref={menu} className={estilos.mais}>
            <button
              type="button"
              aria-expanded={maisAberto}
              aria-controls="menu-mais"
              aria-current={extras.some((rota) => ativa(rota, caminhoAtual)) ? "page" : undefined}
              onClick={() => setMaisAberto(!maisAberto)}
            >
              <IconeMaisMenu />
              <span>Mais</span>
            </button>
            {maisAberto && (
              <ul id="menu-mais" className={estilos.menuMais} aria-label="Mais opções">
                {extras.map((rota) => (
                  <li key={rota.caminho}>{link(rota)}</li>
                ))}
              </ul>
            )}
          </li>
        )}
      </ul>
    </nav>
  );
}

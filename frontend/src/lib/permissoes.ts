/**
 * Matriz de rotas do app por perfil (espelha a matriz de permissões da API).
 * Usada pelo menu e pelo proxy. É só conveniência de navegação: a segurança real é a da API.
 */
export type Perfil = "admin" | "gestor" | "inspetor";

export const PERFIS: readonly Perfil[] = ["admin", "gestor", "inspetor"];

export type Rota = {
  caminho: string;
  rotulo: string;
  icone: "inicio" | "configuracoes" | "prazos" | "gestores" | "inspetores";
  perfis: readonly Perfil[];
};

export const ROTAS: readonly Rota[] = [
  { caminho: "/", rotulo: "Início", icone: "inicio", perfis: PERFIS },
  { caminho: "/configuracoes", rotulo: "Configurações", icone: "configuracoes", perfis: ["admin"] },
  { caminho: "/regras-vencimento", rotulo: "Prazos", icone: "prazos", perfis: ["admin", "gestor"] },
  { caminho: "/gestores", rotulo: "Gestores", icone: "gestores", perfis: ["admin"] },
  { caminho: "/inspetores", rotulo: "Inspetores", icone: "inspetores", perfis: ["gestor"] },
];

/** Rotas abertas a qualquer pessoa, com ou sem sessão. */
export const ROTAS_PUBLICAS: readonly string[] = ["/login", "/acesso-negado", "/offline"];

function rotaDe(caminho: string): Rota | undefined {
  return ROTAS.find((rota) =>
    rota.caminho === "/" ? caminho === "/" : caminho === rota.caminho || caminho.startsWith(rota.caminho + "/"),
  );
}

/**
 * Diz se o perfil pode abrir o caminho. Caminhos fora da matriz são liberados (o Next mostra 404).
 */
export function podeAcessar(perfil: Perfil, caminho: string): boolean {
  const rota = rotaDe(caminho);
  return rota === undefined || rota.perfis.includes(perfil);
}

export function rotasDoPerfil(perfil: Perfil): Rota[] {
  return ROTAS.filter((rota) => rota.perfis.includes(perfil));
}

export const NOME_PERFIL: Record<Perfil, string> = {
  admin: "Administrador",
  gestor: "Gestor",
  inspetor: "Inspetor",
};

/**
 * Matriz de rotas do app por perfil (espelha a matriz de permissões da API).
 * Usada pelo menu e pelo proxy. É só conveniência de navegação: a segurança real é a da API.
 */
export type Perfil = "admin" | "gestor" | "inspetor";

export const PERFIS: readonly Perfil[] = ["admin", "gestor", "inspetor"];

export type Rota = {
  caminho: string;
  rotulo: string;
  /** Rótulo curto para a barra de navegação, quando o rótulo não couber no celular. */
  rotuloMenu?: string;
  icone: "inicio" | "escanear" | "extintores" | "planta" | "configuracoes" | "prazos" | "gestores" | "inspetores" | "checklist";
  perfis: readonly Perfil[];
};

/** A ordem define o menu: no celular aparecem os 4 primeiros do perfil e o restante fica em "Mais". */
export const ROTAS: readonly Rota[] = [
  { caminho: "/", rotulo: "Início", icone: "inicio", perfis: PERFIS },
  { caminho: "/inspecoes/escanear", rotulo: "Escanear", icone: "escanear", perfis: ["inspetor"] },
  { caminho: "/extintores", rotulo: "Extintores", icone: "extintores", perfis: ["gestor"] },
  { caminho: "/planta", rotulo: "Planta", icone: "planta", perfis: ["admin", "gestor"] },
  { caminho: "/gestores", rotulo: "Gestores", icone: "gestores", perfis: ["admin"] },
  { caminho: "/inspetores", rotulo: "Inspetores", icone: "inspetores", perfis: ["gestor"] },
  { caminho: "/checklist", rotulo: "Checklist", icone: "checklist", perfis: ["admin", "gestor"] },
  { caminho: "/configuracoes", rotulo: "Configurações", rotuloMenu: "Ajustes", icone: "configuracoes", perfis: ["admin"] },
  { caminho: "/regras-vencimento", rotulo: "Prazos", icone: "prazos", perfis: ["admin", "gestor"] },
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

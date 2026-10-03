import "server-only";

/**
 * Cookies de sessão do BFF. Os tokens ficam só em cookies httpOnly: o JavaScript do navegador não os lê.
 */
export const COOKIE_ACCESS = "sipe_access";
export const COOKIE_REFRESH = "sipe_refresh";

/** Validade do cookie do refresh token (segundos). Deve acompanhar JWT_REFRESH_VALIDADE da API. */
const MAX_AGE_REFRESH = Number(process.env.SESSAO_MAX_AGE_SEGUNDOS ?? 7 * 24 * 60 * 60);

export type ParTokens = { access_token: string; refresh_token: string };

type OpcoesCookie = {
  httpOnly: true;
  secure: boolean;
  sameSite: "lax";
  path: string;
  maxAge: number;
};

function opcoes(maxAge: number): OpcoesCookie {
  return {
    httpOnly: true,
    secure: process.env.COOKIE_SECURE !== "false",
    sameSite: "lax",
    path: "/",
    maxAge,
  };
}

type GravadorCookies = { set(nome: string, valor: string, opcoes: OpcoesCookie): unknown };

export function gravarTokens(cookies: GravadorCookies, tokens: ParTokens): void {
  cookies.set(COOKIE_ACCESS, tokens.access_token, opcoes(MAX_AGE_REFRESH));
  cookies.set(COOKIE_REFRESH, tokens.refresh_token, opcoes(MAX_AGE_REFRESH));
}

export function apagarTokens(cookies: GravadorCookies): void {
  cookies.set(COOKIE_ACCESS, "", opcoes(0));
  cookies.set(COOKIE_REFRESH, "", opcoes(0));
}

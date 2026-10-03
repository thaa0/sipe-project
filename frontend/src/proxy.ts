import { NextResponse, type NextRequest } from "next/server";

import { podeAcessar, ROTAS_PUBLICAS, type Perfil } from "@/lib/permissoes";
import { lerClaims, renovarTokens, tokenExpirado } from "@/lib/servidor/api-sipe";
import { apagarTokens, COOKIE_ACCESS, COOKIE_REFRESH, gravarTokens } from "@/lib/servidor/sessao-cookies";

/**
 * Guarda das páginas: renova a sessão quando o access token venceu, manda para o login quem não tem sessão
 * e mostra "acesso negado" para rotas fora do perfil. A segurança real continua na API.
 */
export async function proxy(requisicao: NextRequest) {
  const { pathname, search } = requisicao.nextUrl;
  const publica = ROTAS_PUBLICAS.includes(pathname);
  let access = requisicao.cookies.get(COOKIE_ACCESS)?.value;
  const refresh = requisicao.cookies.get(COOKIE_REFRESH)?.value;

  let renovados = null;
  if (tokenExpirado(access) && refresh) {
    renovados = await renovarTokens(refresh);
    access = renovados?.access_token;
  }
  const sessaoValida = !tokenExpirado(access, 0);

  if (!sessaoValida) {
    if (publica) {
      return NextResponse.next();
    }
    const login = new URL("/login", requisicao.url);
    if (pathname !== "/") {
      login.searchParams.set("destino", pathname + search);
    }
    const resposta = NextResponse.redirect(login);
    if (access || refresh) {
      apagarTokens(resposta.cookies);
    }
    return resposta;
  }

  if (pathname === "/login") {
    return NextResponse.redirect(new URL("/", requisicao.url));
  }

  const perfil = lerClaims(access)?.perfil as Perfil | undefined;
  const resposta = perfil && podeAcessar(perfil, pathname)
    ? NextResponse.next(renovados ? { request: { headers: comCookieAtualizado(requisicao, access!) } } : undefined)
    : NextResponse.rewrite(new URL("/acesso-negado", requisicao.url));
  if (renovados) {
    gravarTokens(resposta.cookies, renovados);
  }
  return resposta;
}

/** Faz a renderização desta mesma requisição já enxergar o access token renovado. */
function comCookieAtualizado(requisicao: NextRequest, access: string): Headers {
  requisicao.cookies.set(COOKIE_ACCESS, access);
  const cabecalhos = new Headers(requisicao.headers);
  cabecalhos.set("cookie", requisicao.cookies.toString());
  return cabecalhos;
}

export const config = {
  matcher: ["/((?!api|_next/static|_next/image|favicon.ico|manifest.webmanifest|sw.js|icones/).*)"],
};

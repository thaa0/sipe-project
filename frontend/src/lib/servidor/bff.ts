import "server-only";

import { NextResponse, type NextRequest } from "next/server";

import { renovarTokens, tokenExpirado, urlApi } from "./api-sipe";
import { apagarTokens, COOKIE_ACCESS, COOKIE_REFRESH, gravarTokens, type ParTokens } from "./sessao-cookies";

/** Rotas de autenticação que têm handler próprio no BFF e não passam pelo repasse genérico. */
const ROTAS_BLOQUEADAS = new Set(["auth/login", "auth/refresh"]);
const CABECALHOS_REPASSADOS = ["content-type", "accept"];
const CABECALHOS_DEVOLVIDOS = ["content-type", "content-disposition"];

export function erroBff(status: number, codigo: string, mensagem: string): NextResponse {
  return NextResponse.json({ codigo, mensagem, detalhes: [] }, { status });
}

/**
 * Repassa a requisição do navegador para a API, levando o access token do cookie.
 * Se o token estiver vencido (ou a API responder 401), renova uma única vez com o refresh token e repete.
 */
export async function repassar(requisicao: NextRequest, caminho: string[]): Promise<NextResponse> {
  const destino = caminho.join("/");
  if (ROTAS_BLOQUEADAS.has(destino)) {
    return erroBff(404, "NAO_ENCONTRADO", "Recurso não encontrado.");
  }

  const refresh = requisicao.cookies.get(COOKIE_REFRESH)?.value;
  let access = requisicao.cookies.get(COOKIE_ACCESS)?.value;
  let renovados: ParTokens | null = null;
  let jaTentouRenovar = false;

  if (refresh && tokenExpirado(access)) {
    jaTentouRenovar = true;
    renovados = await renovarTokens(refresh);
    access = renovados?.access_token ?? access;
  }

  const corpo = ["GET", "HEAD"].includes(requisicao.method) ? undefined : await requisicao.arrayBuffer();
  const chamar = (token: string | undefined) =>
    fetch(urlApi(destino) + requisicao.nextUrl.search, {
      method: requisicao.method,
      headers: cabecalhosParaApi(requisicao, token),
      body: corpo,
      cache: "no-store",
    });

  let resposta: Response;
  try {
    resposta = await chamar(access);
    if (resposta.status === 401 && refresh && !jaTentouRenovar) {
      jaTentouRenovar = true;
      renovados = await renovarTokens(refresh);
      if (renovados) {
        resposta = await chamar(renovados.access_token);
      }
    }
  } catch {
    return erroBff(503, "API_INDISPONIVEL", "O sistema está indisponível no momento. Tente novamente.");
  }

  const saida = new NextResponse(resposta.status === 204 ? null : await resposta.arrayBuffer(), {
    status: resposta.status,
    headers: cabecalhosParaNavegador(resposta),
  });
  if (renovados) {
    gravarTokens(saida.cookies, renovados);
  } else if (resposta.status === 401 && (refresh || access)) {
    apagarTokens(saida.cookies);
  }
  return saida;
}

function cabecalhosParaApi(requisicao: NextRequest, token: string | undefined): Headers {
  const cabecalhos = new Headers();
  for (const nome of CABECALHOS_REPASSADOS) {
    const valor = requisicao.headers.get(nome);
    if (valor) {
      cabecalhos.set(nome, valor);
    }
  }
  if (token) {
    cabecalhos.set("authorization", `Bearer ${token}`);
  }
  return cabecalhos;
}

function cabecalhosParaNavegador(resposta: Response): Headers {
  const cabecalhos = new Headers({ "cache-control": "no-store" });
  for (const nome of CABECALHOS_DEVOLVIDOS) {
    const valor = resposta.headers.get(nome);
    if (valor) {
      cabecalhos.set(nome, valor);
    }
  }
  return cabecalhos;
}

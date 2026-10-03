import { NextResponse, type NextRequest } from "next/server";

import { urlApi } from "@/lib/servidor/api-sipe";
import { apagarTokens, COOKIE_ACCESS } from "@/lib/servidor/sessao-cookies";

/**
 * Logout: avisa a API (stateless) e remove os cookies de sessão.
 */
export async function POST(requisicao: NextRequest) {
  const access = requisicao.cookies.get(COOKIE_ACCESS)?.value;
  if (access) {
    await fetch(urlApi("auth/logout"), {
      method: "POST",
      headers: { authorization: `Bearer ${access}` },
      cache: "no-store",
    }).catch(() => undefined);
  }
  const saida = new NextResponse(null, { status: 204 });
  apagarTokens(saida.cookies);
  return saida;
}

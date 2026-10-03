import { NextResponse, type NextRequest } from "next/server";

import { urlApi } from "@/lib/servidor/api-sipe";
import { erroBff } from "@/lib/servidor/bff";
import { gravarTokens } from "@/lib/servidor/sessao-cookies";

/**
 * Login pelo BFF: os tokens vão para cookies httpOnly e o navegador recebe só os dados do usuário.
 */
export async function POST(requisicao: NextRequest) {
  let resposta: Response;
  try {
    resposta = await fetch(urlApi("auth/login"), {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: await requisicao.text(),
      cache: "no-store",
    });
  } catch {
    return erroBff(503, "API_INDISPONIVEL", "O sistema está indisponível no momento. Tente novamente.");
  }

  const corpo = await resposta.json().catch(() => null);
  if (!resposta.ok || !corpo) {
    return NextResponse.json(corpo ?? { codigo: "ERRO_INTERNO", mensagem: "Erro inesperado.", detalhes: [] }, {
      status: resposta.status,
    });
  }
  const saida = NextResponse.json({ usuario: corpo.usuario });
  gravarTokens(saida.cookies, corpo);
  return saida;
}

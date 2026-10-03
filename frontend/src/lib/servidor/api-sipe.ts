import "server-only";

import type { ParTokens } from "./sessao-cookies";

/**
 * Acesso do servidor Next (BFF) à API Spring Boot.
 */
export function urlApi(caminho: string): string {
  const base = (process.env.API_URL ?? "http://localhost:8080").replace(/\/$/, "");
  return `${base}/api/v1/${caminho.replace(/^\//, "")}`;
}

export async function renovarTokens(refreshToken: string | undefined): Promise<ParTokens | null> {
  if (!refreshToken) {
    return null;
  }
  try {
    const resposta = await fetch(urlApi("auth/refresh"), {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({ refresh_token: refreshToken }),
      cache: "no-store",
    });
    return resposta.ok ? ((await resposta.json()) as ParTokens) : null;
  } catch {
    return null;
  }
}

/**
 * Lê as claims de um JWT sem verificar a assinatura. Só para decisões de navegação (expiração e perfil);
 * quem valida o token de verdade é a API.
 */
export function lerClaims(token: string | undefined): { exp?: number; perfil?: string; sub?: string } | null {
  if (!token) {
    return null;
  }
  try {
    const payload = token.split(".")[1];
    return JSON.parse(Buffer.from(payload, "base64url").toString("utf8"));
  } catch {
    return null;
  }
}

/** Considera expirado com folga, para não enviar à API um token prestes a vencer. */
export function tokenExpirado(token: string | undefined, folgaSegundos = 30): boolean {
  const exp = lerClaims(token)?.exp;
  return typeof exp !== "number" || exp * 1000 <= Date.now() + folgaSegundos * 1000;
}

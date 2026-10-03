import "server-only";

import { cookies } from "next/headers";
import { redirect } from "next/navigation";

import type { UsuarioLogado } from "@/lib/cliente/modelos";

import { urlApi } from "./api-sipe";
import { COOKIE_ACCESS } from "./sessao-cookies";

/**
 * GET autenticado na API a partir de um Server Component. O proxy já garantiu um access token válido.
 */
export async function buscarNaApi<T>(caminho: string): Promise<T> {
  const access = (await cookies()).get(COOKIE_ACCESS)?.value;
  const resposta = await fetch(urlApi(caminho), {
    headers: { authorization: `Bearer ${access}`, accept: "application/json" },
    cache: "no-store",
  });
  if (resposta.status === 401) redirect("/login");
  if (resposta.status === 403) redirect("/acesso-negado");
  if (!resposta.ok) throw new Error(`API respondeu ${resposta.status} em ${caminho}`);
  return (await resposta.json()) as T;
}

/** Como buscarNaApi, mas devolve null quando o recurso não existe (404). */
export async function buscarNaApiOpcional<T>(caminho: string): Promise<T | null> {
  const access = (await cookies()).get(COOKIE_ACCESS)?.value;
  const resposta = await fetch(urlApi(caminho), {
    headers: { authorization: `Bearer ${access}`, accept: "application/json" },
    cache: "no-store",
  });
  if (resposta.status === 404) return null;
  if (resposta.status === 401) redirect("/login");
  if (resposta.status === 403) redirect("/acesso-negado");
  if (!resposta.ok) throw new Error(`API respondeu ${resposta.status} em ${caminho}`);
  return (await resposta.json()) as T;
}

export function obterUsuarioLogado(): Promise<UsuarioLogado> {
  return buscarNaApi<UsuarioLogado>("auth/me");
}

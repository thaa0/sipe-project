import { vi } from "vitest";

export const json = (corpo: unknown, status = 200) =>
  new Response(JSON.stringify(corpo), { status, headers: { "content-type": "application/json" } });

export const erroApi = (status: number, codigo: string, mensagem: string, detalhes: unknown[] = []) =>
  json({ codigo, mensagem, detalhes }, status);

export function mockFetch() {
  const fetchMock = vi.fn();
  vi.stubGlobal("fetch", fetchMock);
  return fetchMock;
}

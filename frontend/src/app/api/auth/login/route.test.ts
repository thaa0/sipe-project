// @vitest-environment node
import { NextRequest } from "next/server";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { POST } from "./route";

const fetchMock = vi.fn();

beforeEach(() => {
  vi.stubEnv("API_URL", "http://api.teste:8080");
  vi.stubGlobal("fetch", fetchMock);
  fetchMock.mockReset();
});

const login = () =>
  POST(
    new NextRequest("http://localhost/api/auth/login", {
      method: "POST",
      body: JSON.stringify({ email: "a@ifba.edu.br", senha: "x" }),
    }),
  );

describe("POST /api/auth/login", () => {
  it("grava os tokens só em cookies httpOnly, Secure e SameSite=Lax e devolve apenas o usuário", async () => {
    const usuario = { id_usuario: "1", nome: "Ana", perfil: "admin" };
    fetchMock.mockResolvedValueOnce(
      Response.json({ access_token: "token-a", refresh_token: "token-r", usuario }),
    );

    const resposta = await login();

    expect(resposta.status).toBe(200);
    const corpo = await resposta.json();
    expect(corpo).toEqual({ usuario });
    expect(JSON.stringify(corpo)).not.toContain("token-");

    const setCookies = resposta.headers.getSetCookie();
    expect(setCookies).toHaveLength(2);
    for (const cookie of setCookies) {
      expect(cookie).toMatch(/HttpOnly/i);
      expect(cookie).toMatch(/Secure/i);
      expect(cookie).toMatch(/SameSite=lax/i);
      expect(cookie).toMatch(/Path=\//i);
    }
    expect(setCookies.join()).toContain("sipe_access=token-a");
    expect(setCookies.join()).toContain("sipe_refresh=token-r");
  });

  it("repassa o 401 de credenciais inválidas sem gravar cookies", async () => {
    fetchMock.mockResolvedValueOnce(
      Response.json({ codigo: "CREDENCIAIS_INVALIDAS", mensagem: "Credenciais inválidas.", detalhes: [] }, { status: 401 }),
    );

    const resposta = await login();

    expect(resposta.status).toBe(401);
    expect((await resposta.json()).codigo).toBe("CREDENCIAIS_INVALIDAS");
    expect(resposta.headers.getSetCookie()).toHaveLength(0);
  });

  it("API fora do ar vira 503", async () => {
    fetchMock.mockRejectedValueOnce(new TypeError("fetch failed"));

    expect((await login()).status).toBe(503);
  });
});

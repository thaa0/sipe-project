// @vitest-environment node
import { NextRequest } from "next/server";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { jwtFalso } from "../../../testes/jwt";

import { repassar } from "./bff";

const API = "http://api.teste:8080";
const fetchMock = vi.fn();

beforeEach(() => {
  vi.stubEnv("API_URL", API);
  vi.stubGlobal("fetch", fetchMock);
  fetchMock.mockReset();
});

function requisicao(url: string, init: { method?: string; body?: string; cookies?: Record<string, string> } = {}) {
  const cookie = Object.entries(init.cookies ?? {}).map(([k, v]) => `${k}=${v}`).join("; ");
  return new NextRequest(`http://localhost${url}`, {
    method: init.method ?? "GET",
    body: init.body,
    headers: { cookie, "content-type": "application/json" },
  });
}

const json = (corpo: unknown, status = 200) =>
  new Response(JSON.stringify(corpo), { status, headers: { "content-type": "application/json" } });

describe("repasse do BFF para a API", () => {
  it("repassa método, corpo, query, token do cookie e devolve status e corpo da API", async () => {
    const access = jwtFalso({});
    fetchMock.mockResolvedValueOnce(json({ id_usuario: "1" }, 201));

    const resposta = await repassar(
      requisicao("/api/gestores?pagina=2", { method: "POST", body: '{"nome":"Ana"}', cookies: { sipe_access: access } }),
      ["gestores"],
    );

    expect(resposta.status).toBe(201);
    expect(await resposta.json()).toEqual({ id_usuario: "1" });
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe(`${API}/api/v1/gestores?pagina=2`);
    expect(init.method).toBe("POST");
    expect(new TextDecoder().decode(init.body)).toBe('{"nome":"Ana"}');
    expect(init.headers.get("authorization")).toBe(`Bearer ${access}`);
    expect(init.headers.get("content-type")).toBe("application/json");
  });

  it("repassa /api/saude para /api/v1/saude sem sessão", async () => {
    fetchMock.mockResolvedValueOnce(json({ status: "ok" }));

    const resposta = await repassar(requisicao("/api/saude"), ["saude"]);

    expect(resposta.status).toBe(200);
    expect(fetchMock.mock.calls[0][0]).toBe(`${API}/api/v1/saude`);
    expect(fetchMock.mock.calls[0][1].headers.has("authorization")).toBe(false);
  });

  it("access vencido: renova antes, repete com o novo token e grava os cookies novos", async () => {
    const vencido = jwtFalso({ expEmSegundos: -60 });
    const novo = jwtFalso({});
    fetchMock
      .mockResolvedValueOnce(json({ access_token: novo, refresh_token: "refresh-novo" }))
      .mockResolvedValueOnce(json([]));

    const resposta = await repassar(
      requisicao("/api/gestores", { cookies: { sipe_access: vencido, sipe_refresh: "refresh-velho" } }),
      ["gestores"],
    );

    expect(resposta.status).toBe(200);
    expect(fetchMock.mock.calls[0][0]).toBe(`${API}/api/v1/auth/refresh`);
    expect(JSON.parse(fetchMock.mock.calls[0][1].body)).toEqual({ refresh_token: "refresh-velho" });
    expect(fetchMock.mock.calls[1][1].headers.get("authorization")).toBe(`Bearer ${novo}`);
    expect(resposta.cookies.get("sipe_access")?.value).toBe(novo);
    expect(resposta.cookies.get("sipe_refresh")?.value).toBe("refresh-novo");
  });

  it("API responde 401: renova uma única vez e repete a chamada", async () => {
    const novo = jwtFalso({});
    fetchMock
      .mockResolvedValueOnce(json({ codigo: "TOKEN_EXPIRADO" }, 401))
      .mockResolvedValueOnce(json({ access_token: novo, refresh_token: "r2" }))
      .mockResolvedValueOnce(json({ ok: true }));

    const resposta = await repassar(
      requisicao("/api/configuracao", { cookies: { sipe_access: jwtFalso({}), sipe_refresh: "r1" } }),
      ["configuracao"],
    );

    expect(resposta.status).toBe(200);
    expect(fetchMock).toHaveBeenCalledTimes(3);
  });

  it("renovação falha: devolve 401 e apaga os cookies de sessão", async () => {
    fetchMock
      .mockResolvedValueOnce(json({ codigo: "TOKEN_EXPIRADO" }, 401))
      .mockResolvedValueOnce(json({ codigo: "TOKEN_INVALIDO" }, 401));

    const resposta = await repassar(
      requisicao("/api/configuracao", { cookies: { sipe_access: jwtFalso({}), sipe_refresh: "r1" } }),
      ["configuracao"],
    );

    expect(resposta.status).toBe(401);
    expect(fetchMock).toHaveBeenCalledTimes(2);
    expect(resposta.cookies.get("sipe_access")?.value).toBe("");
    expect(resposta.cookies.get("sipe_refresh")?.value).toBe("");
  });

  it("não expõe login nem refresh pelo repasse genérico", async () => {
    const resposta = await repassar(requisicao("/api/auth/refresh", { method: "POST", body: "{}" }), ["auth", "refresh"]);

    expect(resposta.status).toBe(404);
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("API fora do ar vira 503 no formato de erro padrão", async () => {
    fetchMock.mockRejectedValueOnce(new TypeError("fetch failed"));

    const resposta = await repassar(requisicao("/api/saude"), ["saude"]);

    expect(resposta.status).toBe(503);
    expect((await resposta.json()).codigo).toBe("API_INDISPONIVEL");
  });
});

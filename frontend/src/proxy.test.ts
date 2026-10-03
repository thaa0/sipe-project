// @vitest-environment node
import { NextRequest } from "next/server";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { jwtFalso } from "../testes/jwt";

import { proxy } from "./proxy";

const fetchMock = vi.fn();

beforeEach(() => {
  vi.stubEnv("API_URL", "http://api.teste:8080");
  vi.stubGlobal("fetch", fetchMock);
  fetchMock.mockReset();
});

function pagina(caminho: string, cookies: Record<string, string> = {}) {
  const cookie = Object.entries(cookies).map(([k, v]) => `${k}=${v}`).join("; ");
  return new NextRequest(`http://localhost${caminho}`, { headers: { cookie } });
}

describe("proxy das páginas", () => {
  it("sem sessão, rota protegida redireciona para o login guardando o destino", async () => {
    const resposta = await proxy(pagina("/gestores"));

    expect(resposta.status).toBe(307);
    expect(resposta.headers.get("location")).toBe("http://localhost/login?destino=%2Fgestores");
  });

  it("sem sessão, o login abre normalmente", async () => {
    const resposta = await proxy(pagina("/login"));

    expect(resposta.headers.get("location")).toBeNull();
    expect(resposta.headers.get("x-middleware-next")).toBe("1");
  });

  it("com sessão, o login manda para o início", async () => {
    const resposta = await proxy(pagina("/login", { sipe_access: jwtFalso({}) }));

    expect(resposta.headers.get("location")).toBe("http://localhost/");
  });

  it("perfil sem permissão vê a página de acesso negado", async () => {
    const resposta = await proxy(pagina("/inspetores", { sipe_access: jwtFalso({ perfil: "admin" }) }));

    expect(resposta.headers.get("x-middleware-rewrite")).toBe("http://localhost/acesso-negado");
  });

  it("perfil com permissão segue para a página", async () => {
    const resposta = await proxy(pagina("/inspetores", { sipe_access: jwtFalso({ perfil: "gestor" }) }));

    expect(resposta.headers.get("x-middleware-next")).toBe("1");
    expect(resposta.headers.get("x-middleware-rewrite")).toBeNull();
  });

  it("access vencido com refresh válido: renova sem pedir login e grava os cookies", async () => {
    const novo = jwtFalso({ perfil: "admin" });
    fetchMock.mockResolvedValueOnce(Response.json({ access_token: novo, refresh_token: "r2" }));

    const resposta = await proxy(
      pagina("/gestores", { sipe_access: jwtFalso({ expEmSegundos: -10 }), sipe_refresh: "r1" }),
    );

    expect(resposta.headers.get("location")).toBeNull();
    expect(resposta.cookies.get("sipe_access")?.value).toBe(novo);
    expect(resposta.cookies.get("sipe_refresh")?.value).toBe("r2");
  });

  it("refresh recusado: volta para o login e apaga os cookies", async () => {
    fetchMock.mockResolvedValueOnce(Response.json({ codigo: "TOKEN_EXPIRADO" }, { status: 401 }));

    const resposta = await proxy(
      pagina("/", { sipe_access: jwtFalso({ expEmSegundos: -10 }), sipe_refresh: "r1" }),
    );

    expect(resposta.headers.get("location")).toBe("http://localhost/login");
    expect(resposta.cookies.get("sipe_access")?.value).toBe("");
  });
});

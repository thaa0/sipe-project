import { describe, expect, it } from "vitest";

import { podeAcessar, rotasDoPerfil, type Perfil } from "./permissoes";

const MATRIZ: Record<string, Record<Perfil, boolean>> = {
  "/": { admin: true, gestor: true, inspetor: true },
  "/extintores": { admin: false, gestor: true, inspetor: false },
  "/extintores/novo": { admin: false, gestor: true, inspetor: false },
  "/planta": { admin: true, gestor: true, inspetor: true },
  "/configuracoes": { admin: true, gestor: false, inspetor: false },
  "/regras-vencimento": { admin: true, gestor: true, inspetor: false },
  "/gestores": { admin: true, gestor: false, inspetor: false },
  "/inspetores": { admin: false, gestor: true, inspetor: false },
  "/checklist": { admin: true, gestor: true, inspetor: false },
  "/inspecoes/escanear": { admin: false, gestor: false, inspetor: true },
};

describe("podeAcessar", () => {
  for (const [rota, porPerfil] of Object.entries(MATRIZ)) {
    for (const [perfil, esperado] of Object.entries(porPerfil)) {
      it(`${perfil} em ${rota} → ${esperado}`, () => {
        expect(podeAcessar(perfil as Perfil, rota)).toBe(esperado);
      });
    }
  }

  it("vale também para subcaminhos da rota", () => {
    expect(podeAcessar("gestor", "/gestores/novo")).toBe(false);
    expect(podeAcessar("admin", "/gestores/novo")).toBe(true);
  });

  it("não confunde rotas com prefixo parecido", () => {
    expect(podeAcessar("gestor", "/gestores-antigos")).toBe(true);
  });

  it("caminho fora da matriz fica liberado (o Next responde 404)", () => {
    expect(podeAcessar("inspetor", "/nao-existe")).toBe(true);
  });
});

describe("rotasDoPerfil", () => {
  it("cada perfil vê só as suas rotas", () => {
    expect(rotasDoPerfil("admin").map((r) => r.caminho)).toEqual(["/", "/planta", "/gestores", "/checklist", "/configuracoes", "/regras-vencimento"]);
    expect(rotasDoPerfil("gestor").map((r) => r.caminho)).toEqual(["/", "/extintores", "/planta", "/inspetores", "/checklist", "/regras-vencimento"]);
    expect(rotasDoPerfil("inspetor").map((r) => r.caminho)).toEqual(["/", "/inspecoes/escanear", "/planta"]);
  });
});

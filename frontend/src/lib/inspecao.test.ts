import { describe, expect, it } from "vitest";

import { destinoDoCodigo, destinoDoQr, ehUuid } from "./inspecao";

describe("ehUuid", () => {
  it.each([
    "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b",
    "3F2B8C1E-9A4D-4E6F-8B7A-1C2D3E4F5A6B",
    "  3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b\n",
  ])("aceita %j", (texto) => expect(ehUuid(texto)).toBe(true));

  it.each(["", "EXT-001", "https://exemplo.com", "3f2b8c1e9a4d4e6f8b7a1c2d3e4f5a6b", "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6"])(
    "recusa %j",
    (texto) => expect(ehUuid(texto)).toBe(false),
  );
});

describe("destinos do formulário", () => {
  it("QR com UUID abre pelo id; outro conteúdo é inválido", () => {
    expect(destinoDoQr("3F2B8C1E-9A4D-4E6F-8B7A-1C2D3E4F5A6B")).toBe(
      "/inspecoes/nova?extintor=3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b",
    );
    expect(destinoDoQr("EXT-001")).toBeNull();
  });

  it("código digitado abre pelo código, sem espaços nas pontas", () => {
    expect(destinoDoCodigo("  EXT 01/A ")).toBe("/inspecoes/nova?cod=EXT%2001%2FA");
    expect(destinoDoCodigo("   ")).toBeNull();
  });
});

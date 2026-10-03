import { describe, expect, it, vi } from "vitest";

import { agoraComFuso, destinoDoCodigo, destinoDoQr, ehUuid, itensSemResposta } from "./inspecao";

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

describe("itensSemResposta", () => {
  it("lista os itens sem status, na ordem do checklist", () => {
    expect(
      itensSemResposta(["a", "b", "c"], {
        a: { status: "conforme", observacao: "" },
        b: { status: null, observacao: "anotado" },
      }),
    ).toEqual(["b", "c"]);
  });
});

describe("agoraComFuso", () => {
  it("usa a hora do aparelho com o fuso local", () => {
    const data = new Date(2026, 9, 3, 9, 5, 7);
    vi.spyOn(data, "getTimezoneOffset").mockReturnValue(180);

    expect(agoraComFuso(data)).toBe("2026-10-03T09:05:07-03:00");
  });

  it("formata fusos positivos e com meia hora", () => {
    const data = new Date(2026, 0, 1, 23, 0, 0);
    vi.spyOn(data, "getTimezoneOffset").mockReturnValue(-330);

    expect(agoraComFuso(data)).toBe("2026-01-01T23:00:00+05:30");
  });
});

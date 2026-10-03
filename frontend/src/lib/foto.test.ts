import { describe, expect, it, vi } from "vitest";

import { comprimirAteCaber, dimensoesReduzidas, FotoNaoPreparada, TAMANHO_MAXIMO_BYTES } from "./foto";

describe("dimensoesReduzidas", () => {
  it("limita o maior lado a 1280 px mantendo a proporção", () => {
    expect(dimensoesReduzidas(4000, 3000)).toEqual({ largura: 1280, altura: 960 });
    expect(dimensoesReduzidas(3000, 4000)).toEqual({ largura: 960, altura: 1280 });
  });

  it("não amplia imagens pequenas", () => {
    expect(dimensoesReduzidas(800, 600)).toEqual({ largura: 800, altura: 600 });
  });
});

describe("comprimirAteCaber", () => {
  const blob = (tamanho: number) => new Blob([new Uint8Array(tamanho)], { type: "image/jpeg" });

  it("baixa a qualidade até caber em 1 MB", async () => {
    const codificar = vi.fn(async (q: number) => blob(q > 0.7 ? TAMANHO_MAXIMO_BYTES + 1 : 500_000));

    const resultado = await comprimirAteCaber(codificar);

    expect(resultado.size).toBe(500_000);
    expect(codificar.mock.calls.map(([q]) => q)).toEqual([0.85, 0.75, 0.65]);
  });

  it("desiste quando nem a menor qualidade cabe", async () => {
    await expect(comprimirAteCaber(async () => blob(TAMANHO_MAXIMO_BYTES + 1))).rejects.toBeInstanceOf(
      FotoNaoPreparada,
    );
  });
});

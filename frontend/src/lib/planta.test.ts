import { describe, expect, it } from "vitest";

import { coordenadaRelativa, deslocar, estiloPosicao } from "./planta";

const IMAGEM = { left: 100, top: 50, width: 400, height: 200 };

describe("coordenadaRelativa", () => {
  it("converte o ponto clicado para 0–1 relativo à imagem renderizada", () => {
    expect(coordenadaRelativa(100, 50, IMAGEM)).toEqual({ x: 0, y: 0 });
    expect(coordenadaRelativa(500, 250, IMAGEM)).toEqual({ x: 1, y: 1 });
    expect(coordenadaRelativa(300, 100, IMAGEM)).toEqual({ x: 0.5, y: 0.25 });
  });

  it("não depende do tamanho em que a imagem aparece (zoom/resolução)", () => {
    const metade = { left: 0, top: 0, width: 200, height: 100 };
    const dobro = { left: 0, top: 0, width: 800, height: 400 };
    expect(coordenadaRelativa(50, 25, metade)).toEqual(coordenadaRelativa(200, 100, dobro));
  });

  it("limita a 0–1 quando o ponto sai da imagem (arrastando) e arredonda a 6 casas", () => {
    expect(coordenadaRelativa(0, 999, IMAGEM)).toEqual({ x: 0, y: 1 });
    expect(coordenadaRelativa(233.3333333, 50, IMAGEM).x).toBe(0.333333);
  });

  it("imagem sem tamanho (ainda carregando) dá 0,0", () => {
    expect(coordenadaRelativa(10, 10, { left: 0, top: 0, width: 0, height: 0 })).toEqual({ x: 0, y: 0 });
  });
});

describe("deslocar e estiloPosicao", () => {
  it("move sem sair da imagem e vira porcentagem CSS", () => {
    expect(deslocar({ x: 0.995, y: 0.5 }, 0.01, -0.01)).toEqual({ x: 1, y: 0.49 });
    expect(estiloPosicao({ x: 0.25, y: 0.5 })).toEqual({ left: "25%", top: "50%" });
  });
});

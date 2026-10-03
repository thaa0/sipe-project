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

import { agrupar, arrastarVisao, centralizarEm, limitarVisao, VISAO_INICIAL, zoomNoPonto } from "./planta";

describe("zoom e deslocamento do visor", () => {
  // Visor 400×200 e planta 2:1 (ocupa o visor inteiro na escala 1).
  const M = { largura: 400, altura: 200, proporcao: 2 };

  it("sem zoom não dá para arrastar a planta para fora do visor", () => {
    expect(arrastarVisao(VISAO_INICIAL, 50, -30, M)).toEqual({ escala: 1, dx: 0, dy: 0 });
  });

  it("o ponto sob o cursor fica parado ao aproximar", () => {
    const v = zoomNoPonto(VISAO_INICIAL, 2, 100, 50, M);
    expect(v).toEqual({ escala: 2, dx: -100, dy: -50 });
    expect((100 - v.dx) / v.escala).toBe(100);
  });

  it("limita a escala entre 1 e 20 e o deslocamento às bordas", () => {
    expect(zoomNoPonto(VISAO_INICIAL, 50, 0, 0, M).escala).toBe(20);
    expect(zoomNoPonto({ escala: 2, dx: -100, dy: -50 }, 0.5, 0, 0, M)).toEqual({ escala: 1, dx: 0, dy: 0 });
    expect(limitarVisao({ escala: 2, dx: -900, dy: 10 }, M)).toEqual({ escala: 2, dx: -400, dy: 0 });
  });

  it("planta mais baixa que o visor fica centralizada na vertical", () => {
    // Planta 4:1 num visor 400×200: 100 px de altura, sobra 100 → dy = 50.
    expect(limitarVisao(VISAO_INICIAL, { largura: 400, altura: 200, proporcao: 4 })).toEqual({ escala: 1, dx: 0, dy: 50 });
  });

  it("centralizar põe a coordenada no meio do visor", () => {
    const v = centralizarEm({ x: 0.5, y: 0.5 }, 4, M);
    expect(v.escala).toBe(4);
    expect(v.dx + 0.5 * 1600).toBe(200);
    expect(v.dy + 0.5 * 800).toBe(100);
  });
});

describe("agrupar marcadores", () => {
  const pontos = [
    { id: "a", x: 0.4, y: 0.5 },
    { id: "b", x: 0.41, y: 0.5 },
    { id: "c", x: 0.9, y: 0.1 },
  ];

  it("pontos que se encostariam na tela viram um grupo; os distantes ficam sozinhos", () => {
    // Planta com 400 px de largura: a e b estão a 4 px.
    const grupos = agrupar(pontos, 400, 200, 28);
    expect(grupos.map((g) => g.itens.map((p) => p.id))).toEqual([["a", "b"], ["c"]]);
    expect(grupos[0].centro.x).toBeCloseTo(0.405);
  });

  it("nenhum grupo fica encostado em outro (os centros que se aproximam se fundem)", () => {
    // Fileira com 10 px entre pontos: em uma passada viraria grupos vizinhos sobrepostos.
    const fileira = Array.from({ length: 12 }, (_, i) => ({ id: String(i), x: 0.4 + i * 0.025, y: 0.5 }));
    const grupos = agrupar(fileira, 400, 200, 28);
    for (let i = 0; i < grupos.length; i++) {
      for (let j = i + 1; j < grupos.length; j++) {
        const d = Math.hypot((grupos[i].centro.x - grupos[j].centro.x) * 400, (grupos[i].centro.y - grupos[j].centro.y) * 200);
        expect(d).toBeGreaterThanOrEqual(28);
      }
    }
    expect(grupos.reduce((total, g) => total + g.itens.length, 0)).toBe(12);
  });

  it("com zoom (planta maior na tela) o grupo se desfaz", () => {
    // 8000 px de largura: a e b estão a 80 px.
    expect(agrupar(pontos, 8000, 4000, 28)).toHaveLength(3);
  });
});

/**
 * Coordenadas relativas na planta: 0 a 1 em cada eixo (0,0 = canto superior esquerdo), independentes do tamanho
 * em que a imagem está sendo mostrada.
 */
export type Coordenada = { x: number; y: number };

type Retangulo = Pick<DOMRect, "left" | "top" | "width" | "height">;

const CASAS = 6;

function limitar(valor: number): number {
  return Math.min(1, Math.max(0, valor));
}

function arredondar(valor: number): number {
  return Math.round(valor * 10 ** CASAS) / 10 ** CASAS;
}

/** Converte um ponto da tela (clientX/Y) na coordenada relativa dentro da imagem renderizada. */
export function coordenadaRelativa(clienteX: number, clienteY: number, imagem: Retangulo): Coordenada {
  if (imagem.width <= 0 || imagem.height <= 0) return { x: 0, y: 0 };
  return {
    x: arredondar(limitar((clienteX - imagem.left) / imagem.width)),
    y: arredondar(limitar((clienteY - imagem.top) / imagem.height)),
  };
}

/** Desloca a coordenada (ex.: setas do teclado), sem sair da imagem. */
export function deslocar(coordenada: Coordenada, dx: number, dy: number): Coordenada {
  return { x: arredondar(limitar(coordenada.x + dx)), y: arredondar(limitar(coordenada.y + dy)) };
}

/** Posição CSS do marcador sobre a imagem responsiva. */
export function estiloPosicao(coordenada: Coordenada): { left: string; top: string } {
  return { left: `${coordenada.x * 100}%`, top: `${coordenada.y * 100}%` };
}

/**
 * Zoom e deslocamento do visor da planta. A imagem ocupa a largura do visor × escala (altura pela proporção);
 * o deslocamento (dx, dy, em pixels) é limitado às bordas, e a planta fica centralizada na vertical quando é
 * mais baixa que o visor.
 */
export type Visao = { escala: number; dx: number; dy: number };

/** Tamanho do visor (px) e proporção largura/altura da imagem. */
export type Medidas = { largura: number; altura: number; proporcao: number };

export const ESCALA_MINIMA = 1;
export const ESCALA_MAXIMA = 20;
export const VISAO_INICIAL: Visao = { escala: 1, dx: 0, dy: 0 };

function entre(valor: number, minimo: number, maximo: number): number {
  return Math.min(maximo, Math.max(minimo, valor));
}

/** Tamanho da planta na tela (px) numa escala. */
export function tamanhoConteudo(escala: number, { largura, proporcao }: Medidas) {
  const larguraConteudo = largura * escala;
  return { largura: larguraConteudo, altura: proporcao > 0 ? larguraConteudo / proporcao : 0 };
}

export function limitarVisao(visao: Visao, medidas: Medidas): Visao {
  const escala = entre(visao.escala, ESCALA_MINIMA, ESCALA_MAXIMA);
  const conteudo = tamanhoConteudo(escala, medidas);
  return {
    escala,
    dx: entre(visao.dx, medidas.largura - conteudo.largura, 0),
    dy:
      conteudo.altura <= medidas.altura
        ? (medidas.altura - conteudo.altura) / 2
        : entre(visao.dy, medidas.altura - conteudo.altura, 0),
  };
}

/** Muda a escala mantendo parado o ponto (px, py) do visor (onde está o cursor ou o centro da pinça). */
export function zoomNoPonto(visao: Visao, novaEscala: number, px: number, py: number, medidas: Medidas): Visao {
  const atual = limitarVisao(visao, medidas);
  const escala = entre(novaEscala, ESCALA_MINIMA, ESCALA_MAXIMA);
  const fator = escala / atual.escala;
  return limitarVisao({ escala, dx: px - (px - atual.dx) * fator, dy: py - (py - atual.dy) * fator }, medidas);
}

export function arrastarVisao(visao: Visao, ddx: number, ddy: number, medidas: Medidas): Visao {
  const atual = limitarVisao(visao, medidas);
  return limitarVisao({ ...atual, dx: atual.dx + ddx, dy: atual.dy + ddy }, medidas);
}

/** Visão numa escala com a coordenada da planta no centro do visor (ex.: ao tocar num grupo). */
export function centralizarEm(coordenada: Coordenada, escala: number, medidas: Medidas): Visao {
  const conteudo = tamanhoConteudo(entre(escala, ESCALA_MINIMA, ESCALA_MAXIMA), medidas);
  return limitarVisao(
    {
      escala,
      dx: medidas.largura / 2 - coordenada.x * conteudo.largura,
      dy: medidas.altura / 2 - coordenada.y * conteudo.altura,
    },
    medidas,
  );
}

/**
 * Agrupa pontos que, no tamanho atual da planta na tela, ficariam a menos de {@code raioPx} uns dos outros.
 * Cada grupo fica no centro dos seus pontos.
 */
export function agrupar<T extends Coordenada>(
  pontos: readonly T[],
  larguraConteudo: number,
  alturaConteudo: number,
  raioPx: number,
): { centro: Coordenada; itens: T[] }[] {
  const grupos: { centro: Coordenada; itens: T[] }[] = [];
  for (const ponto of pontos) {
    const proximo = grupos.find(
      (g) =>
        Math.hypot((g.centro.x - ponto.x) * larguraConteudo, (g.centro.y - ponto.y) * alturaConteudo) < raioPx,
    );
    if (proximo) {
      proximo.itens.push(ponto);
      const n = proximo.itens.length;
      proximo.centro = {
        x: proximo.centro.x + (ponto.x - proximo.centro.x) / n,
        y: proximo.centro.y + (ponto.y - proximo.centro.y) / n,
      };
    } else {
      grupos.push({ centro: { x: ponto.x, y: ponto.y }, itens: [ponto] });
    }
  }
  return fundirSobrepostos(grupos, larguraConteudo, alturaConteudo, raioPx);
}

/** Os centros se movem ao agrupar: junta grupos que acabaram encostados, até nenhum par se sobrepor. */
function fundirSobrepostos<T extends Coordenada>(
  grupos: { centro: Coordenada; itens: T[] }[],
  larguraConteudo: number,
  alturaConteudo: number,
  raioPx: number,
): { centro: Coordenada; itens: T[] }[] {
  const distancia = (a: Coordenada, b: Coordenada) =>
    Math.hypot((a.x - b.x) * larguraConteudo, (a.y - b.y) * alturaConteudo);
  let fundiu = true;
  while (fundiu) {
    fundiu = false;
    for (let i = 0; i < grupos.length && !fundiu; i++) {
      for (let j = i + 1; j < grupos.length && !fundiu; j++) {
        if (distancia(grupos[i].centro, grupos[j].centro) < raioPx) {
          const [a, b] = [grupos[i], grupos[j]];
          const total = a.itens.length + b.itens.length;
          a.centro = {
            x: (a.centro.x * a.itens.length + b.centro.x * b.itens.length) / total,
            y: (a.centro.y * a.itens.length + b.centro.y * b.itens.length) / total,
          };
          a.itens.push(...b.itens);
          grupos.splice(j, 1);
          fundiu = true;
        }
      }
    }
  }
  return grupos;
}

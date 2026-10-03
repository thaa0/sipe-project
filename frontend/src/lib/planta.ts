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

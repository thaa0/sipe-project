/**
 * Foto anexa (inspeção e ocorrência, Fonte §3.2): o app reduz para no máximo 1280 px no maior lado e comprime em
 * JPEG antes de enviar. O servidor recusa acima de 1 MB.
 */
export const LADO_MAXIMO_PX = 1280;
export const TAMANHO_MAXIMO_BYTES = 1024 * 1024;
const QUALIDADES = [0.85, 0.75, 0.65, 0.55, 0.45];

export class FotoNaoPreparada extends Error {}

/** Dimensões finais mantendo a proporção; imagens já pequenas não são ampliadas. */
export function dimensoesReduzidas(largura: number, altura: number, maximo = LADO_MAXIMO_PX) {
  const escala = Math.min(1, maximo / Math.max(largura, altura));
  return { largura: Math.round(largura * escala), altura: Math.round(altura * escala) };
}

/** Tenta qualidades decrescentes até caber no limite. */
export async function comprimirAteCaber(
  codificar: (qualidade: number) => Promise<Blob>,
  limite = TAMANHO_MAXIMO_BYTES,
): Promise<Blob> {
  for (const qualidade of QUALIDADES) {
    const blob = await codificar(qualidade);
    if (blob.size <= limite) {
      return blob;
    }
  }
  throw new FotoNaoPreparada("A foto ficou maior que 1 MB mesmo comprimida. Tente outra foto.");
}

/** Redimensiona e comprime a foto escolhida (câmera ou galeria) em JPEG de até 1 MB. */
export async function prepararFoto(arquivo: Blob): Promise<Blob> {
  let imagem: ImageBitmap;
  try {
    imagem = await createImageBitmap(arquivo, { imageOrientation: "from-image" });
  } catch {
    throw new FotoNaoPreparada("Não foi possível abrir a imagem. Escolha uma foto em JPEG ou PNG.");
  }
  const { largura, altura } = dimensoesReduzidas(imagem.width, imagem.height);
  const tela = document.createElement("canvas");
  tela.width = largura;
  tela.height = altura;
  const contexto = tela.getContext("2d");
  if (!contexto) {
    throw new FotoNaoPreparada("Este navegador não conseguiu processar a foto.");
  }
  contexto.drawImage(imagem, 0, 0, largura, altura);
  imagem.close();
  return comprimirAteCaber(
    (qualidade) =>
      new Promise((resolver, rejeitar) =>
        tela.toBlob(
          (blob) => (blob ? resolver(blob) : rejeitar(new FotoNaoPreparada("Falha ao comprimir a foto."))),
          "image/jpeg",
          qualidade,
        ),
      ),
  );
}

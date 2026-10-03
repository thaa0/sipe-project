/**
 * Câmera + decodificação de QR no navegador (ZXing). Carregado sob demanda: só a tela Escanear usa.
 */
export type ControleCamera = { parar(): void };

export type IniciarCamera = (video: HTMLVideoElement, aoLer: (texto: string) => void) => Promise<ControleCamera>;

export const iniciarCameraZxing: IniciarCamera = async (video, aoLer) => {
  const { BrowserQRCodeReader } = await import("@zxing/browser");
  const leitor = new BrowserQRCodeReader(undefined, { delayBetweenScanAttempts: 200 });
  const controles = await leitor.decodeFromConstraints(
    { video: { facingMode: { ideal: "environment" } }, audio: false },
    video,
    (resultado) => {
      if (resultado) aoLer(resultado.getText());
    },
  );
  return { parar: () => controles.stop() };
};

/** Por que a câmera não abriu, em linguagem do usuário. */
export function motivoSemCamera(erro: unknown): string {
  const nome = erro instanceof Error || erro instanceof DOMException ? erro.name : "";
  if (nome === "NotAllowedError" || nome === "SecurityError") {
    return "Sem permissão para usar a câmera. Digite o código do extintor abaixo.";
  }
  if (nome === "NotFoundError" || nome === "OverconstrainedError") {
    return "Nenhuma câmera encontrada neste aparelho. Digite o código do extintor abaixo.";
  }
  if (nome === "NotReadableError") {
    return "A câmera está em uso por outro aplicativo. Feche-o ou digite o código abaixo.";
  }
  return "Não foi possível abrir a câmera. Digite o código do extintor abaixo.";
}

/** getUserMedia só existe em contexto seguro (HTTPS ou localhost). */
export function cameraDisponivel(): boolean {
  return typeof navigator !== "undefined" && !!navigator.mediaDevices?.getUserMedia && window.isSecureContext;
}

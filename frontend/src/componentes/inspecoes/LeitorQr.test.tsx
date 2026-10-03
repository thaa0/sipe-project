import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import type { IniciarCamera } from "./camera";
import { LeitorQr } from "./LeitorQr";

const push = vi.fn();
vi.mock("next/navigation", () => ({ useRouter: () => ({ push }) }));

const UUID = "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b";
const comCamera = () => true;

/** Câmera falsa: entrega ao teste a função que simula uma leitura. */
function cameraFalsa() {
  let ler: (texto: string) => void = () => {};
  const parar = vi.fn();
  const iniciar: IniciarCamera = async (_video, aoLer) => {
    ler = aoLer;
    return { parar };
  };
  return { iniciar, parar, ler: (texto: string) => ler(texto) };
}

describe("LeitorQr", () => {
  beforeEach(() => push.mockReset());

  it("permissão da câmera negada → explica e leva para o código digitado", async () => {
    const negar: IniciarCamera = () => Promise.reject(new DOMException("negado", "NotAllowedError"));
    render(<LeitorQr iniciarCamera={negar} temCamera={comCamera} />);

    expect(await screen.findByRole("alert")).toHaveTextContent("Sem permissão para usar a câmera");
    const campo = screen.getByLabelText("Código do extintor");
    expect(campo).toHaveFocus();
    expect(screen.queryByLabelText("Imagem da câmera")).not.toBeInTheDocument();

    await userEvent.type(campo, " EXT-001 ");
    await userEvent.click(screen.getByRole("button", { name: "Abrir inspeção" }));
    expect(push).toHaveBeenCalledWith("/inspecoes/nova?cod=EXT-001");
  });

  it("sem HTTPS não tenta abrir a câmera", async () => {
    const iniciar = vi.fn<IniciarCamera>();
    render(<LeitorQr iniciarCamera={iniciar} temCamera={() => false} />);

    expect(await screen.findByRole("alert")).toHaveTextContent("conexão segura (HTTPS)");
    expect(iniciar).not.toHaveBeenCalled();
  });

  it("QR com UUID abre o formulário uma vez e desliga a câmera", async () => {
    const camera = cameraFalsa();
    render(<LeitorQr iniciarCamera={camera.iniciar} temCamera={comCamera} />);
    await screen.findByText("Aponte para o QR code da etiqueta do extintor");

    camera.ler(UUID);
    camera.ler(UUID);

    expect(push).toHaveBeenCalledTimes(1);
    expect(push).toHaveBeenCalledWith(`/inspecoes/nova?extintor=${UUID}`);
    expect(camera.parar).toHaveBeenCalled();
  });

  it("QR que não é UUID mostra QR inválido e continua lendo", async () => {
    const camera = cameraFalsa();
    render(<LeitorQr iniciarCamera={camera.iniciar} temCamera={comCamera} />);
    await screen.findByText("Aponte para o QR code da etiqueta do extintor");

    camera.ler("https://exemplo.com");

    expect(await screen.findByRole("alert")).toHaveTextContent("QR inválido");
    expect(push).not.toHaveBeenCalled();
    camera.ler(UUID);
    expect(push).toHaveBeenCalledWith(`/inspecoes/nova?extintor=${UUID}`);
  });

  it("código vazio pede o código e desliga a câmera ao sair da tela", async () => {
    const camera = cameraFalsa();
    const { unmount } = render(<LeitorQr iniciarCamera={camera.iniciar} temCamera={comCamera} />);
    await screen.findByText("Aponte para o QR code da etiqueta do extintor");

    await userEvent.click(screen.getByRole("button", { name: "Abrir inspeção" }));
    expect(screen.getByText("Informe o código do extintor.")).toBeInTheDocument();
    expect(push).not.toHaveBeenCalled();

    unmount();
    await waitFor(() => expect(camera.parar).toHaveBeenCalled());
  });
});

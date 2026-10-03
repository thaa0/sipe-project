import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { EnvioPlanta } from "./EnvioPlanta";

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
  vi.stubGlobal("URL", Object.assign(URL, { createObjectURL: vi.fn(() => "blob:previa"), revokeObjectURL: vi.fn() }));
});

const imagem = (tipo: string, tamanho = 1000) => new File([new Uint8Array(tamanho)], "planta", { type: tipo });

describe("EnvioPlanta", () => {
  it("sem planta mostra o estado vazio e o botão desabilitado", () => {
    render(<EnvioPlanta inicial={null} />);

    expect(screen.getByText("Nenhuma planta enviada ainda.")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Enviar planta" })).toBeDisabled();
  });

  it("recusa formato que não é PNG/JPEG e arquivo grande demais, sem enviar", async () => {
    render(<EnvioPlanta inicial={null} />);
    const campo = screen.getByLabelText("Imagem da planta");

    await userEvent.upload(campo, imagem("application/pdf"), { applyAccept: false });
    expect(screen.getByRole("alert")).toHaveTextContent("Formato não aceito");

    await userEvent.upload(campo, imagem("image/png", 16 * 1024 * 1024));
    expect(screen.getByRole("alert")).toHaveTextContent("mais de 15 MB");
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("pré-visualiza e envia com PUT; depois mostra a planta atual", async () => {
    fetchMock
      .mockResolvedValueOnce(new Response(null, { status: 204 }))
      .mockResolvedValueOnce(json({ tipo_mime: "image/png", tamanho_bytes: 1000, atualizado_em: "2026-10-03T12:00:00-03:00" }));
    render(<EnvioPlanta inicial={null} />);

    await userEvent.upload(screen.getByLabelText("Imagem da planta"), imagem("image/png"));
    expect(screen.getByRole("img", { name: "Pré-visualização da nova planta" })).toHaveAttribute("src", "blob:previa");
    await userEvent.click(screen.getByRole("button", { name: "Enviar planta" }));

    expect(await screen.findByRole("status")).toHaveTextContent("Planta enviada.");
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe("/api/planta-baixa");
    expect(init.method).toBe("PUT");
    expect((init.body as FormData).get("arquivo")).toBeInstanceOf(File);
    expect(screen.getByRole("img", { name: "Planta baixa atual" }).getAttribute("src")).toContain("/api/planta-baixa?v=");
  });

  it("mostra o erro devolvido pela API", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(422, "FORMATO_INVALIDO", "Formato não aceito. Envie uma imagem PNG ou JPEG."));
    render(<EnvioPlanta inicial={null} />);

    await userEvent.upload(screen.getByLabelText("Imagem da planta"), imagem("image/png"));
    await userEvent.click(screen.getByRole("button", { name: "Enviar planta" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Envie uma imagem PNG ou JPEG.");
  });
});

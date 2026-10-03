import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { FormularioOcorrencia } from "./FormularioOcorrencia";

vi.mock("@/lib/foto", async (original) => ({
  ...(await original<typeof import("@/lib/foto")>()),
  prepararFoto: vi.fn(async () => new Blob([new Uint8Array([0xff, 0xd8, 0xff, 1])], { type: "image/jpeg" })),
}));

const EXTINTOR = { id_extintor: "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b", cod_extintor: "EXT-001", localizacao: "Bloco A" };
const VOLTAR = { href: "/inspecoes/escanear", rotulo: "Escanear próximo extintor" };

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
  vi.stubGlobal("URL", Object.assign(URL, { createObjectURL: vi.fn(() => "blob:previa"), revokeObjectURL: vi.fn() }));
});

const renderizar = () => render(<FormularioOcorrencia extintor={EXTINTOR} voltar={VOLTAR} />);

async function dadosEnviados() {
  const [url, init] = fetchMock.mock.calls[0];
  const corpo = init.body as FormData;
  return { url, corpo, dados: JSON.parse(await (corpo.get("dados") as Blob).text()) };
}

describe("FormularioOcorrencia", () => {
  it("exige tipo e descrição antes de enviar", async () => {
    renderizar();

    await userEvent.click(screen.getByRole("button", { name: "Registrar ocorrência" }));

    expect(screen.getByText("Escolha o tipo.")).toBeInTheDocument();
    expect(screen.getByText("Descreva o que aconteceu.")).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("envia uso emergencial com foto e avisa que o extintor fica pendente de recarga", async () => {
    fetchMock.mockResolvedValueOnce(json({ id_ocorrencia: "o-1" }, 201));
    renderizar();

    await userEvent.click(screen.getByRole("radio", { name: "Uso emergencial" }));
    expect(screen.getByText("O extintor ficará pendente de recarga.")).toBeInTheDocument();
    await userEvent.type(screen.getByLabelText("Descrição"), "  Usado no princípio de incêndio ");
    await userEvent.upload(screen.getByLabelText("Tirar ou escolher foto"), new File(["x"], "f.png", { type: "image/png" }));
    await screen.findByAltText("Prévia da foto anexada");
    await userEvent.click(screen.getByRole("button", { name: "Registrar ocorrência" }));

    const { url, corpo, dados } = await dadosEnviados();
    expect(url).toBe("/api/ocorrencias");
    expect(dados).toEqual({ extintor_id: EXTINTOR.id_extintor, tipo: "uso_emergencial", descricao: "Usado no princípio de incêndio" });
    expect((corpo.get("foto") as File).type).toBe("image/jpeg");
    expect(await screen.findByRole("status")).toHaveTextContent("Ocorrência registrada.");
    expect(screen.getByText("O extintor ficará pendente de recarga.")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Escanear próximo extintor" })).toHaveAttribute("href", "/inspecoes/escanear");
  });

  it("extravio ou furto avisa que desativa e usa o botão de ação destrutiva", async () => {
    renderizar();

    await userEvent.click(screen.getByRole("radio", { name: "Extravio ou furto" }));

    expect(screen.getByText(/O extintor será desativado/)).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Registrar e desativar extintor" })).toHaveClass("botao-perigo");
  });

  it("sem internet fica indisponível", () => {
    vi.spyOn(navigator, "onLine", "get").mockReturnValue(false);
    renderizar();

    expect(screen.getByText(/Ocorrências só podem ser registradas online/)).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Registrar ocorrência" })).toBeDisabled();
    expect(screen.getByLabelText("Descrição")).toBeDisabled();
  });

  it("extintor desativado no meio do caminho mostra a mensagem padrão", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(404, "EXTINTOR_NAO_ENCONTRADO", "Extintor não encontrado."));
    renderizar();
    await userEvent.click(screen.getByRole("radio", { name: "Dano" }));
    await userEvent.type(screen.getByLabelText("Descrição"), "Mangueira rachada");

    await userEvent.click(screen.getByRole("button", { name: "Registrar ocorrência" }));

    await waitFor(() => expect(screen.getByRole("alert")).toHaveTextContent("Extintor não encontrado ou desativado."));
  });
});

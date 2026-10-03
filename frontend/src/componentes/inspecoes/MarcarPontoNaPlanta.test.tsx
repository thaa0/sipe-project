import { fireEvent, render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { MarcarPontoNaPlanta } from "./MarcarPontoNaPlanta";

const ID = "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b";
const metadados = () => json({ tipo_mime: "image/png", tamanho_bytes: 100, atualizado_em: "2026-10-01T10:00:00-03:00" });

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

function tocarNaPlanta(clientX: number, clientY: number) {
  const imagem = screen.getByRole("img", { name: "Planta baixa do campus" });
  imagem.getBoundingClientRect = () => ({ left: 0, top: 0, width: 400, height: 200 }) as DOMRect;
  const area = screen.getByTestId("area-planta");
  fireEvent.pointerDown(area, { clientX, clientY, pointerId: 1 });
  fireEvent.pointerUp(area, { pointerId: 1 });
}

describe("MarcarPontoNaPlanta", () => {
  it("abre a planta, marca o ponto e salva pela rota do Inspetor", async () => {
    fetchMock.mockResolvedValueOnce(metadados()).mockResolvedValueOnce(json({ id_extintor: ID, posicao_x: 0.25, posicao_y: 0.5 }));
    render(<MarcarPontoNaPlanta idExtintor={ID} codExtintor="EXT-001" />);

    expect(screen.getByRole("heading", { name: "Este extintor ainda não está marcado na planta" })).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "Marcar na planta" }));
    expect(await screen.findByRole("img", { name: "Planta baixa do campus" })).toHaveAttribute("src", "/api/planta-baixa");
    expect(screen.getByRole("button", { name: "Confirmar ponto" })).toBeDisabled();

    tocarNaPlanta(100, 100);
    expect(screen.getByRole("button", { name: /Ponto do extintor EXT-001/ })).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "Confirmar ponto" }));

    const [url, init] = fetchMock.mock.calls[1];
    expect(url).toBe(`/api/inspecao/extintor/${ID}/posicao`);
    expect(init.method).toBe("PUT");
    expect(JSON.parse(init.body)).toEqual({ posicao_x: 0.25, posicao_y: 0.5 });
    expect(await screen.findByRole("status")).toHaveTextContent("Ponto do extintor EXT-001 marcado na planta.");
  });

  it("sem planta enviada explica e não abre o visor", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(404, "PLANTA_BAIXA_NAO_ENCONTRADA", "Planta não encontrada."));
    render(<MarcarPontoNaPlanta idExtintor={ID} codExtintor="EXT-001" />);

    await userEvent.click(screen.getByRole("button", { name: "Marcar na planta" }));

    expect(await screen.findByText(/a planta baixa ainda não foi enviada pelo Administrador/)).toBeInTheDocument();
    expect(screen.queryByRole("img")).not.toBeInTheDocument();
  });

  it("se outra pessoa já marcou, mostra o motivo", async () => {
    fetchMock
      .mockResolvedValueOnce(metadados())
      .mockResolvedValueOnce(
        erroApi(409, "EXTINTOR_JA_POSICIONADO", "Este extintor já está marcado na planta. Para corrigir a posição, fale com o Gestor."),
      );
    render(<MarcarPontoNaPlanta idExtintor={ID} codExtintor="EXT-001" />);
    await userEvent.click(screen.getByRole("button", { name: "Marcar na planta" }));
    await screen.findByRole("img", { name: "Planta baixa do campus" });

    tocarNaPlanta(200, 100);
    await userEvent.click(screen.getByRole("button", { name: "Confirmar ponto" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("fale com o Gestor");
  });

  it("sem internet não oferece a opção", () => {
    vi.spyOn(navigator, "onLine", "get").mockReturnValue(false);

    const { container } = render(<MarcarPontoNaPlanta idExtintor={ID} codExtintor="EXT-001" />);

    expect(container).toBeEmptyDOMElement();
  });
});

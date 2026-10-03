import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import type { Extintor } from "@/lib/cliente/modelos";

import { json, mockFetch } from "../../../testes/respostas";

import { MapaPlanta } from "./MapaPlanta";

const MARCADORES = [
  { id_extintor: "a", cod_extintor: "EXT-A", posicao_x: 0.25, posicao_y: 0.4, situacao: "em_dia" },
  { id_extintor: "b", cod_extintor: "EXT-B", posicao_x: 0.9, posicao_y: 0.1, situacao: "vencido" },
];

const DETALHE: Extintor = {
  id_extintor: "b",
  cod_extintor: "EXT-B",
  tipo_agente: "co2",
  capacidade: "6 kg",
  data_fabricacao: "2024-01-15",
  data_ultima_recarga: null,
  data_ultimo_teste_hidrostatico: null,
  data_ultima_inspecao: "2026-09-10",
  localizacao: "Laboratório 3",
  posicao_x: 0.9,
  posicao_y: 0.1,
  situacao: "vencido",
  ativo: true,
  criado_em: "2026-10-03T10:00:00-03:00",
  vencimentos: { recarga: "2024-07-15", teste_hidrostatico: "2029-01-15", inspecao: "2026-10-10" },
};

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
  fetchMock.mockImplementation(async (url: string) =>
    url === "/api/planta-baixa/extintores" ? json(MARCADORES) : json(DETALHE),
  );
});

describe("MapaPlanta", () => {
  it("um marcador por extintor, na posição em porcentagem, com situação em texto e símbolo", async () => {
    render(<MapaPlanta urlImagem="/api/planta-baixa" />);

    const a = await screen.findByRole("button", { name: "EXT-A — Em dia" });
    const b = screen.getByRole("button", { name: "EXT-B — Vencido" });
    expect(a).toHaveStyle({ left: "25%", top: "40%" });
    expect(b).toHaveStyle({ left: "90%", top: "10%" });
    expect(a).toHaveTextContent("✓");
    expect(b).toHaveTextContent("!");
    expect(within(screen.getByRole("list", { name: "Legenda" })).getByText("Pendente de recarga")).toBeInTheDocument();
  });

  it("posição em porcentagem acompanha a reescala da imagem (não usa pixels)", async () => {
    render(<MapaPlanta urlImagem="/api/planta-baixa" />);
    const marcador = await screen.findByRole("button", { name: "EXT-A — Em dia" });

    expect(marcador.style.left).toMatch(/%$/);
    expect(marcador.style.top).toMatch(/%$/);
  });

  it("clicar abre o painel com o resumo e o link para o detalhe; fechar some com ele", async () => {
    render(<MapaPlanta urlImagem="/api/planta-baixa" />);

    await userEvent.click(await screen.findByRole("button", { name: "EXT-B — Vencido" }));

    const painel = await screen.findByRole("region", { name: "EXT-B" });
    expect(fetchMock).toHaveBeenCalledWith("/api/extintores/b", expect.anything());
    for (const texto of ["CO2", "6 kg", "Laboratório 3", "Vencido", "10/09/2026", "15/07/2024", "15/01/2029", "10/10/2026"]) {
      expect(within(painel).getByText(texto)).toBeInTheDocument();
    }
    expect(within(painel).getByRole("link", { name: "Ver detalhes" })).toHaveAttribute("href", "/extintores/b");
    expect(within(painel).getByRole("heading", { name: "EXT-B" })).toHaveFocus();

    await userEvent.click(within(painel).getByRole("button", { name: "Fechar resumo" }));
    expect(screen.queryByRole("region", { name: "EXT-B" })).not.toBeInTheDocument();
  });

  it("sem extintores posicionados orienta a usar Posicionar", async () => {
    fetchMock.mockImplementation(async () => json([]));
    render(<MapaPlanta urlImagem="/api/planta-baixa" />);

    expect(await screen.findByText(/Nenhum extintor posicionado ainda/)).toBeInTheDocument();
  });
});

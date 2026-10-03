import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import type { Extintor } from "@/lib/cliente/modelos";

import { json, mockFetch } from "../../../testes/respostas";

import { PlantaInspetor } from "./PlantaInspetor";

const EXTINTOR: Extintor = {
  id_extintor: "e-1",
  cod_extintor: "EXT-010",
  tipo_agente: "co2",
  capacidade: "6 kg",
  data_fabricacao: "2024-01-15",
  data_ultima_recarga: null,
  data_ultimo_teste_hidrostatico: null,
  data_ultima_inspecao: "2026-09-10",
  localizacao: "Bloco C, corredor 1",
  posicao_x: 0.3,
  posicao_y: 0.4,
  situacao: "vencido",
  ativo: true,
  criado_em: "2026-10-03T10:00:00-03:00",
  vencimentos: { recarga: "2026-07-15", teste_hidrostatico: "2029-01-15", inspecao: "2026-10-10" },
};

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
  fetchMock.mockImplementation(async (url: string) =>
    url === "/api/planta-baixa/extintores"
      ? json([{ id_extintor: "e-1", cod_extintor: "EXT-010", posicao_x: 0.3, posicao_y: 0.4, situacao: "vencido" }])
      : json(EXTINTOR),
  );
});

const METADADOS = { tipo_mime: "image/png", tamanho_bytes: 10, atualizado_em: "2026-10-01T10:00:00-03:00" };

describe("PlantaInspetor", () => {
  it("mostra os extintores e, no resumo, abre a inspeção como pelo QR", async () => {
    render(<PlantaInspetor metadados={METADADOS} />);

    await userEvent.click(await screen.findByRole("button", { name: "EXT-010 — Vencido" }));

    expect(await screen.findByRole("heading", { name: "EXT-010" })).toBeInTheDocument();
    expect(screen.getByText("Bloco C, corredor 1")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Inspecionar este extintor" })).toHaveAttribute(
      "href",
      "/inspecoes/nova?extintor=e-1",
    );
    expect(screen.getByRole("link", { name: "Ver inspeções anteriores" })).toHaveAttribute(
      "href",
      "/inspecoes/historico/e-1",
    );
    expect(screen.queryByRole("link", { name: "Ver detalhes" })).not.toBeInTheDocument();
    expect(screen.queryByRole("tab", { name: "Posicionar" })).not.toBeInTheDocument();
  });

  it("sem planta enviada avisa", () => {
    render(<PlantaInspetor metadados={null} />);

    expect(screen.getByText("O Administrador ainda não enviou a planta baixa do campus.")).toBeInTheDocument();
  });
});

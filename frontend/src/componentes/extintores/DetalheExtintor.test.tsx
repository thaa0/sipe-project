import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import type { Extintor } from "@/lib/cliente/modelos";

import { json, mockFetch } from "../../../testes/respostas";

import { DetalheExtintor } from "./DetalheExtintor";

const EXTINTOR: Extintor = {
  id_extintor: "abc",
  cod_extintor: "EXT-010",
  tipo_agente: "co2",
  capacidade: "6 kg",
  data_fabricacao: "2024-01-15",
  data_ultima_recarga: "2026-05-01",
  data_ultimo_teste_hidrostatico: null,
  data_ultima_inspecao: "2026-09-10",
  localizacao: "Laboratório 3",
  posicao_x: null,
  posicao_y: null,
  situacao: "em_dia",
  ativo: true,
  criado_em: "2026-10-03T10:00:00-03:00",
  vencimentos: { recarga: "2026-11-01", teste_hidrostatico: "2029-01-15", inspecao: "2026-10-10" },
};

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

describe("DetalheExtintor", () => {
  it("mostra todos os campos, os três vencimentos e o QR", () => {
    render(<DetalheExtintor inicial={EXTINTOR} />);

    expect(screen.getByRole("heading", { name: "EXT-010" })).toBeInTheDocument();
    expect(screen.getByText("Laboratório 3")).toBeInTheDocument();
    expect(screen.getByText("01/11/2026")).toBeInTheDocument();
    expect(screen.getByText("15/01/2029")).toBeInTheDocument();
    expect(screen.getByText("10/10/2026")).toBeInTheDocument();
    expect(screen.getByText("01/05/2026")).toBeInTheDocument();
    expect(screen.getByText("Não houve")).toBeInTheDocument();
    expect(screen.getByRole("img", { name: "QR code do extintor EXT-010" })).toHaveAttribute("src", "/api/extintores/abc/qrcode");
    expect(screen.getByRole("link", { name: "Editar" })).toHaveAttribute("href", "/extintores/abc/editar");
    expect(screen.getByRole("link", { name: "Registrar ocorrência" })).toHaveAttribute("href", "/ocorrencias/nova?extintor=abc");
    expect(screen.getByRole("link", { name: "Histórico de inspeções" })).toHaveAttribute("href", "/inspecoes/historico/abc");
  });

  it("depois de desativar mostra o selo e some com editar e desativar, mantendo o histórico", async () => {
    fetchMock.mockResolvedValueOnce(json({ ...EXTINTOR, ativo: false }));
    render(<DetalheExtintor inicial={EXTINTOR} />);

    await userEvent.click(screen.getByRole("button", { name: "Desativar EXT-010" }));
    await userEvent.click(screen.getByRole("button", { name: "Desativar" }));

    expect(await screen.findByText("Desativado")).toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Editar" })).not.toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Registrar ocorrência" })).not.toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Histórico de inspeções" })).toHaveAttribute("href", "/inspecoes/historico/abc");
  });
});

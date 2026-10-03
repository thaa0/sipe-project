import { render, screen, within } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import type { HistoricoInspecoes as Historico } from "@/lib/cliente/modelos";

import { HistoricoInspecoes } from "./HistoricoInspecoes";

const EXTINTOR = { id_extintor: "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b", cod_extintor: "EXT-001" };
const VOLTAR = { href: "/extintores/3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b", rotulo: "EXT-001" };

const historico = (parcial: Partial<Historico> = {}): Historico => ({
  extintor: EXTINTOR,
  itens: [
    { id_inspecao: "i-2", data_inspecao: "2026-10-03T14:30:00-03:00", inspetor: { nome: "Inês" }, status_geral: "nao_conforme" },
    { id_inspecao: "i-1", data_inspecao: "2026-07-01T09:00:00-03:00", inspetor: { nome: "Ivo" }, status_geral: "conforme" },
  ],
  pagina: 1,
  tamanho: 20,
  total: 2,
  total_paginas: 1,
  ...parcial,
});

describe("HistoricoInspecoes", () => {
  it("lista na ordem recebida com data, inspetor e status, cada uma levando ao detalhe", () => {
    render(<HistoricoInspecoes historico={historico()} voltar={VOLTAR} />);

    expect(screen.getByRole("heading", { level: 1, name: "Inspeções do EXT-001" })).toBeInTheDocument();
    expect(screen.getByText("2 inspeções registradas")).toBeInTheDocument();
    const links = within(screen.getByRole("list")).getAllByRole("link");
    expect(links.map((l) => l.getAttribute("href"))).toEqual(["/inspecoes/i-2", "/inspecoes/i-1"]);
    expect(links[0]).toHaveTextContent("03/10/2026 às 14:30");
    expect(links[0]).toHaveTextContent("Inês");
    expect(links[0]).toHaveTextContent("Não conforme");
    expect(links[1]).toHaveTextContent("Conforme");
    expect(screen.queryByRole("navigation", { name: "Paginação" })).not.toBeInTheDocument();
  });

  it("pagina pelo endereço", () => {
    render(<HistoricoInspecoes historico={historico({ pagina: 2, total: 45, total_paginas: 3 })} voltar={VOLTAR} />);

    const paginacao = screen.getByRole("navigation", { name: "Paginação" });
    expect(within(paginacao).getByText("Página 2 de 3")).toBeInTheDocument();
    expect(within(paginacao).getByRole("link", { name: "Anterior" })).toHaveAttribute(
      "href",
      `/inspecoes/historico/${EXTINTOR.id_extintor}?page=1`,
    );
    expect(within(paginacao).getByRole("link", { name: "Próxima" })).toHaveAttribute(
      "href",
      `/inspecoes/historico/${EXTINTOR.id_extintor}?page=3`,
    );
  });

  it("avisa quando não há inspeções", () => {
    render(<HistoricoInspecoes historico={historico({ itens: [], total: 0 })} voltar={VOLTAR} />);

    expect(screen.getByText("Nenhuma inspeção registrada para este extintor.")).toBeInTheDocument();
  });
});

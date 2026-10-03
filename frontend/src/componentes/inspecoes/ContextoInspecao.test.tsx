import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import { ContextoInspecao } from "./ContextoInspecao";

describe("ContextoInspecao", () => {
  it("mostra o extintor e o formulário com os itens do checklist na ordem recebida", () => {
    render(
      <ContextoInspecao
        contexto={{
          id_extintor: "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b",
          cod_extintor: "EXT-001",
          tipo_agente: "co2",
          capacidade: "6 kg",
          localizacao: "Bloco A, térreo",
          checklist: [
            { id_item_checklist: "a", descricao: "Lacre intacto", ordem: 1 },
            { id_item_checklist: "b", descricao: "Manômetro na faixa verde", ordem: 2 },
          ],
        }}
      />,
    );

    expect(screen.getByRole("heading", { level: 1, name: "EXT-001" })).toBeInTheDocument();
    expect(screen.getByText("CO2")).toBeInTheDocument();
    expect(screen.getByText("Bloco A, térreo")).toBeInTheDocument();
    const grupos = screen.getAllByRole("group").map((g) => g.querySelector("legend")?.textContent);
    expect(grupos).toEqual(["1. Lacre intacto", "2. Manômetro na faixa verde"]);
    expect(screen.getByRole("button", { name: "Registrar inspeção" })).toBeInTheDocument();
  });
});

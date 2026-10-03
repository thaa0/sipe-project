import { render, screen, within } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import type { DetalheInspecao as Detalhe } from "@/lib/cliente/modelos";

import { DetalheInspecao } from "./DetalheInspecao";

const INSPECAO: Detalhe = {
  id_inspecao: "i-9",
  extintor: { id_extintor: "e-1", cod_extintor: "EXT-001" },
  inspetor: { nome: "Inês Inspetora" },
  data_inspecao: "2026-10-03T14:30:00-03:00",
  status_geral: "nao_conforme",
  observacao_geral: "Trocar o lacre",
  recarga_realizada_em: "2026-10-01",
  teste_hidrostatico_realizado_em: null,
  tem_foto: true,
  criado_em: "2026-10-03T14:31:00-03:00",
  itens: [
    { id_item_checklist: "a", descricao_item: "Lacre intacto (texto antigo)", status: "nao_conforme", observacao: "Rompido" },
    { id_item_checklist: "b", descricao_item: "Manômetro na faixa verde", status: "conforme", observacao: null },
    { id_item_checklist: "c", descricao_item: "Sinalização no piso", status: "nao_aplicavel", observacao: null },
  ],
};

describe("DetalheInspecao", () => {
  it("mostra itens com o texto da época, status e observações", () => {
    render(<DetalheInspecao inspecao={INSPECAO} />);

    expect(screen.getByRole("heading", { level: 1, name: "03/10/2026 às 14:30" })).toBeInTheDocument();
    expect(screen.getByText("Inês Inspetora")).toBeInTheDocument();
    expect(screen.getByText("01/10/2026")).toBeInTheDocument();
    const itens = within(screen.getByRole("list")).getAllByRole("listitem");
    expect(itens).toHaveLength(3);
    expect(itens[0]).toHaveTextContent("Lacre intacto (texto antigo)");
    expect(itens[0]).toHaveTextContent("Não conforme");
    expect(itens[0]).toHaveTextContent("Rompido");
    expect(itens[2]).toHaveTextContent("Não aplicável");
    expect(screen.getByText("Trocar o lacre")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Inspeções do EXT-001" })).toHaveAttribute("href", "/inspecoes/historico/e-1");
  });

  it("exibe a foto anexa pelo BFF", () => {
    render(<DetalheInspecao inspecao={INSPECAO} />);

    expect(screen.getByRole("img", { name: /Foto anexada/ })).toHaveAttribute("src", "/api/inspecoes/i-9/foto");
  });

  it("sem foto nem observação geral, não mostra a seção", () => {
    render(<DetalheInspecao inspecao={{ ...INSPECAO, tem_foto: false, observacao_geral: null }} />);

    expect(screen.queryByRole("img")).not.toBeInTheDocument();
    expect(screen.queryByRole("heading", { name: "Observação e foto" })).not.toBeInTheDocument();
  });
});

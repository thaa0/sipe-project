import { render, screen, within } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";

import type { Extintor, PaginaExtintores } from "@/lib/cliente/modelos";
import { lerFiltros } from "@/lib/filtrosExtintores";

import { ListaExtintores } from "./ListaExtintores";

vi.mock("next/navigation", () => ({ useRouter: () => ({ refresh: vi.fn() }) }));
vi.mock("next/form", () => ({
  default: ({ children, action, ...props }: { children: React.ReactNode; action: string }) => (
    <form data-action={action} {...props}>
      {children}
    </form>
  ),
}));

const extintor = (cod: string, extra: Partial<Extintor> = {}): Extintor => ({
  id_extintor: `id-${cod}`,
  cod_extintor: cod,
  tipo_agente: "agua",
  capacidade: "10 L",
  data_fabricacao: "2024-01-15",
  data_ultima_recarga: null,
  data_ultimo_teste_hidrostatico: null,
  data_ultima_inspecao: "2026-09-10",
  localizacao: "Bloco A",
  posicao_x: null,
  posicao_y: null,
  situacao: "em_dia",
  ativo: true,
  criado_em: "2026-10-03T10:00:00-03:00",
  vencimentos: { recarga: "2027-01-15", teste_hidrostatico: "2029-01-15", inspecao: "2026-10-10" },
  ...extra,
});

const pagina = (itens: Extintor[], extra: Partial<PaginaExtintores> = {}): PaginaExtintores => ({
  itens,
  pagina: 1,
  tamanho: 20,
  total: itens.length,
  total_paginas: 1,
  ...extra,
});

describe("ListaExtintores", () => {
  it("mostra código, tipo, localização, situação em texto e última inspeção", () => {
    render(
      <ListaExtintores
        pagina={pagina([extintor("EXT-1"), extintor("EXT-2", { situacao: "vencido", tipo_agente: "co2" })])}
        filtros={lerFiltros({})}
      />,
    );

    const itens = within(screen.getByRole("list", { name: "Extintores" })).getAllByRole("listitem");
    expect(itens).toHaveLength(2);
    expect(itens[0]).toHaveTextContent("EXT-1");
    expect(itens[0]).toHaveTextContent("Em dia");
    expect(itens[0]).toHaveTextContent("Água · 10 L · Última inspeção 10/09/2026");
    expect(itens[1]).toHaveTextContent("Vencido");
    expect(itens[1]).toHaveTextContent("CO2");
    expect(within(itens[0]).getByRole("link", { name: "Editar" })).toHaveAttribute("href", "/extintores/id-EXT-1/editar");
    expect(within(itens[0]).getByRole("button", { name: "Desativar EXT-1" })).toBeInTheDocument();
  });

  it("desativado aparece com selo e sem editar/desativar", () => {
    render(<ListaExtintores pagina={pagina([extintor("EXT-9", { ativo: false })])} filtros={lerFiltros({ ativo: "todos" })} />);

    const item = screen.getByRole("listitem");
    expect(item).toHaveTextContent("Desativado");
    expect(within(item).queryByRole("link", { name: "Editar" })).not.toBeInTheDocument();
    expect(within(item).queryByRole("button", { name: /Desativar/ })).not.toBeInTheDocument();
  });

  it("filtros vêm preenchidos da URL e Limpar aparece", () => {
    render(
      <ListaExtintores
        pagina={pagina([])}
        filtros={lerFiltros({ q: "Bloco A", situacao: "vencido", tipo_agente: "invalido", ativo: "false" })}
      />,
    );

    expect(screen.getByLabelText("Buscar")).toHaveValue("Bloco A");
    expect(screen.getByLabelText("Situação")).toHaveValue("vencido");
    expect(screen.getByLabelText("Tipo")).toHaveValue("");
    expect(screen.getByLabelText("Mostrar")).toHaveValue("false");
    expect(screen.getByRole("link", { name: "Limpar" })).toHaveAttribute("href", "/extintores");
    expect(screen.getByText("Nenhum extintor atende aos filtros.")).toBeInTheDocument();
  });

  it("paginação mantém os filtros nos links", () => {
    render(
      <ListaExtintores
        pagina={pagina([extintor("EXT-21")], { pagina: 2, total: 45, total_paginas: 3 })}
        filtros={lerFiltros({ q: "Bloco", situacao: "vencido", page: "2" })}
      />,
    );

    const nav = screen.getByRole("navigation", { name: "Paginação" });
    expect(within(nav).getByText("Página 2 de 3")).toBeInTheDocument();
    expect(within(nav).getByRole("link", { name: "Anterior" })).toHaveAttribute(
      "href",
      "/extintores?q=Bloco&situacao=vencido",
    );
    expect(within(nav).getByRole("link", { name: "Próxima" })).toHaveAttribute(
      "href",
      "/extintores?q=Bloco&situacao=vencido&page=3",
    );
  });
});

import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import type { Extintor, PaginaExtintores } from "@/lib/cliente/modelos";
import { lerFiltros } from "@/lib/filtrosExtintores";

import { erroApi, mockFetch } from "../../../testes/respostas";

import { ListaExtintores } from "./ListaExtintores";

vi.mock("next/navigation", () => ({ useRouter: () => ({ refresh: vi.fn() }) }));
vi.mock("next/form", () => ({
  default: ({ children, action, ...props }: { children: React.ReactNode; action: string }) => (
    <form data-action={action} {...props}>
      {children}
    </form>
  ),
}));

const extintor = (cod: string): Extintor => ({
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
});

const pagina = (cods: string[]): PaginaExtintores => ({
  itens: cods.map(extintor),
  pagina: 1,
  tamanho: 20,
  total: cods.length,
  total_paginas: 1,
});

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  sessionStorage.clear();
  fetchMock = mockFetch();
  vi.stubGlobal("URL", Object.assign(URL, { createObjectURL: vi.fn(() => "blob:pdf"), revokeObjectURL: vi.fn() }));
});

const barra = () => screen.getByRole("region", { name: "Etiquetas" });

describe("seleção e geração de etiquetas", () => {
  it("sem seleção não há barra; marcar mostra a contagem", async () => {
    render(<ListaExtintores pagina={pagina(["EXT-1", "EXT-2"])} filtros={lerFiltros({})} />);
    expect(screen.queryByRole("region", { name: "Etiquetas" })).not.toBeInTheDocument();

    await userEvent.click(screen.getByRole("checkbox", { name: "Selecionar EXT-1 para etiqueta" }));

    expect(within(barra()).getByText("1 selecionado")).toBeInTheDocument();
  });

  it("selecionar todos desta página marca e desmarca todos", async () => {
    render(<ListaExtintores pagina={pagina(["EXT-1", "EXT-2", "EXT-3"])} filtros={lerFiltros({})} />);

    const todos = screen.getByRole("checkbox", { name: /Selecionar todos desta página/ });
    await userEvent.click(todos);
    expect(within(barra()).getByText("3 selecionados")).toBeInTheDocument();

    await userEvent.click(todos);
    expect(screen.queryByRole("region", { name: "Etiquetas" })).not.toBeInTheDocument();
  });

  it("a seleção fica guardada entre páginas (sessionStorage)", async () => {
    const { unmount } = render(<ListaExtintores pagina={pagina(["EXT-1"])} filtros={lerFiltros({})} />);
    await userEvent.click(screen.getByRole("checkbox", { name: "Selecionar EXT-1 para etiqueta" }));
    unmount();

    render(<ListaExtintores pagina={pagina(["EXT-9"])} filtros={lerFiltros({ page: "2" })} />);

    expect(await within(barra()).findByText("1 selecionado")).toBeInTheDocument();
  });

  it("gera o PDF com os ids selecionados e baixa o arquivo", async () => {
    fetchMock.mockResolvedValueOnce(new Response("%PDF-1.4", { status: 200, headers: { "content-type": "application/pdf" } }));
    const clique = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});
    render(<ListaExtintores pagina={pagina(["EXT-1", "EXT-2"])} filtros={lerFiltros({})} />);

    await userEvent.click(screen.getByRole("checkbox", { name: "Selecionar EXT-1 para etiqueta" }));
    await userEvent.click(screen.getByRole("checkbox", { name: "Selecionar EXT-2 para etiqueta" }));
    await userEvent.click(within(barra()).getByRole("button", { name: "Gerar etiquetas" }));

    await vi.waitFor(() => expect(clique).toHaveBeenCalled());
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe("/api/extintores/etiquetas");
    expect(init.method).toBe("POST");
    expect(JSON.parse(init.body)).toEqual({ ids: ["id-EXT-1", "id-EXT-2"] });
    expect(init.headers.accept).toBe("application/pdf, application/json");
  });

  it("erro da API aparece na barra", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(422, "SELECAO_INVALIDA", "Extintor não encontrado: id-EXT-1"));
    render(<ListaExtintores pagina={pagina(["EXT-1"])} filtros={lerFiltros({})} />);

    await userEvent.click(screen.getByRole("checkbox", { name: "Selecionar EXT-1 para etiqueta" }));
    await userEvent.click(within(barra()).getByRole("button", { name: "Gerar etiquetas" }));

    expect(await within(barra()).findByRole("alert")).toHaveTextContent("Extintor não encontrado");
  });
});

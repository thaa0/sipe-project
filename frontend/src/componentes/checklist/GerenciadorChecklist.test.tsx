import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import type { ItemChecklist } from "@/lib/cliente/modelos";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { GerenciadorChecklist } from "./GerenciadorChecklist";

const item = (id: string, descricao: string, ordem: number, ativo = true): ItemChecklist => ({
  id_item_checklist: id,
  descricao,
  ordem,
  ativo,
  criado_em: "2026-10-03T10:00:00-03:00",
});
const LACRE = item("1", "Lacre intacto", 1);
const MANOMETRO = item("2", "Manômetro na faixa verde", 2);
const MANGUEIRA = item("3", "Mangueira sem rachaduras", 3);
const ANTIGO = item("9", "Item antigo", 4, false);

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

const ativos = () =>
  within(screen.getByRole("list", { name: "Itens ativos" }))
    .getAllByRole("listitem")
    .map((li) => li.textContent);
const chamada = (n: number) => ({ url: fetchMock.mock.calls[n][0], init: fetchMock.mock.calls[n][1] });

describe("GerenciadorChecklist", () => {
  it("lista ativos em ordem e inativos em seção separada", () => {
    render(<GerenciadorChecklist iniciais={[LACRE, MANOMETRO, ANTIGO]} />);

    expect(ativos()[0]).toContain("Lacre intacto");
    expect(ativos()[1]).toContain("Manômetro na faixa verde");
    const inativos = screen.getByRole("list", { name: "Itens inativos" });
    expect(within(inativos).getByText("Item antigo")).toBeInTheDocument();
    expect(within(inativos).getByRole("button", { name: "Reativar" })).toBeInTheDocument();
  });

  it("estado vazio orienta a criar o primeiro item", () => {
    render(<GerenciadorChecklist iniciais={[]} />);

    expect(screen.getByText(/Crie o primeiro item/)).toBeInTheDocument();
  });

  it("cria item: valida, envia e atualiza a lista", async () => {
    const NOVO = item("4", "Sinalização visível", 4);
    fetchMock.mockResolvedValueOnce(json(NOVO, 201)).mockResolvedValueOnce(json([LACRE, NOVO]));
    render(<GerenciadorChecklist iniciais={[LACRE]} />);

    await userEvent.click(screen.getByRole("button", { name: /Novo item/ }));
    await userEvent.click(screen.getByRole("button", { name: "Adicionar" }));
    expect(screen.getByText("Informe a descrição do item.")).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();

    await userEvent.type(screen.getByLabelText("Novo item"), "  Sinalização visível ");
    await userEvent.click(screen.getByRole("button", { name: "Adicionar" }));

    expect(await screen.findByText("Item adicionado ao fim da lista.")).toBeInTheDocument();
    expect(chamada(0).url).toBe("/api/checklist/itens");
    expect(chamada(0).init.method).toBe("POST");
    expect(JSON.parse(chamada(0).init.body)).toEqual({ descricao: "Sinalização visível" });
    expect(ativos()[1]).toContain("Sinalização visível");
  });

  it("edita a descrição de um item", async () => {
    fetchMock
      .mockResolvedValueOnce(json({ ...LACRE, descricao: "Lacre e pino intactos" }))
      .mockResolvedValueOnce(json([{ ...LACRE, descricao: "Lacre e pino intactos" }]));
    render(<GerenciadorChecklist iniciais={[LACRE]} />);

    await userEvent.click(screen.getByRole("button", { name: "Editar “Lacre intacto”" }));
    const campo = screen.getByLabelText("Descrição do item");
    await userEvent.clear(campo);
    await userEvent.type(campo, "Lacre e pino intactos");
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    expect(await screen.findByText("Item atualizado.")).toBeInTheDocument();
    expect(chamada(0).url).toBe("/api/checklist/itens/1");
    expect(chamada(0).init.method).toBe("PUT");
    expect(ativos()[0]).toContain("Lacre e pino intactos");
  });

  it("reordena localmente e salva enviando os ids na nova ordem", async () => {
    fetchMock.mockResolvedValueOnce(new Response(null, { status: 204 })).mockResolvedValueOnce(
      json([
        { ...MANGUEIRA, ordem: 1 },
        { ...LACRE, ordem: 2 },
        { ...MANOMETRO, ordem: 3 },
      ]),
    );
    render(<GerenciadorChecklist iniciais={[LACRE, MANOMETRO, MANGUEIRA]} />);

    expect(screen.getByRole("button", { name: "Subir “Lacre intacto”" })).toBeDisabled();
    await userEvent.click(screen.getByRole("button", { name: "Subir “Mangueira sem rachaduras”" }));
    await userEvent.click(screen.getByRole("button", { name: "Subir “Mangueira sem rachaduras”" }));
    expect(ativos()[0]).toContain("Mangueira");
    expect(fetchMock).not.toHaveBeenCalled();

    await userEvent.click(screen.getByRole("button", { name: "Salvar ordem" }));

    expect(await screen.findByText("Nova ordem salva.")).toBeInTheDocument();
    expect(chamada(0).url).toBe("/api/checklist/itens/ordem");
    expect(chamada(0).init.method).toBe("PUT");
    expect(JSON.parse(chamada(0).init.body)).toEqual({ ids_em_ordem: ["3", "1", "2"] });
    expect(screen.queryByRole("button", { name: "Salvar ordem" })).not.toBeInTheDocument();
  });

  it("desfazer volta à ordem salva sem chamar a API", async () => {
    render(<GerenciadorChecklist iniciais={[LACRE, MANOMETRO]} />);

    await userEvent.click(screen.getByRole("button", { name: "Descer “Lacre intacto”" }));
    await userEvent.click(screen.getByRole("button", { name: "Desfazer" }));

    expect(ativos()[0]).toContain("Lacre intacto");
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("desativa só depois de confirmar e o item vai para os inativos", async () => {
    fetchMock
      .mockResolvedValueOnce(json({ ...MANOMETRO, ativo: false }))
      .mockResolvedValueOnce(json([LACRE, { ...MANOMETRO, ativo: false }]));
    render(<GerenciadorChecklist iniciais={[LACRE, MANOMETRO]} />);

    const linha = screen.getByText("Manômetro na faixa verde").closest("li")!;
    await userEvent.click(within(linha).getByRole("button", { name: "Desativar" }));
    expect(screen.getByRole("heading", { name: "Desativar este item?" })).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "Cancelar" }));
    expect(fetchMock).not.toHaveBeenCalled();

    await userEvent.click(within(linha).getByRole("button", { name: "Desativar" }));
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Desativar" }));

    expect(await screen.findByText("Item desativado.")).toBeInTheDocument();
    expect(chamada(0).url).toBe("/api/checklist/itens/2/ativo");
    expect(JSON.parse(chamada(0).init.body)).toEqual({ ativo: false });
    expect(within(screen.getByRole("list", { name: "Itens inativos" })).getByText("Manômetro na faixa verde")).toBeInTheDocument();
  });

  it("mostra o erro da API", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(422, "ORDEM_INVALIDA", "A lista deve conter todos os itens ativos, e somente eles."));
    render(<GerenciadorChecklist iniciais={[LACRE, MANOMETRO]} />);

    await userEvent.click(screen.getByRole("button", { name: "Descer “Lacre intacto”" }));
    await userEvent.click(screen.getByRole("button", { name: "Salvar ordem" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("A lista deve conter todos os itens ativos");
  });
});

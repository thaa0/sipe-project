import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import type { Usuario } from "@/lib/cliente/modelos";

import { json, mockFetch } from "../../../testes/respostas";

import { PainelUsuarios } from "./PainelUsuarios";

const ana: Usuario = {
  id_usuario: "1", nome: "Ana Gestora", email: "ana@ifba.edu.br", perfil: "gestor", ativo: true,
  criado_em: "2026-10-01T10:00:00-03:00",
};
const bia: Usuario = { ...ana, id_usuario: "2", nome: "Bia Gestora", email: "bia@ifba.edu.br", ativo: false };

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

const linha = (nome: string) => screen.getByText(nome).closest("tr")!;
const interruptor = (nome: string) => within(linha(nome)).getByRole("switch");

describe("PainelUsuarios", () => {
  it("lista nome, e-mail e situação", () => {
    render(<PainelUsuarios recurso="gestores" iniciais={[ana, bia]} idUsuarioLogado="admin" />);

    expect(screen.getByRole("heading", { name: "Gestores" })).toBeInTheDocument();
    expect(within(linha("Ana Gestora")).getByText("ana@ifba.edu.br")).toBeInTheDocument();
    expect(interruptor("Ana Gestora")).toHaveAttribute("aria-checked", "true");
    expect(interruptor("Bia Gestora")).toHaveAttribute("aria-checked", "false");
  });

  it("mostra estado vazio", () => {
    render(<PainelUsuarios recurso="inspetores" iniciais={[]} idUsuarioLogado="g" />);

    expect(screen.getByText("Nenhum Inspetor cadastrado ainda.")).toBeInTheDocument();
  });

  it("cadastra e atualiza a lista", async () => {
    const novo = { ...ana, id_usuario: "3", nome: "Caio Gestor", email: "caio@ifba.edu.br" };
    fetchMock.mockResolvedValueOnce(json(novo, 201)).mockResolvedValueOnce(json([ana, bia, novo]));
    render(<PainelUsuarios recurso="gestores" iniciais={[ana, bia]} idUsuarioLogado="admin" />);

    await userEvent.click(screen.getByRole("button", { name: /Novo Gestor/ }));
    await userEvent.type(screen.getByLabelText("Nome"), "Caio Gestor");
    await userEvent.type(screen.getByLabelText("E-mail"), "caio@ifba.edu.br");
    await userEvent.type(screen.getByLabelText("Senha inicial"), "senha-forte-1");
    await userEvent.click(screen.getByRole("button", { name: "Cadastrar" }));

    expect(await screen.findByText("Cadastro concluído: Caio Gestor.")).toBeInTheDocument();
    expect(screen.getByText("caio@ifba.edu.br")).toBeInTheDocument();
    expect(fetchMock).toHaveBeenLastCalledWith("/api/gestores", expect.anything());
  });

  it("pede confirmação antes de desativar; cancelar não chama a API", async () => {
    render(<PainelUsuarios recurso="gestores" iniciais={[ana]} idUsuarioLogado="admin" />);

    await userEvent.click(interruptor("Ana Gestora"));
    expect(screen.getByRole("heading", { name: "Desativar Ana Gestora?" })).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "Cancelar" }));

    expect(fetchMock).not.toHaveBeenCalled();
    expect(interruptor("Ana Gestora")).toHaveAttribute("aria-checked", "true");
  });

  it("confirma, chama o endpoint certo e atualiza a lista", async () => {
    fetchMock.mockResolvedValueOnce(json({ ...ana, ativo: false })).mockResolvedValueOnce(json([{ ...ana, ativo: false }]));
    render(<PainelUsuarios recurso="gestores" iniciais={[ana]} idUsuarioLogado="admin" />);

    await userEvent.click(interruptor("Ana Gestora"));
    await userEvent.click(screen.getByRole("button", { name: "Desativar" }));

    expect(await screen.findByText("Ana Gestora: situação alterada para Inativo.")).toBeInTheDocument();
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe("/api/gestores/1/ativo");
    expect(init.method).toBe("PATCH");
    expect(JSON.parse(init.body)).toEqual({ ativo: false });
    expect(interruptor("Ana Gestora")).toHaveAttribute("aria-checked", "false");
  });

  it("reativar não pede confirmação", async () => {
    fetchMock.mockResolvedValueOnce(json({ ...bia, ativo: true })).mockResolvedValueOnce(json([{ ...bia, ativo: true }]));
    render(<PainelUsuarios recurso="gestores" iniciais={[bia]} idUsuarioLogado="admin" />);

    await userEvent.click(interruptor("Bia Gestora"));

    expect(await screen.findByText("Bia Gestora: situação alterada para Ativo.")).toBeInTheDocument();
    expect(JSON.parse(fetchMock.mock.calls[0][1].body)).toEqual({ ativo: true });
  });

  it("desabilita o interruptor na linha do próprio usuário logado", () => {
    render(<PainelUsuarios recurso="inspetores" iniciais={[ana, bia]} idUsuarioLogado="1" />);

    expect(interruptor("Ana Gestora")).toBeDisabled();
    expect(interruptor("Bia Gestora")).toBeEnabled();
  });
});

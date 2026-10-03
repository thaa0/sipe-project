import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { FormularioUsuario } from "./FormularioUsuario";

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

async function preencher(nome: string, email: string, senha: string) {
  if (nome) await userEvent.type(screen.getByLabelText("Nome"), nome);
  if (email) await userEvent.type(screen.getByLabelText("E-mail"), email);
  if (senha) await userEvent.type(screen.getByLabelText("Senha inicial"), senha);
  await userEvent.click(screen.getByRole("button", { name: "Cadastrar" }));
}

describe("FormularioUsuario", () => {
  it("valida nome, e-mail e senha antes de enviar", async () => {
    render(<FormularioUsuario recurso="gestores" titulo="Novo Gestor" aoCadastrar={vi.fn()} aoCancelar={vi.fn()} />);

    await preencher("", "invalido", "123");

    expect(screen.getByText("Informe o nome.")).toBeInTheDocument();
    expect(screen.getByText("Informe um e-mail válido.")).toBeInTheDocument();
    expect(screen.getByText("A senha deve ter pelo menos 8 caracteres.")).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("cadastra no recurso certo e avisa quem chamou", async () => {
    const aoCadastrar = vi.fn();
    const criado = { id_usuario: "9", nome: "Ivo", email: "ivo@ifba.edu.br", perfil: "inspetor", ativo: true };
    fetchMock.mockResolvedValueOnce(json(criado, 201));
    render(<FormularioUsuario recurso="inspetores" titulo="Novo Inspetor" aoCadastrar={aoCadastrar} aoCancelar={vi.fn()} />);

    await preencher("Ivo", "ivo@ifba.edu.br", "senha-forte-1");

    expect(fetchMock).toHaveBeenCalledWith("/api/inspetores", expect.objectContaining({ method: "POST" }));
    expect(aoCadastrar).toHaveBeenCalledWith(criado);
  });

  it("e-mail já cadastrado (409) aparece no campo e-mail", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(409, "EMAIL_JA_CADASTRADO", "Já existe um usuário com este e-mail."));
    render(<FormularioUsuario recurso="gestores" titulo="Novo Gestor" aoCadastrar={vi.fn()} aoCancelar={vi.fn()} />);

    await preencher("Ana", "ana@ifba.edu.br", "senha-forte-1");

    expect(await screen.findByText("Este e-mail já está cadastrado.")).toBeInTheDocument();
    expect(screen.getByLabelText("E-mail")).toHaveAttribute("aria-invalid", "true");
  });

  it("erros de campo da API (422) aparecem em cada campo", async () => {
    fetchMock.mockResolvedValueOnce(
      erroApi(422, "DADOS_INVALIDOS", "Há campos inválidos.", [{ campo: "nome", mensagem: "Nome longo demais." }]),
    );
    render(<FormularioUsuario recurso="gestores" titulo="Novo Gestor" aoCadastrar={vi.fn()} aoCancelar={vi.fn()} />);

    await preencher("Ana", "ana@ifba.edu.br", "senha-forte-1");

    expect(await screen.findByText("Nome longo demais.")).toBeInTheDocument();
  });
});

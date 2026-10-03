import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { erroApi, json, mockFetch } from "../../testes/respostas";

import { FormularioLogin } from "./FormularioLogin";

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

async function preencherEEntrar(email: string, senha: string) {
  if (email) await userEvent.type(screen.getByLabelText("E-mail"), email);
  if (senha) await userEvent.type(screen.getByLabelText("Senha"), senha);
  await userEvent.click(screen.getByRole("button", { name: "Entrar" }));
}

describe("FormularioLogin", () => {
  it("valida os campos antes de enviar", async () => {
    render(<FormularioLogin destino="/" aoEntrar={vi.fn()} />);

    await preencherEEntrar("nao-e-email", "");

    expect(screen.getByText("Informe um e-mail válido.")).toBeInTheDocument();
    expect(screen.getByText("Informe a senha.")).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("entra e vai para o destino", async () => {
    const aoEntrar = vi.fn();
    fetchMock.mockResolvedValueOnce(json({ usuario: { nome: "Ana" } }));
    render(<FormularioLogin destino="/gestores" aoEntrar={aoEntrar} />);

    await preencherEEntrar(" ana@ifba.edu.br ", "segredo123");

    expect(fetchMock).toHaveBeenCalledWith("/api/auth/login", expect.objectContaining({ method: "POST" }));
    expect(JSON.parse(fetchMock.mock.calls[0][1].body)).toEqual({ email: "ana@ifba.edu.br", senha: "segredo123" });
    expect(aoEntrar).toHaveBeenCalledWith("/gestores");
  });

  it("mostra Credenciais inválidas no 401", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(401, "CREDENCIAIS_INVALIDAS", "Credenciais inválidas."));
    render(<FormularioLogin destino="/" aoEntrar={vi.fn()} />);

    await preencherEEntrar("ana@ifba.edu.br", "errada");

    expect(await screen.findByRole("alert")).toHaveTextContent("Credenciais inválidas.");
  });

  it("mostra mensagem de indisponibilidade em falha de rede", async () => {
    fetchMock.mockRejectedValueOnce(new TypeError("Failed to fetch"));
    render(<FormularioLogin destino="/" aoEntrar={vi.fn()} />);

    await preencherEEntrar("ana@ifba.edu.br", "segredo123");

    expect(await screen.findByRole("alert")).toHaveTextContent("Não foi possível conectar");
  });

  it("nenhum token fica acessível ao JavaScript (document.cookie)", async () => {
    fetchMock.mockResolvedValueOnce(json({ usuario: { nome: "Ana" } }));
    render(<FormularioLogin destino="/" aoEntrar={vi.fn()} />);

    await preencherEEntrar("ana@ifba.edu.br", "segredo123");

    expect(document.cookie).not.toMatch(/sipe_access|sipe_refresh/);
  });
});

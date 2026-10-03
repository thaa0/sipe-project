import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import { erroApi, json, mockFetch } from "../../testes/respostas";

import { FormularioConfiguracao } from "./FormularioConfiguracao";

const INICIAL = {
  frequencia_inspecao_dias: 90,
  dias_antecedencia_alerta: 15,
  atualizado_em: "2026-10-01T10:00:00-03:00",
};

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

async function salvarCom(valor: string) {
  const campo = screen.getByLabelText("Intervalo de inspeção (dias)");
  await userEvent.clear(campo);
  if (valor) await userEvent.type(campo, valor);
  await userEvent.click(screen.getByRole("button", { name: "Salvar" }));
}

describe("FormularioConfiguracao", () => {
  it("mostra o valor atual, a última atualização e não mostra a antecedência", () => {
    render(<FormularioConfiguracao inicial={INICIAL} />);

    expect(screen.getByLabelText("Intervalo de inspeção (dias)")).toHaveValue(90);
    expect(screen.getByText(/Última atualização/)).toHaveTextContent("01/10/2026");
    expect(screen.queryByText(/antecedência/i)).not.toBeInTheDocument();
  });

  it.each([
    ["", "Informe o intervalo em dias."],
    ["0", "O intervalo deve ser de pelo menos 1 dia."],
    ["-5", "O intervalo deve ser de pelo menos 1 dia."],
  ])("valida o campo com '%s'", async (valor, mensagem) => {
    render(<FormularioConfiguracao inicial={INICIAL} />);

    await salvarCom(valor);

    expect(screen.getByText(mensagem)).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("salva, mostra sucesso e a nova data", async () => {
    fetchMock.mockResolvedValueOnce(
      json({ ...INICIAL, frequencia_inspecao_dias: 30, atualizado_em: "2026-10-03T09:15:00-03:00" }),
    );
    render(<FormularioConfiguracao inicial={INICIAL} />);

    await salvarCom("30");

    expect(await screen.findByRole("status")).toHaveTextContent("Configuração salva.");
    expect(fetchMock).toHaveBeenCalledWith("/api/configuracao", expect.objectContaining({ method: "PATCH" }));
    expect(JSON.parse(fetchMock.mock.calls[0][1].body)).toEqual({ frequencia_inspecao_dias: 30 });
    expect(screen.getByText(/Última atualização/)).toHaveTextContent("03/10/2026 às 09:15");
  });

  it("mostra a mensagem da API quando ela recusa (422)", async () => {
    fetchMock.mockResolvedValueOnce(
      erroApi(422, "CONFIG_INVALIDA", "O intervalo de inspeção deve ser um número inteiro maior ou igual a 1."),
    );
    render(<FormularioConfiguracao inicial={INICIAL} />);

    await salvarCom("10");

    expect(await screen.findByText(/deve ser um número inteiro maior ou igual a 1/)).toBeInTheDocument();
    expect(screen.queryByRole("status")).not.toBeInTheDocument();
  });
});

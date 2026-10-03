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
const INTERVALO = "Intervalo de inspeção (dias)";
const ANTECEDENCIA = "Antecedência do alerta (dias)";

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

async function preencher(rotulo: string, valor: string) {
  const campo = screen.getByLabelText(rotulo);
  await userEvent.clear(campo);
  if (valor) await userEvent.type(campo, valor);
}

const salvar = () => userEvent.click(screen.getByRole("button", { name: "Salvar" }));
const corpoEnviado = () => JSON.parse(fetchMock.mock.calls[0][1].body);

describe("FormularioConfiguracao", () => {
  it("mostra os valores atuais e a última atualização", () => {
    render(<FormularioConfiguracao inicial={INICIAL} />);

    expect(screen.getByLabelText(INTERVALO)).toHaveValue(90);
    expect(screen.getByLabelText(ANTECEDENCIA)).toHaveValue(15);
    expect(screen.getByText(/Última atualização/)).toHaveTextContent("01/10/2026 às 10:00");
  });

  it.each([
    [INTERVALO, "", "Informe o número de dias."],
    [INTERVALO, "0", "O mínimo é 1 dia."],
    [INTERVALO, "-5", "O mínimo é 1 dia."],
    [ANTECEDENCIA, "", "Informe o número de dias."],
    [ANTECEDENCIA, "0", "O mínimo é 1 dia."],
    [ANTECEDENCIA, "-2", "O mínimo é 1 dia."],
  ])("valida %s com '%s'", async (rotulo, valor, mensagem) => {
    render(<FormularioConfiguracao inicial={INICIAL} />);

    await preencher(rotulo, valor);
    await salvar();

    expect(screen.getByText(mensagem)).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("envia só a antecedência quando só ela muda", async () => {
    fetchMock.mockResolvedValueOnce(json({ ...INICIAL, dias_antecedencia_alerta: 20 }));
    render(<FormularioConfiguracao inicial={INICIAL} />);

    await preencher(ANTECEDENCIA, "20");
    await salvar();

    expect(await screen.findByRole("status")).toHaveTextContent("Configuração salva.");
    expect(fetchMock).toHaveBeenCalledWith("/api/configuracao", expect.objectContaining({ method: "PATCH" }));
    expect(corpoEnviado()).toEqual({ dias_antecedencia_alerta: 20 });
  });

  it("envia os dois campos juntos quando ambos mudam e mostra a nova data", async () => {
    fetchMock.mockResolvedValueOnce(
      json({ frequencia_inspecao_dias: 30, dias_antecedencia_alerta: 10, atualizado_em: "2026-10-03T09:15:00-03:00" }),
    );
    render(<FormularioConfiguracao inicial={INICIAL} />);

    await preencher(INTERVALO, "30");
    await preencher(ANTECEDENCIA, "10");
    await salvar();

    expect(await screen.findByRole("status")).toHaveTextContent("Configuração salva.");
    expect(corpoEnviado()).toEqual({ frequencia_inspecao_dias: 30, dias_antecedencia_alerta: 10 });
    expect(screen.getByText(/Última atualização/)).toHaveTextContent("03/10/2026 às 09:15");
  });

  it("sem alterações não chama a API", async () => {
    render(<FormularioConfiguracao inicial={INICIAL} />);

    await salvar();

    expect(screen.getByRole("status")).toHaveTextContent("Nenhuma alteração para salvar.");
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("mostra no campo o erro devolvido pela API (422)", async () => {
    fetchMock.mockResolvedValueOnce(
      erroApi(422, "CONFIG_INVALIDA", "Inválido.", [
        { campo: "dias_antecedencia_alerta", mensagem: "A antecedência do alerta deve ser um número inteiro maior ou igual a 1." },
      ]),
    );
    render(<FormularioConfiguracao inicial={INICIAL} />);

    await preencher(ANTECEDENCIA, "5");
    await salvar();

    expect(await screen.findByText(/A antecedência do alerta deve ser/)).toBeInTheDocument();
    expect(screen.queryByText("Configuração salva.")).not.toBeInTheDocument();
  });
});

import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import type { RegraVencimento } from "@/lib/cliente/modelos";

import { erroApi, json, mockFetch } from "../../testes/respostas";

import { RegrasVencimento } from "./RegrasVencimento";

const REGRAS: RegraVencimento[] = [
  { id_regra: "1", tipo_agente: "po_quimico", prazo_recarga_meses: 12, prazo_teste_hidrostatico_meses: 60 },
  { id_regra: "2", tipo_agente: "agua", prazo_recarga_meses: 12, prazo_teste_hidrostatico_meses: 60 },
  { id_regra: "3", tipo_agente: "co2", prazo_recarga_meses: 6, prazo_teste_hidrostatico_meses: 60 },
];

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

const formularioCo2 = () => screen.getByRole("form", { name: "Prazos de CO2" });

describe("RegrasVencimento", () => {
  it("Gestor vê os três tipos com rótulos amigáveis, só leitura", () => {
    render(<RegrasVencimento iniciais={REGRAS} podeEditar={false} />);

    expect(screen.getByRole("heading", { name: "Pó químico" })).toBeInTheDocument();
    expect(screen.getByRole("heading", { name: "Água" })).toBeInTheDocument();
    expect(screen.getByRole("heading", { name: "CO2" })).toBeInTheDocument();
    expect(screen.getByText("6 meses")).toBeInTheDocument();
    expect(screen.queryByRole("textbox")).not.toBeInTheDocument();
    expect(screen.queryByRole("spinbutton")).not.toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Salvar" })).not.toBeInTheDocument();
  });

  it("Admin edita: altera recarga do CO2 para 4 e salva com PUT no tipo certo", async () => {
    fetchMock.mockResolvedValueOnce(json({ ...REGRAS[2], prazo_recarga_meses: 4 }));
    render(<RegrasVencimento iniciais={REGRAS} podeEditar />);

    const campo = within(formularioCo2()).getByLabelText("Recarga (meses)");
    await userEvent.clear(campo);
    await userEvent.type(campo, "4");
    await userEvent.click(within(formularioCo2()).getByRole("button", { name: "Salvar" }));

    expect(await within(formularioCo2()).findByRole("status")).toHaveTextContent("Prazos salvos.");
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe("/api/regras-vencimento/co2");
    expect(init.method).toBe("PUT");
    expect(JSON.parse(init.body)).toEqual({ prazo_recarga_meses: 4, prazo_teste_hidrostatico_meses: 60 });
  });

  it.each([
    ["0", "O mínimo é 1 mês."],
    ["-3", "O mínimo é 1 mês."],
    ["", "Informe o número de meses."],
  ])("valida o prazo '%s' antes de enviar", async (valor, mensagem) => {
    render(<RegrasVencimento iniciais={REGRAS} podeEditar />);

    const campo = within(formularioCo2()).getByLabelText("Teste hidrostático (meses)");
    await userEvent.clear(campo);
    if (valor) await userEvent.type(campo, valor);
    await userEvent.click(within(formularioCo2()).getByRole("button", { name: "Salvar" }));

    expect(within(formularioCo2()).getByText(mensagem)).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("mostra no campo o erro devolvido pela API (422)", async () => {
    fetchMock.mockResolvedValueOnce(
      erroApi(422, "REGRA_INVALIDA", "Prazos inválidos.", [
        { campo: "prazo_recarga_meses", mensagem: "O prazo de recarga deve ser de pelo menos 1 mês." },
      ]),
    );
    render(<RegrasVencimento iniciais={REGRAS} podeEditar />);

    await userEvent.click(within(formularioCo2()).getByRole("button", { name: "Salvar" }));

    expect(await within(formularioCo2()).findByText("O prazo de recarga deve ser de pelo menos 1 mês.")).toBeInTheDocument();
  });
});

import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { ImportacaoExtintores } from "./ImportacaoExtintores";

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

const planilha = () => new File(["cod_extintor;..."], "extintores.csv", { type: "text/csv" });

async function escolherEImportar() {
  await userEvent.upload(screen.getByLabelText("Planilha (.csv)"), planilha());
  await userEvent.click(screen.getByRole("button", { name: "Importar" }));
}

describe("ImportacaoExtintores", () => {
  it("oferece o modelo para baixar", () => {
    render(<ImportacaoExtintores />);

    expect(screen.getByRole("link", { name: "Baixe o modelo da planilha" })).toHaveAttribute(
      "href",
      "/api/extintores/lote/modelo",
    );
  });

  it("sem arquivo escolhido não envia", async () => {
    render(<ImportacaoExtintores />);

    await userEvent.click(screen.getByRole("button", { name: "Importar" }));

    expect(screen.getByText("Escolha o arquivo .csv da planilha.")).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("envia o arquivo em multipart e mostra a quantidade importada", async () => {
    fetchMock.mockResolvedValueOnce(json({ total_criados: 12 }, 201));
    render(<ImportacaoExtintores />);

    await escolherEImportar();

    expect(await screen.findByRole("status")).toHaveTextContent("12 extintores importados.");
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe("/api/extintores/lote");
    expect(init.method).toBe("POST");
    expect(init.body).toBeInstanceOf(FormData);
    expect((init.body as FormData).get("arquivo")).toBeInstanceOf(File);
    expect(init.headers["content-type"]).toBeUndefined();
  });

  it("LOTE_INVALIDO mostra que nada foi importado e a tabela de erros", async () => {
    fetchMock.mockResolvedValueOnce(
      erroApi(422, "LOTE_INVALIDO", "A planilha tem erros e nada foi importado. Corrija e envie de novo.", [
        { campo: "data_fabricacao", coluna: "data_fabricacao", linha: 5, mensagem: "Data inválida. Use o formato DD-MM-AAAA." },
        { campo: "cod_extintor", coluna: "cod_extintor", linha: 7, mensagem: "Código repetido no arquivo (já aparece na linha 2)." },
      ]),
    );
    render(<ImportacaoExtintores />);

    await escolherEImportar();

    expect(await screen.findByRole("alert")).toHaveTextContent("Nada foi importado.");
    const linhas = within(screen.getByRole("table")).getAllByRole("row").slice(1);
    expect(linhas).toHaveLength(2);
    const texto = (i: number) => linhas[i].textContent!.replaceAll("\u200B", "");
    expect(texto(0)).toBe("5data_fabricacaoData inválida. Use o formato DD-MM-AAAA.");
    expect(texto(1)).toContain("7cod_extintor");
  });
});

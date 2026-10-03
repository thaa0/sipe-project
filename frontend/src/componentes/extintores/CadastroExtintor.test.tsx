import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import type { Extintor } from "@/lib/cliente/modelos";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { CadastroExtintor } from "./CadastroExtintor";

const CRIADO: Extintor = {
  id_extintor: "0b6f2c9e-1d7a-4c55-9b1e-2f5a8d3c7e11",
  cod_extintor: "EXT-001",
  tipo_agente: "co2",
  capacidade: "6 kg",
  data_fabricacao: "2024-01-15",
  data_ultima_recarga: null,
  data_ultimo_teste_hidrostatico: null,
  data_ultima_inspecao: "2026-09-10",
  localizacao: "Bloco A",
  posicao_x: null,
  posicao_y: null,
  situacao: "vencido",
  ativo: true,
  criado_em: "2026-10-03T10:00:00-03:00",
  vencimentos: { recarga: "2024-07-15", teste_hidrostatico: "2029-01-15", inspecao: "2026-10-10" },
};

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

async function preencherObrigatorios() {
  await userEvent.type(screen.getByLabelText("Código do extintor"), " EXT-001 ");
  await userEvent.click(screen.getByRole("radio", { name: "CO2" }));
  await userEvent.type(screen.getByLabelText("Capacidade"), "6 kg");
  await userEvent.type(screen.getByLabelText("Localização"), "Bloco A");
  await userEvent.type(screen.getByLabelText("Fabricação"), "2024-01-15");
  await userEvent.type(screen.getByLabelText("Última inspeção"), "2026-09-10");
}

const cadastrar = () => userEvent.click(screen.getByRole("button", { name: "Cadastrar extintor" }));

describe("CadastroExtintor", () => {
  it("valida os obrigatórios antes de enviar", async () => {
    render(<CadastroExtintor />);

    await cadastrar();

    expect(screen.getAllByText("Campo obrigatório.")).toHaveLength(5);
    expect(screen.getByText("Escolha o tipo.")).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("envia os campos (opcionais vazios como null) e mostra QR, situação e vencimentos", async () => {
    fetchMock.mockResolvedValueOnce(json(CRIADO, 201));
    render(<CadastroExtintor />);

    await preencherObrigatorios();
    await cadastrar();

    expect(await screen.findByRole("status")).toHaveTextContent("Extintor cadastrado.");
    expect(JSON.parse(fetchMock.mock.calls[0][1].body)).toEqual({
      cod_extintor: "EXT-001",
      tipo_agente: "co2",
      capacidade: "6 kg",
      data_fabricacao: "2024-01-15",
      data_ultima_recarga: null,
      data_ultimo_teste_hidrostatico: null,
      data_ultima_inspecao: "2026-09-10",
      localizacao: "Bloco A",
    });
    expect(screen.getByRole("img", { name: "QR code do extintor EXT-001" })).toHaveAttribute(
      "src",
      `/api/extintores/${CRIADO.id_extintor}/qrcode`,
    );
    expect(screen.getByText("Vencido")).toBeInTheDocument();
    expect(screen.getByText("15/07/2024")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Baixar QR" })).toHaveAttribute("download", "qr-EXT-001.png");
  });

  it("código duplicado (409) aparece no campo do código", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(409, "COD_EXTINTOR_DUPLICADO", "Já existe um extintor com este código."));
    render(<CadastroExtintor />);

    await preencherObrigatorios();
    await cadastrar();

    expect(await screen.findByText("Já existe um extintor com este código.")).toBeInTheDocument();
    expect(screen.getByLabelText("Código do extintor")).toHaveAttribute("aria-invalid", "true");
  });

  it("erros de campo da API (422) aparecem em cada campo", async () => {
    fetchMock.mockResolvedValueOnce(
      erroApi(422, "DADOS_INVALIDOS", "Inválido.", [
        { campo: "data_fabricacao", mensagem: "Data inválida. Use o formato AAAA-MM-DD." },
      ]),
    );
    render(<CadastroExtintor />);

    await preencherObrigatorios();
    await cadastrar();

    expect(await screen.findByText("Data inválida. Use o formato AAAA-MM-DD.")).toBeInTheDocument();
  });

  it("cadastrar outro volta ao formulário vazio", async () => {
    fetchMock.mockResolvedValueOnce(json(CRIADO, 201));
    render(<CadastroExtintor />);
    await preencherObrigatorios();
    await cadastrar();

    await userEvent.click(await screen.findByRole("button", { name: "Cadastrar outro" }));

    expect(screen.getByLabelText("Código do extintor")).toHaveValue("");
    expect(screen.getByRole("radio", { name: "CO2" })).not.toBeChecked();
  });
});

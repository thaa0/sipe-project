import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import type { Extintor } from "@/lib/cliente/modelos";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { EdicaoExtintor } from "./EdicaoExtintor";

const EXTINTOR: Extintor = {
  id_extintor: "0b6f2c9e-1d7a-4c55-9b1e-2f5a8d3c7e11",
  cod_extintor: "EXT-001",
  tipo_agente: "agua",
  capacidade: "10 L",
  data_fabricacao: "2024-01-15",
  data_ultima_recarga: "2026-02-01",
  data_ultimo_teste_hidrostatico: null,
  data_ultima_inspecao: "2026-09-10",
  localizacao: "Bloco A",
  posicao_x: null,
  posicao_y: null,
  situacao: "em_dia",
  ativo: true,
  criado_em: "2026-10-03T10:00:00-03:00",
  vencimentos: { recarga: "2027-02-01", teste_hidrostatico: "2029-01-15", inspecao: "2026-10-10" },
};

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

describe("EdicaoExtintor", () => {
  it("abre com os dados atuais preenchidos", () => {
    render(<EdicaoExtintor extintor={EXTINTOR} />);

    expect(screen.getByLabelText("Código do extintor")).toHaveValue("EXT-001");
    expect(screen.getByRole("radio", { name: "Água" })).toBeChecked();
    expect(screen.getByLabelText("Localização")).toHaveValue("Bloco A");
    expect(screen.getByLabelText(/Última recarga/)).toHaveValue("2026-02-01");
    expect(screen.getByLabelText(/Último teste hidrostático/)).toHaveValue("");
  });

  it("salva com PUT no mesmo id e mostra os vencimentos recalculados", async () => {
    fetchMock.mockResolvedValueOnce(
      json({ ...EXTINTOR, localizacao: "Bloco C", vencimentos: { ...EXTINTOR.vencimentos, recarga: "2027-05-01" } }),
    );
    render(<EdicaoExtintor extintor={EXTINTOR} />);

    const local = screen.getByLabelText("Localização");
    await userEvent.clear(local);
    await userEvent.type(local, "Bloco C");
    await userEvent.click(screen.getByRole("button", { name: "Salvar alterações" }));

    expect(await screen.findByRole("status")).toHaveTextContent("Alterações salvas.");
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe(`/api/extintores/${EXTINTOR.id_extintor}`);
    expect(init.method).toBe("PUT");
    expect(JSON.parse(init.body)).toMatchObject({ localizacao: "Bloco C", data_ultimo_teste_hidrostatico: null });
    expect(screen.getByText("01/05/2027")).toBeInTheDocument();
  });

  it("código de outro extintor (409) aparece no campo", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(409, "COD_EXTINTOR_DUPLICADO", "Já existe."));
    render(<EdicaoExtintor extintor={EXTINTOR} />);

    await userEvent.click(screen.getByRole("button", { name: "Salvar alterações" }));

    expect(await screen.findByText("Já existe um extintor com este código.")).toBeInTheDocument();
  });
});

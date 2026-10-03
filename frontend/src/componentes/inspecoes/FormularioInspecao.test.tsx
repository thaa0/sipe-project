import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import type { ContextoInspecao } from "@/lib/cliente/modelos";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { FormularioInspecao } from "./FormularioInspecao";

vi.mock("@/lib/foto", async (original) => ({
  ...(await original<typeof import("@/lib/foto")>()),
  prepararFoto: vi.fn(async () => new Blob([new Uint8Array([0xff, 0xd8, 0xff, 1])], { type: "image/jpeg" })),
}));

const CONTEXTO: ContextoInspecao = {
  id_extintor: "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b",
  cod_extintor: "EXT-001",
  tipo_agente: "co2",
  capacidade: "6 kg",
  localizacao: "Bloco A",
  posicionado: true,
  checklist: [
    { id_item_checklist: "item-lacre", descricao: "Lacre intacto", ordem: 1 },
    { id_item_checklist: "item-manometro", descricao: "Manômetro na faixa verde", ordem: 2 },
  ],
};

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
  vi.stubGlobal("URL", Object.assign(URL, { createObjectURL: vi.fn(() => "blob:previa"), revokeObjectURL: vi.fn() }));
});

const item = (descricao: string) =>
  screen.getAllByRole("group").find((g) => g.querySelector("legend")?.textContent?.includes(descricao))!;
const responder = (descricao: string, opcao: string) =>
  userEvent.click(within(item(descricao)).getByRole("radio", { name: opcao }));
const registrar = () => userEvent.click(screen.getByRole("button", { name: "Registrar inspeção" }));

async function dadosEnviados() {
  const [url, init] = fetchMock.mock.calls[0];
  const corpo = init.body as FormData;
  return { url, init, corpo, dados: JSON.parse(await (corpo.get("dados") as Blob).text()) };
}

describe("FormularioInspecao", () => {
  it("não envia com itens sem resposta e aponta cada um", async () => {
    render(<FormularioInspecao contexto={CONTEXTO} />);
    await responder("Lacre intacto", "Conforme");

    await registrar();

    expect(screen.getByRole("alert")).toHaveTextContent("Falta responder 1 item do checklist.");
    expect(within(item("Manômetro")).getByText("Escolha uma opção.")).toBeInTheDocument();
    expect(within(item("Lacre")).queryByText("Escolha uma opção.")).not.toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("envia respostas, observações, recarga e hora do aparelho e mostra o resultado", async () => {
    fetchMock.mockResolvedValueOnce(json({ id_inspecao: "i-1", status_geral: "nao_conforme" }, 201));
    render(<FormularioInspecao contexto={CONTEXTO} />);

    await responder("Lacre intacto", "Conforme");
    await responder("Manômetro", "Não conforme");
    await userEvent.type(within(item("Manômetro").parentElement!).getByLabelText(/Observação/), " Ponteiro no vermelho ");
    await userEvent.type(screen.getByLabelText(/Observação geral/), "Trocar na próxima recarga");
    await userEvent.click(screen.getByRole("checkbox", { name: "Recarga realizada" }));
    await userEvent.clear(screen.getByLabelText("Data"));
    await userEvent.type(screen.getByLabelText("Data"), "2026-10-01");
    await registrar();

    const { url, init, corpo, dados } = await dadosEnviados();
    expect(url).toBe("/api/inspecoes");
    expect(init.method).toBe("POST");
    expect(corpo.get("foto")).toBeNull();
    expect(dados).toMatchObject({
      extintor_id: CONTEXTO.id_extintor,
      observacao_geral: "Trocar na próxima recarga",
      recarga_realizada_em: "2026-10-01",
      teste_hidrostatico_realizado_em: null,
      itens: [
        { item_checklist_id: "item-lacre", status: "conforme", observacao: null },
        { item_checklist_id: "item-manometro", status: "nao_conforme", observacao: "Ponteiro no vermelho" },
      ],
    });
    expect(dados.data_inspecao).toMatch(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}[+-]\d{2}:\d{2}$/);
    expect(await screen.findByRole("status")).toHaveTextContent("Inspeção do extintor EXT-001 registrada.");
    expect(screen.getByText("Não conforme")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Escanear próximo extintor" })).toHaveAttribute("href", "/inspecoes/escanear");
  });

  it("marca os itens restantes como conforme em um toque", async () => {
    fetchMock.mockResolvedValueOnce(json({ id_inspecao: "i-2", status_geral: "conforme" }, 201));
    render(<FormularioInspecao contexto={CONTEXTO} />);
    await responder("Manômetro", "Não aplicável");

    await userEvent.click(screen.getByRole("button", { name: "Marcar restantes como conforme" }));
    await registrar();

    const { dados } = await dadosEnviados();
    expect(dados.itens.map((i: { status: string }) => i.status)).toEqual(["conforme", "nao_aplicavel"]);
  });

  it("anexa a foto já preparada em JPEG", async () => {
    fetchMock.mockResolvedValueOnce(json({ id_inspecao: "i-3", status_geral: "conforme" }, 201));
    render(<FormularioInspecao contexto={CONTEXTO} />);
    await userEvent.click(screen.getByRole("button", { name: "Marcar restantes como conforme" }));

    await userEvent.upload(screen.getByLabelText("Tirar ou escolher foto"), new File(["x"], "foto.png", { type: "image/png" }));
    expect(await screen.findByAltText("Prévia da foto anexada")).toBeInTheDocument();
    await registrar();

    const { corpo } = await dadosEnviados();
    const foto = corpo.get("foto") as File;
    expect(foto.name).toBe("foto.jpg");
    expect(foto.type).toBe("image/jpeg");
  });

  it.each([
    [erroApi(404, "EXTINTOR_NAO_ENCONTRADO", "Extintor não encontrado."), "Extintor não encontrado ou desativado."],
    [erroApi(422, "FOTO_INVALIDA", "A foto passa de 1 MB. Tire outra foto ou reduza a imagem."), "A foto passa de 1 MB"],
    [erroApi(422, "CHECKLIST_INCOMPLETO", "Responda todos os itens."), "O checklist mudou"],
  ])("mostra o erro da API (%#)", async (resposta, mensagem) => {
    fetchMock.mockResolvedValueOnce(resposta);
    render(<FormularioInspecao contexto={CONTEXTO} />);
    await userEvent.click(screen.getByRole("button", { name: "Marcar restantes como conforme" }));

    await registrar();

    await waitFor(() => expect(screen.getByRole("alert")).toHaveTextContent(mensagem));
    expect(screen.getByRole("button", { name: "Registrar inspeção" })).toBeEnabled();
  });

  it("se a internet cair no envio, oferece salvar no aparelho", async () => {
    fetchMock.mockRejectedValueOnce(new TypeError("Failed to fetch"));
    const salvar = vi.spyOn(await import("@/lib/offline/pendentes"), "salvarPendente").mockResolvedValue(
      {} as Awaited<ReturnType<typeof import("@/lib/offline/pendentes").salvarPendente>>,
    );
    render(<FormularioInspecao contexto={CONTEXTO} />);
    await userEvent.click(screen.getByRole("button", { name: "Marcar restantes como conforme" }));
    await registrar();

    await waitFor(() => expect(screen.getByRole("alert")).toHaveTextContent("Sem internet no momento"));
    await userEvent.click(screen.getByRole("button", { name: "Salvar no aparelho e enviar depois" }));

    expect(salvar).toHaveBeenCalledWith(
      expect.objectContaining({ identificador_extintor: CONTEXTO.id_extintor, origem_identificador: "qr_id" }),
    );
    expect(await screen.findByRole("status")).toHaveTextContent("salva neste aparelho");
  });

  it("sem itens ativos explica que não dá para registrar", () => {
    render(<FormularioInspecao contexto={{ ...CONTEXTO, checklist: [] }} />);

    expect(screen.getByRole("alert")).toHaveTextContent("não tem itens ativos");
    expect(screen.queryByRole("button", { name: "Registrar inspeção" })).not.toBeInTheDocument();
  });
});

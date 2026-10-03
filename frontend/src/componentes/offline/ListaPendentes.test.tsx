import "fake-indexeddb/auto";

import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";

import { fecharBanco, NOME_BANCO } from "@/lib/offline/banco";
import { salvarPendente, type NovaPendente } from "@/lib/offline/pendentes";
import { dispensarResumo } from "@/lib/offline/sincronizacao";

import { erroApi, json } from "../../../testes/respostas";

import { ListaPendentes } from "./ListaPendentes";

afterEach(async () => {
  dispensarResumo();
  await fecharBanco();
  await new Promise((r) => {
    const pedido = indexedDB.deleteDatabase(NOME_BANCO);
    pedido.onsuccess = pedido.onerror = r;
  });
});

const nova = (identificador: string, hora: string): NovaPendente => ({
  identificador_extintor: identificador,
  origem_identificador: "cod_manual",
  data_inspecao: `2026-10-03T${hora}:00-03:00`,
  respostas: [{ item_checklist_id: "a", status: "conforme", observacao: null }],
  observacao_geral: null,
  foto_anexo: null,
  recarga_realizada_em: null,
  teste_hidrostatico_realizado_em: null,
});

describe("ListaPendentes", () => {
  it("lista com prazo e sincroniza pelo botão, mostrando o resumo", async () => {
    await salvarPendente(nova("EXT-1", "08:00"));
    await salvarPendente(nova("EXT-404", "09:00"));
    await salvarPendente(nova("EXT-ERR", "10:00"));
    vi.stubGlobal(
      "fetch",
      vi.fn()
        .mockResolvedValueOnce(json({ resultado: "registrada", id_inspecao: "i" }, 201))
        .mockResolvedValueOnce(json({ resultado: "nao_registrada", motivo: "inexistente" }))
        .mockResolvedValueOnce(erroApi(422, "ITEM_DESCONHECIDO", "A inspeção tem respostas para itens que não existem.")),
    );
    render(<ListaPendentes />);

    expect(await screen.findAllByText(/Prazo para enviar: 2[34] h/)).toHaveLength(3);
    await userEvent.click(screen.getByRole("button", { name: "Sincronizar agora" }));

    const resumo = await screen.findByText("1 sincronizada · 1 não registrada · 1 com erro");
    expect(resumo.parentElement).toHaveTextContent(
      "EXT-404: Extintor não encontrado ou desativado; o Gestor foi avisado por e-mail.",
    );
    const lista = await screen.findByRole("list");
    expect(await within(lista).findByText("Erro no envio")).toBeInTheDocument();
    expect(within(lista).getByText("A inspeção tem respostas para itens que não existem.")).toBeInTheDocument();
    expect(within(lista).getAllByRole("listitem")).toHaveLength(1);
  });

  it("sem internet desabilita o envio manual e explica", async () => {
    vi.spyOn(navigator, "onLine", "get").mockReturnValue(false);
    await salvarPendente(nova("EXT-1", "08:00"));

    render(<ListaPendentes />);

    expect(await screen.findByRole("button", { name: "Sincronizar agora" })).toBeDisabled();
    expect(screen.getByText(/o envio acontece sozinho quando a conexão voltar/)).toBeInTheDocument();
  });
});

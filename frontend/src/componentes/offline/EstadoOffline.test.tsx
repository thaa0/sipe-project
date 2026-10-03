import "fake-indexeddb/auto";

import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { fecharBanco, NOME_BANCO } from "@/lib/offline/banco";
import { listarPendentes, salvarPendente, type NovaPendente } from "@/lib/offline/pendentes";

import { EstadoOffline } from "./EstadoOffline";

const nova: NovaPendente = {
  identificador_extintor: "EXT-1",
  origem_identificador: "cod_manual",
  data_inspecao: "2026-10-03T10:00:00-03:00",
  respostas: [{ item_checklist_id: "a", status: "conforme", observacao: null }],
  observacao_geral: null,
  foto_anexo: null,
  recarga_realizada_em: null,
  teste_hidrostatico_realizado_em: null,
};

beforeEach(() => localStorage.clear());

afterEach(async () => {
  await fecharBanco();
  await new Promise((r) => {
    const pedido = indexedDB.deleteDatabase(NOME_BANCO);
    pedido.onsuccess = pedido.onerror = r;
  });
});

describe("EstadoOffline", () => {
  it("online e sem pendências não mostra nada", async () => {
    const { container } = render(<EstadoOffline />);
    await new Promise((r) => setTimeout(r, 50));

    expect(container).toBeEmptyDOMElement();
  });

  it("sem internet e com pendências mostra o estado e leva à lista", async () => {
    vi.spyOn(navigator, "onLine", "get").mockReturnValue(false);
    await salvarPendente(nova);
    await salvarPendente(nova);

    render(<EstadoOffline />);

    expect(await screen.findByText("Sem internet")).toBeInTheDocument();
    expect(await screen.findByRole("link", { name: "2 inspeções aguardando envio" })).toHaveAttribute(
      "href",
      "/inspecoes/pendentes",
    );
  });

  it("ao abrir, apaga as pendências com mais de 24 h e avisa até o Inspetor dispensar", async () => {
    await salvarPendente(nova, new Date(Date.now() - 25 * 3_600_000));
    await salvarPendente(nova, new Date());

    render(<EstadoOffline />);

    expect(await screen.findByRole("alert")).toHaveTextContent(
      "1 inspeção pendente foi apagada porque passou de 24 horas sem sincronizar",
    );
    expect(await listarPendentes()).toHaveLength(1);
    await userEvent.click(screen.getByRole("button", { name: "Entendi" }));
    expect(screen.queryByRole("alert")).not.toBeInTheDocument();
    expect(localStorage.getItem("sipe-pendentes-expiradas")).toBeNull();
  });
});

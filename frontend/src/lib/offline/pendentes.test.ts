import "fake-indexeddb/auto";

import { afterEach, describe, expect, it } from "vitest";

import { fecharBanco, NOME_BANCO } from "./banco";
import { guardarChecklist, lerChecklist } from "./checklist";
import {
  atualizarPendente,
  formatarTempoRestante,
  listarPendentes,
  removerExpiradas,
  salvarPendente,
  tempoRestanteMs,
  type NovaPendente,
} from "./pendentes";

afterEach(async () => {
  await fecharBanco();
  await new Promise((r) => {
    const pedido = indexedDB.deleteDatabase(NOME_BANCO);
    pedido.onsuccess = pedido.onerror = r;
  });
});

const nova = (parcial: Partial<NovaPendente> = {}): NovaPendente => ({
  identificador_extintor: "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b",
  origem_identificador: "qr_id",
  data_inspecao: "2026-10-03T10:00:00-03:00",
  respostas: [{ item_checklist_id: "a", status: "conforme", observacao: null }],
  observacao_geral: null,
  foto_anexo: null,
  recarga_realizada_em: null,
  teste_hidrostatico_realizado_em: null,
  ...parcial,
});

describe("fila Inspecao_Pendente", () => {
  it("grava com sync_status pendente e criado_em, e lista em ordem de data da inspeção", async () => {
    const agora = new Date("2026-10-03T14:00:00Z");
    await salvarPendente(nova({ identificador_extintor: "EXT-2", origem_identificador: "cod_manual", data_inspecao: "2026-10-03T11:00:00-03:00" }), agora);
    const primeira = await salvarPendente(nova(), agora);

    const lista = await listarPendentes();

    expect(primeira.id_local).toBeTypeOf("number");
    expect(lista.map((p) => p.identificador_extintor)).toEqual(["3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b", "EXT-2"]);
    expect(lista[1]).toMatchObject({ origem_identificador: "cod_manual", sync_status: "pendente", erro_msg: null, criado_em: agora.toISOString() });
  });

  it("atualiza o status de uma pendência", async () => {
    const salva = await salvarPendente(nova());

    await atualizarPendente(salva.id_local!, { sync_status: "erro", erro_msg: "Dados inválidos" });

    expect((await listarPendentes())[0]).toMatchObject({ sync_status: "erro", erro_msg: "Dados inválidos" });
  });

  it("apaga só as que passaram de 24 h", async () => {
    const agora = new Date("2026-10-04T12:00:00Z");
    await salvarPendente(nova({ identificador_extintor: "velha" }), new Date("2026-10-03T11:59:00Z"));
    await salvarPendente(nova({ identificador_extintor: "no-limite" }), new Date("2026-10-03T12:00:00Z"));
    await salvarPendente(nova({ identificador_extintor: "nova" }), new Date("2026-10-04T08:00:00Z"));

    expect(await removerExpiradas(agora)).toBe(1);
    expect((await listarPendentes()).map((p) => p.identificador_extintor).sort()).toEqual(["no-limite", "nova"]);
  });
});

describe("tempo restante", () => {
  it("calcula e formata o que falta para as 24 h", async () => {
    const salva = await salvarPendente(nova(), new Date("2026-10-03T12:00:00Z"));

    expect(formatarTempoRestante(tempoRestanteMs(salva, new Date("2026-10-03T12:50:00Z")))).toBe("23 h 10 min");
    expect(formatarTempoRestante(tempoRestanteMs(salva, new Date("2026-10-04T11:15:00Z")))).toBe("45 min");
    expect(formatarTempoRestante(tempoRestanteMs(salva, new Date("2026-10-05T00:00:00Z")))).toBe("menos de 1 min");
    expect(formatarTempoRestante(2 * 3_600_000)).toBe("2 h");
  });
});

describe("checklist em cache", () => {
  it("guarda em ordem e devolve null antes do primeiro acesso online", async () => {
    expect(await lerChecklist()).toBeNull();

    await guardarChecklist(
      [
        { id_item_checklist: "b", descricao: "Manômetro", ordem: 2 },
        { id_item_checklist: "a", descricao: "Lacre", ordem: 1 },
      ],
      new Date("2026-10-03T12:00:00Z"),
    );

    expect(await lerChecklist()).toEqual({
      itens: [
        { id_item_checklist: "a", descricao: "Lacre", ordem: 1 },
        { id_item_checklist: "b", descricao: "Manômetro", ordem: 2 },
      ],
      atualizado_em: "2026-10-03T12:00:00.000Z",
    });
  });
});

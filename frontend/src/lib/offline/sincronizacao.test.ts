import "fake-indexeddb/auto";

import { afterEach, describe, expect, it, vi } from "vitest";

import { erroApi, json } from "../../../testes/respostas";

import { fecharBanco, NOME_BANCO } from "./banco";
import { listarPendentes, salvarPendente, type InspecaoPendente, type NovaPendente } from "./pendentes";
import { enviarPendente, proximoStatus, sincronizarPendentes, type ResultadoEnvio } from "./sincronizacao";

afterEach(async () => {
  await fecharBanco();
  await new Promise((r) => {
    const pedido = indexedDB.deleteDatabase(NOME_BANCO);
    pedido.onsuccess = pedido.onerror = r;
  });
});

const nova = (identificador: string, data: string, parcial: Partial<NovaPendente> = {}): NovaPendente => ({
  identificador_extintor: identificador,
  origem_identificador: "cod_manual",
  data_inspecao: data,
  respostas: [{ item_checklist_id: "a", status: "conforme", observacao: null }],
  observacao_geral: null,
  foto_anexo: null,
  recarga_realizada_em: null,
  teste_hidrostatico_realizado_em: null,
  ...parcial,
});

/** Envio falso que responde por identificador e registra a ordem e a simultaneidade. */
function envioFalso(respostas: Record<string, ResultadoEnvio>) {
  const ordem: string[] = [];
  let simultaneos = 0;
  let maximo = 0;
  const enviar = async (p: InspecaoPendente): Promise<ResultadoEnvio> => {
    simultaneos++;
    maximo = Math.max(maximo, simultaneos);
    ordem.push(p.identificador_extintor);
    await new Promise((r) => setTimeout(r, 5));
    simultaneos--;
    return respostas[p.identificador_extintor] ?? { tipo: "registrada" };
  };
  return { enviar, ordem, maximoSimultaneos: () => maximo };
}

describe("máquina de estados do sync_status", () => {
  it.each<[ResultadoEnvio, string]>([
    [{ tipo: "registrada" }, "sincronizado"],
    [{ tipo: "nao_registrada", motivo: "inexistente" }, "sincronizado"],
    [{ tipo: "invalida", mensagem: "x" }, "erro"],
    [{ tipo: "indisponivel" }, "pendente"],
    [{ tipo: "sem_rede" }, "pendente"],
    [{ tipo: "sem_sessao" }, "pendente"],
  ])("%j → %s", (resultado, status) => expect(proximoStatus(resultado)).toBe(status));
});

describe("sincronizarPendentes", () => {
  it("envia uma a uma em ordem de data_inspecao e encerra as sincronizadas e as não registradas", async () => {
    await salvarPendente(nova("C", "2026-10-03T12:00:00-03:00"));
    await salvarPendente(nova("A", "2026-10-03T08:00:00-03:00"));
    await salvarPendente(nova("B", "2026-10-03T10:00:00-03:00"));
    const envio = envioFalso({ B: { tipo: "nao_registrada", motivo: "inexistente" } });

    const resumo = await sincronizarPendentes(envio.enviar);

    expect(envio.ordem).toEqual(["A", "B", "C"]);
    expect(envio.maximoSimultaneos()).toBe(1);
    expect(resumo).toEqual({ sincronizadas: 2, naoRegistradas: ["B"], comErro: 0, interrompida: null });
    expect(await listarPendentes()).toEqual([]);
  });

  it("422 marca erro com a mensagem e não reenvia na próxima vez", async () => {
    await salvarPendente(nova("X", "2026-10-03T08:00:00-03:00"));
    const envio = envioFalso({ X: { tipo: "invalida", mensagem: "Item inexistente." } });

    expect((await sincronizarPendentes(envio.enviar)).comErro).toBe(1);
    expect((await listarPendentes())[0]).toMatchObject({ sync_status: "erro", erro_msg: "Item inexistente." });
    await sincronizarPendentes(envio.enviar);
    expect(envio.ordem).toEqual(["X"]);
  });

  it("sem rede volta a pendente e para; servidor indisponível volta a pendente e segue", async () => {
    await salvarPendente(nova("A", "2026-10-03T08:00:00-03:00"));
    await salvarPendente(nova("B", "2026-10-03T09:00:00-03:00"));
    await salvarPendente(nova("C", "2026-10-03T10:00:00-03:00"));
    const envio = envioFalso({ A: { tipo: "indisponivel" }, B: { tipo: "sem_rede" } });

    const resumo = await sincronizarPendentes(envio.enviar);

    expect(envio.ordem).toEqual(["A", "B"]);
    expect(resumo.interrompida).toBe("sem_rede");
    expect((await listarPendentes()).map((p) => p.sync_status)).toEqual(["pendente", "pendente", "pendente"]);
  });

  it("chamadas simultâneas compartilham a mesma execução", async () => {
    await salvarPendente(nova("A", "2026-10-03T08:00:00-03:00"));
    const envio = envioFalso({});

    await Promise.all([sincronizarPendentes(envio.enviar), sincronizarPendentes(envio.enviar)]);

    expect(envio.ordem).toEqual(["A"]);
  });

  it("não envia pendência que já passou de 24 h", async () => {
    await salvarPendente(nova("VELHA", "2026-10-01T08:00:00-03:00"), new Date(Date.now() - 25 * 3_600_000));
    const envio = envioFalso({});

    await sincronizarPendentes(envio.enviar);

    expect(envio.ordem).toEqual([]);
  });
});

describe("enviarPendente", () => {
  const pendente = { ...nova("EXT-1", "2026-10-03T08:00:00-03:00"), id_local: 1 } as InspecaoPendente;

  it.each<[Response | Error, ResultadoEnvio]>([
    [json({ resultado: "registrada", id_inspecao: "i" }, 201), { tipo: "registrada" }],
    [json({ resultado: "nao_registrada", motivo: "desativado" }), { tipo: "nao_registrada", motivo: "desativado" }],
    [erroApi(422, "ITEM_DESCONHECIDO", "Item inexistente."), { tipo: "invalida", mensagem: "Item inexistente." }],
    [erroApi(503, "ENVIO_EMAIL_FALHOU", "x"), { tipo: "indisponivel" }],
    [erroApi(401, "NAO_AUTENTICADO", "x"), { tipo: "sem_sessao" }],
    [new TypeError("Failed to fetch"), { tipo: "sem_rede" }],
  ])("resposta %# → %j", async (resposta, esperado) => {
    vi.stubGlobal("fetch", vi.fn(async () => (resposta instanceof Error ? Promise.reject(resposta) : resposta)));

    expect(await enviarPendente(pendente)).toEqual(esperado);
  });

  it("monta o multipart com os campos da pendência e a foto", async () => {
    const fetchMock = vi.fn(async () => json({ resultado: "registrada" }, 201));
    vi.stubGlobal("fetch", fetchMock);
    const foto = new Blob([new Uint8Array([0xff, 0xd8, 0xff])], { type: "image/jpeg" });

    await enviarPendente({ ...pendente, foto_anexo: foto, recarga_realizada_em: "2026-10-01" });

    const [url, init] = fetchMock.mock.calls[0] as unknown as [string, RequestInit];
    expect(url).toBe("/api/inspecoes/sincronizacao");
    const corpo = init.body as FormData;
    expect(JSON.parse(await (corpo.get("dados") as Blob).text())).toEqual({
      identificador_extintor: "EXT-1",
      origem_identificador: "cod_manual",
      data_inspecao: "2026-10-03T08:00:00-03:00",
      observacao_geral: null,
      recarga_realizada_em: "2026-10-01",
      teste_hidrostatico_realizado_em: null,
      respostas: [{ item_checklist_id: "a", status: "conforme", observacao: null }],
    });
    expect((corpo.get("foto") as File).name).toBe("foto.jpg");
  });
});

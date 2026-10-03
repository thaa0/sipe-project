import "fake-indexeddb/auto";

import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { fecharBanco, NOME_BANCO } from "@/lib/offline/banco";
import { guardarChecklist } from "@/lib/offline/checklist";
import { listarPendentes } from "@/lib/offline/pendentes";

import { InspecaoOffline } from "./InspecaoOffline";

const UUID = "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b";
let parametros = new URLSearchParams();
let lerQr: (texto: string) => void = () => {};

vi.mock("next/navigation", () => ({ useRouter: () => ({ push: vi.fn() }), useSearchParams: () => parametros }));
vi.mock("@/componentes/inspecoes/camera", () => ({
  cameraDisponivel: () => true,
  motivoSemCamera: () => "",
  iniciarCameraZxing: async (_video: HTMLVideoElement, aoLer: (texto: string) => void) => {
    lerQr = aoLer;
    return { parar: () => undefined };
  },
}));

beforeEach(() => {
  parametros = new URLSearchParams();
  vi.spyOn(navigator, "onLine", "get").mockReturnValue(false);
});

afterEach(async () => {
  await fecharBanco();
  await new Promise((r) => {
    const pedido = indexedDB.deleteDatabase(NOME_BANCO);
    pedido.onsuccess = pedido.onerror = r;
  });
});

const CHECKLIST = [
  { id_item_checklist: "item-lacre", descricao: "Lacre intacto", ordem: 1 },
  { id_item_checklist: "item-manometro", descricao: "Manômetro na faixa verde", ordem: 2 },
];

async function preencherESalvar() {
  await userEvent.click(await screen.findByRole("button", { name: "Marcar restantes como conforme" }));
  await userEvent.click(screen.getByRole("button", { name: "Salvar inspeção no aparelho" }));
  return screen.findByRole("status", {}, { timeout: 3000 });
}

describe("InspecaoOffline", () => {
  it("sem checklist em cache explica que é preciso abrir o app online uma vez", async () => {
    render(<InspecaoOffline />);

    expect(await screen.findByRole("alert")).toHaveTextContent("Abra o app com internet pelo menos uma vez");
  });

  it("por código digitado salva na fila com origem cod_manual e avisa do prazo de 24 h", async () => {
    await guardarChecklist(CHECKLIST);
    render(<InspecaoOffline />);

    await userEvent.type(await screen.findByLabelText("Sem QR? Digite o código do extintor"), " EXT-077 ");
    await userEvent.click(screen.getByRole("button", { name: "Abrir inspeção" }));
    const status = await preencherESalvar();

    expect(status).toHaveTextContent("Inspeção do extintor EXT-077 salva neste aparelho.");
    expect(screen.getByText(/Fique online em até 24 horas/)).toBeInTheDocument();
    const [pendente] = await listarPendentes();
    expect(pendente).toMatchObject({
      identificador_extintor: "EXT-077",
      origem_identificador: "cod_manual",
      sync_status: "pendente",
      foto_anexo: null,
      respostas: [
        { item_checklist_id: "item-lacre", status: "conforme", observacao: null },
        { item_checklist_id: "item-manometro", status: "conforme", observacao: null },
      ],
    });
    expect(pendente.data_inspecao).toMatch(/[+-]\d{2}:\d{2}$/);
  });

  it("por QR salva o UUID com origem qr_id, sem consultar a API", async () => {
    const fetchMock = vi.fn();
    vi.stubGlobal("fetch", fetchMock);
    await guardarChecklist(CHECKLIST);
    render(<InspecaoOffline />);
    await screen.findByLabelText("Imagem da câmera");
    await waitFor(() => expect(screen.getByText(/Aponte para o QR/)).toBeInTheDocument());

    lerQr(UUID.toUpperCase());
    await preencherESalvar();

    expect((await listarPendentes())[0]).toMatchObject({ identificador_extintor: UUID, origem_identificador: "qr_id" });
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("vindo do redirecionamento do service worker já abre o formulário do QR lido", async () => {
    parametros = new URLSearchParams({ extintor: UUID });
    await guardarChecklist(CHECKLIST);
    render(<InspecaoOffline />);

    expect(await screen.findByText(UUID)).toBeInTheDocument();
    const grupos = await screen.findAllByRole("group");
    expect(grupos.map((g) => within(g).getByText(/Lacre|Manômetro/).textContent)).toHaveLength(2);
  });

  it("depois de salvar, volta à leitura para o próximo extintor", async () => {
    await guardarChecklist(CHECKLIST);
    render(<InspecaoOffline />);
    await userEvent.type(await screen.findByLabelText("Sem QR? Digite o código do extintor"), "EXT-1");
    await userEvent.click(screen.getByRole("button", { name: "Abrir inspeção" }));
    await preencherESalvar();

    await userEvent.click(screen.getByRole("button", { name: "Inspecionar próximo extintor" }));

    expect(await screen.findByLabelText("Sem QR? Digite o código do extintor")).toHaveValue("");
  });
});

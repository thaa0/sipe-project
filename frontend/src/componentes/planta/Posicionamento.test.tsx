import { fireEvent, render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import type { Extintor } from "@/lib/cliente/modelos";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { Posicionamento } from "./Posicionamento";

const extintor = (cod: string, x: number | null = null): Extintor => ({
  id_extintor: `id-${cod}`,
  cod_extintor: cod,
  tipo_agente: "agua",
  capacidade: "10 L",
  data_fabricacao: "2024-01-15",
  data_ultima_recarga: null,
  data_ultimo_teste_hidrostatico: null,
  data_ultima_inspecao: "2026-09-10",
  localizacao: "Bloco A",
  posicao_x: x,
  posicao_y: x,
  situacao: "em_dia",
  ativo: true,
  criado_em: "2026-10-03T10:00:00-03:00",
  vencimentos: { recarga: "2027-01-15", teste_hidrostatico: "2029-01-15", inspecao: "2026-10-10" },
});

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

/** Lista de extintores para qualquer busca; o resto (PUT) fica a cargo de cada teste. */
let respostaPosicao: () => Response;
beforeEach(() => {
  fetchMock.mockImplementation(async (url: string) =>
    url.startsWith("/api/extintores?")
      ? json({ itens: [extintor("EXT-1"), extintor("EXT-2", 0.3)], pagina: 1, tamanho: 20, total: 2, total_paginas: 1 })
      : respostaPosicao(),
  );
});

const chamadasPosicao = () => fetchMock.mock.calls.filter(([url]) => String(url).endsWith("/posicao"));

async function escolherExt1() {
  await userEvent.type(screen.getByLabelText("Buscar extintor"), "E");
  const lista = await screen.findByRole("list", { name: "Extintores encontrados" });
  expect(within(lista).getAllByRole("button")[0]).toHaveTextContent("Sem posição");
  expect(within(lista).getAllByRole("button")[1]).toHaveTextContent("Já posicionado");
  await userEvent.click(within(lista).getByRole("button", { name: /EXT-1/ }));
}

function tocarNaPlanta(clientX: number, clientY: number) {
  const imagem = screen.getByRole("img", { name: "Planta baixa do campus" });
  imagem.getBoundingClientRect = () => ({ left: 0, top: 0, width: 400, height: 200 }) as DOMRect;
  const area = screen.getByTestId("area-planta");
  fireEvent.pointerDown(area, { clientX, clientY, pointerId: 1 });
  fireEvent.pointerUp(area, { pointerId: 1 });
}

describe("Posicionamento", () => {
  it("busca com espera e só aplica a resposta mais recente", async () => {
    render(<Posicionamento urlImagem="/api/planta-baixa" />);

    await userEvent.type(screen.getByLabelText("Buscar extintor"), "EXT");
    await screen.findByRole("list", { name: "Extintores encontrados" });
    await new Promise((r) => setTimeout(r, 300));

    const buscas = fetchMock.mock.calls.map(([url]) => String(url)).filter((url) => url.startsWith("/api/extintores?"));
    expect(buscas.at(-1)).toBe("/api/extintores?size=20&q=EXT");
    expect(buscas.length).toBeLessThanOrEqual(2);
  });

  it("sem extintor escolhido, tocar na planta não marca nada", () => {
    render(<Posicionamento urlImagem="/api/planta-baixa" />);

    tocarNaPlanta(100, 50);

    expect(screen.queryByRole("button", { name: /Nova posição/ })).not.toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Confirmar posição" })).toBeDisabled();
  });

  it("marca, ajusta pelo teclado e confirma enviando as coordenadas relativas", async () => {
    render(<Posicionamento urlImagem="/api/planta-baixa" />);
    await escolherExt1();

    tocarNaPlanta(100, 50);
    const marcador = screen.getByRole("button", { name: /Nova posição de EXT-1/ });
    expect(marcador).toHaveStyle({ left: "25%", top: "25%" });
    marcador.focus();
    await userEvent.keyboard("{ArrowRight}{ArrowDown}");

    respostaPosicao = () => json({ ...extintor("EXT-1"), posicao_x: 0.26, posicao_y: 0.26 });
    await userEvent.click(screen.getByRole("button", { name: "Confirmar posição" }));

    expect(await screen.findByRole("status")).toHaveTextContent("Posição de EXT-1 salva.");
    const [url, init] = chamadasPosicao()[0];
    expect(url).toBe("/api/extintores/id-EXT-1/posicao");
    expect(init.method).toBe("PUT");
    expect(JSON.parse(init.body)).toEqual({ posicao_x: 0.26, posicao_y: 0.26 });
  });

  it("arrastar a partir do próprio marcador move o ponto", async () => {
    render(<Posicionamento urlImagem="/api/planta-baixa" />);
    await escolherExt1();
    tocarNaPlanta(100, 50);

    const marcador = screen.getByRole("button", { name: /Nova posição/ });
    const area = screen.getByTestId("area-planta");
    fireEvent.pointerDown(marcador, { clientX: 100, clientY: 50, pointerId: 2 });
    fireEvent.pointerMove(area, { clientX: 200, clientY: 100, pointerId: 2 });
    fireEvent.pointerUp(area, { pointerId: 2 });

    expect(screen.getByRole("button", { name: /Nova posição/ })).toHaveStyle({ left: "50%", top: "50%" });
  });

  it("tocar de novo substitui o ponto antes de confirmar; erro da API aparece", async () => {
    render(<Posicionamento urlImagem="/api/planta-baixa" />);
    await escolherExt1();

    tocarNaPlanta(100, 50);
    tocarNaPlanta(400, 200);
    expect(screen.getByRole("button", { name: /Nova posição/ })).toHaveStyle({ left: "100%", top: "100%" });

    respostaPosicao = () => erroApi(422, "PLANTA_INEXISTENTE", "Não há planta baixa enviada.");
    await userEvent.click(screen.getByRole("button", { name: "Confirmar posição" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Não há planta baixa enviada.");
  });
});

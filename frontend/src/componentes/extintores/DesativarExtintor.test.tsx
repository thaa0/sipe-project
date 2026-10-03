import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { erroApi, json, mockFetch } from "../../../testes/respostas";

import { DesativarExtintor } from "./DesativarExtintor";

const EXTINTOR = { id_extintor: "abc-123", cod_extintor: "EXT-007" };

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

describe("DesativarExtintor", () => {
  it("pede confirmação; cancelar não chama a API", async () => {
    render(<DesativarExtintor extintor={EXTINTOR} aoDesativar={vi.fn()} />);

    await userEvent.click(screen.getByRole("button", { name: "Desativar EXT-007" }));
    expect(screen.getByRole("heading", { name: "Desativar EXT-007?" })).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "Cancelar" }));

    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("confirmado, chama o endpoint e avisa quem usa o componente", async () => {
    const aoDesativar = vi.fn();
    fetchMock.mockResolvedValueOnce(json({ ...EXTINTOR, ativo: false }));
    render(<DesativarExtintor extintor={EXTINTOR} aoDesativar={aoDesativar} />);

    await userEvent.click(screen.getByRole("button", { name: "Desativar EXT-007" }));
    await userEvent.click(screen.getByRole("button", { name: "Desativar" }));

    await vi.waitFor(() => expect(aoDesativar).toHaveBeenCalledWith(expect.objectContaining({ ativo: false })));
    expect(fetchMock).toHaveBeenCalledWith("/api/extintores/abc-123/desativar", expect.objectContaining({ method: "POST" }));
  });

  it("mostra o erro da API", async () => {
    fetchMock.mockResolvedValueOnce(erroApi(404, "EXTINTOR_NAO_ENCONTRADO", "Extintor não encontrado."));
    render(<DesativarExtintor extintor={EXTINTOR} aoDesativar={vi.fn()} />);

    await userEvent.click(screen.getByRole("button", { name: "Desativar EXT-007" }));
    await userEvent.click(screen.getByRole("button", { name: "Desativar" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Extintor não encontrado.");
  });
});

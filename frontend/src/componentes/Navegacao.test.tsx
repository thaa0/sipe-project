import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";

import { Navegacao } from "./Navegacao";

vi.mock("next/navigation", () => ({ usePathname: () => "/regras-vencimento" }));

const menu = () => screen.getByRole("navigation", { name: "Menu principal" });
const itens = () =>
  within(menu())
    .getAllByRole("link")
    .map((link) => link.textContent);

describe("Navegacao", () => {
  it("Admin vê só as rotas do perfil, na ordem", () => {
    render(<Navegacao perfil="admin" />);
    expect(itens()).toEqual(["Início", "Planta", "Gestores", "Checklist", "Ajustes", "Prazos"]);
  });

  it("Gestor vê só as rotas do perfil, na ordem", () => {
    render(<Navegacao perfil="gestor" />);
    expect(itens()).toEqual(["Início", "Extintores", "Planta", "Inspetores", "Checklist", "Prazos"]);
  });

  it("Inspetor vê Início, Escanear e Planta e não tem Mais", () => {
    render(<Navegacao perfil="inspetor" />);
    expect(itens()).toEqual(["Início", "Escanear", "Planta"]);
    expect(screen.queryByRole("button", { name: "Mais" })).not.toBeInTheDocument();
  });

  it("com mais de 5 itens, o botão Mais abre as rotas que não cabem na barra do celular", async () => {
    render(<Navegacao perfil="gestor" />);

    const mais = screen.getByRole("button", { name: "Mais" });
    expect(mais).toHaveAttribute("aria-expanded", "false");
    expect(mais).toHaveAttribute("aria-current", "page");
    await userEvent.click(mais);

    const lista = screen.getByRole("list", { name: "Mais opções" });
    expect(within(lista).getAllByRole("link").map((l) => l.textContent)).toEqual(["Checklist", "Prazos"]);
    expect(within(lista).getByRole("link", { name: "Prazos" })).toHaveAttribute("aria-current", "page");

    await userEvent.keyboard("{Escape}");
    expect(screen.queryByRole("list", { name: "Mais opções" })).not.toBeInTheDocument();
  });
});

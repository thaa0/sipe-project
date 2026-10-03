import { render, screen, within } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";

import { Navegacao } from "./Navegacao";

vi.mock("next/navigation", () => ({ usePathname: () => "/gestores" }));

const itens = () =>
  within(screen.getByRole("navigation", { name: "Menu principal" }))
    .getAllByRole("link")
    .map((link) => link.textContent);

describe("Navegacao", () => {
  it("Admin vê Início, Ajustes (configurações), Prazos, Gestores e Checklist", () => {
    render(<Navegacao perfil="admin" />);
    expect(itens()).toEqual(["Início", "Ajustes", "Prazos", "Gestores", "Checklist"]);
  });

  it("Gestor vê Início, Extintores, Prazos, Inspetores e Checklist", () => {
    render(<Navegacao perfil="gestor" />);
    expect(itens()).toEqual(["Início", "Extintores", "Prazos", "Inspetores", "Checklist"]);
  });

  it("Inspetor vê só Início", () => {
    render(<Navegacao perfil="inspetor" />);
    expect(itens()).toEqual(["Início"]);
  });

  it("marca a página atual", () => {
    render(<Navegacao perfil="admin" />);
    expect(screen.getByRole("link", { name: "Gestores" })).toHaveAttribute("aria-current", "page");
    expect(screen.getByRole("link", { name: "Início" })).not.toHaveAttribute("aria-current");
  });
});

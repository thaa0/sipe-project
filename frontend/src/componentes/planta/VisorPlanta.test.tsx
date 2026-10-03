import { fireEvent, render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";

import { VisorPlanta } from "./VisorPlanta";

function montar(aoTocar?: (c: { x: number; y: number }) => void, aoClicarMarcador = vi.fn()) {
  // jsdom não calcula layout: visor e imagem medem 400×200 (planta 16:9 cabe com folga).
  vi.spyOn(HTMLElement.prototype, "getBoundingClientRect").mockReturnValue({ left: 0, top: 0, width: 400, height: 200 } as DOMRect);
  render(
    <VisorPlanta urlImagem="/planta.png" alt="Planta" aoTocar={aoTocar}>
      <button type="button" style={{ left: "50%", top: "50%" }} onClick={aoClicarMarcador}>
        EXT-1
      </button>
    </VisorPlanta>,
  );
  return screen.getByTestId("area-planta");
}

const palco = () => screen.getByRole("img", { name: "Planta" }).parentElement!;

describe("VisorPlanta", () => {
  it("botões aproximam e afastam; Ver inteira volta a 100%", async () => {
    montar();

    expect(screen.getByRole("button", { name: "Afastar" })).toBeDisabled();
    await userEvent.click(screen.getByRole("button", { name: "Aproximar" }));
    expect(screen.getByText("150%")).toBeInTheDocument();
    expect(palco().style.width).toBe("150%");

    await userEvent.click(screen.getByRole("button", { name: "Ver a planta inteira" }));
    expect(screen.getByText("100%")).toBeInTheDocument();
    expect(palco().style.transform).toBe("translate(0px, 0px)");
  });

  it("teclado: + aproxima, setas movem, 0 volta", () => {
    const visor = montar();

    fireEvent.keyDown(visor, { key: "+" });
    fireEvent.keyDown(visor, { key: "ArrowRight" });
    expect(screen.getByText("150%")).toBeInTheDocument();
    expect(palco().style.transform).toMatch(/translate\(-\d+/);

    fireEvent.keyDown(visor, { key: "0" });
    expect(screen.getByText("100%")).toBeInTheDocument();
  });

  it("toque curto marca na coordenada relativa", () => {
    const aoTocar = vi.fn();
    const visor = montar(aoTocar);

    fireEvent.pointerDown(visor, { clientX: 100, clientY: 150, pointerId: 1 });
    fireEvent.pointerUp(visor, { clientX: 100, clientY: 150, pointerId: 1 });

    expect(aoTocar).toHaveBeenCalledWith({ x: 0.25, y: 0.75 });
  });

  it("arrastar move a planta (com zoom) e não marca", async () => {
    const aoTocar = vi.fn();
    const visor = montar(aoTocar);
    await userEvent.click(screen.getByRole("button", { name: "Aproximar" }));

    fireEvent.pointerDown(visor, { clientX: 200, clientY: 100, pointerId: 1 });
    fireEvent.pointerMove(visor, { clientX: 150, clientY: 80, pointerId: 1 });
    fireEvent.pointerUp(visor, { clientX: 150, clientY: 80, pointerId: 1 });

    expect(aoTocar).not.toHaveBeenCalled();
    // O botão aproxima a partir do centro; o arrasto soma -50 na horizontal.
    expect(palco().style.transform).toMatch(/^translate\(-150px, /);
  });

  it("toque num marcador chega como clique e não marca ponto", async () => {
    const aoTocar = vi.fn();
    const aoClicarMarcador = vi.fn();
    montar(aoTocar, aoClicarMarcador);

    await userEvent.click(screen.getByRole("button", { name: "EXT-1" }));

    expect(aoClicarMarcador).toHaveBeenCalled();
    expect(aoTocar).not.toHaveBeenCalled();
  });
});

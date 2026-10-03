import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import { erroApi, json, mockFetch } from "../../testes/respostas";

import { TesteEmail } from "./TesteEmail";

let fetchMock: ReturnType<typeof mockFetch>;
beforeEach(() => {
  fetchMock = mockFetch();
});

describe("TesteEmail", () => {
  it("envia e mostra para onde foi", async () => {
    fetchMock.mockResolvedValueOnce(json({ enviado_para: "admin@campus.ifba.edu.br" }));
    render(<TesteEmail />);

    await userEvent.click(screen.getByRole("button", { name: "Enviar e-mail de teste" }));

    expect(fetchMock).toHaveBeenCalledWith("/api/configuracao/email-teste", expect.objectContaining({ method: "POST" }));
    expect(await screen.findByRole("status")).toHaveTextContent("enviado para admin@campus.ifba.edu.br");
  });

  it("mostra o motivo quando o SMTP falha", async () => {
    fetchMock.mockResolvedValueOnce(
      erroApi(503, "ENVIO_EMAIL_FALHOU", "O servidor de e-mail recusou ou não respondeu. Confira as variáveis SMTP_*."),
    );
    render(<TesteEmail />);

    await userEvent.click(screen.getByRole("button", { name: "Enviar e-mail de teste" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Confira as variáveis SMTP_*");
  });
});

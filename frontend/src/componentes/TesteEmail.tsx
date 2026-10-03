"use client";

import { useState } from "react";

import { chamarApi, ErroApi } from "@/lib/cliente/api";

import estilos from "./TesteEmail.module.css";

type Resultado = { tipo: "sucesso"; texto: string } | { tipo: "erro"; texto: string };

/**
 * Confere o SMTP da instância (SIPE-29): manda um e-mail de teste para o próprio Admin.
 */
export function TesteEmail() {
  const [enviando, setEnviando] = useState(false);
  const [resultado, setResultado] = useState<Resultado | null>(null);

  async function enviar() {
    setEnviando(true);
    setResultado(null);
    try {
      const { enviado_para } = await chamarApi<{ enviado_para: string }>("configuracao/email-teste", { method: "POST" });
      setResultado({
        tipo: "sucesso",
        texto: `E-mail de teste enviado para ${enviado_para}. Confira a caixa de entrada (e o spam).`,
      });
    } catch (e) {
      setResultado({ tipo: "erro", texto: e instanceof ErroApi ? e.message : "Não foi possível enviar o e-mail." });
    } finally {
      setEnviando(false);
    }
  }

  return (
    <section className={`cartao ${estilos.cartao}`} aria-labelledby="titulo-email">
      <div>
        <h2 id="titulo-email" className={estilos.titulo}>
          E-mail da instância
        </h2>
        <p className="texto-auxiliar">
          Alertas de vencimento e avisos de ocorrência saem por este servidor de e-mail. Envie um teste para o seu
          e-mail para conferir.
        </p>
      </div>
      {resultado && (
        <p className={`aviso aviso-${resultado.tipo}`} role={resultado.tipo === "erro" ? "alert" : "status"}>
          {resultado.texto}
        </p>
      )}
      <button type="button" className="botao botao-secundario" disabled={enviando} onClick={() => void enviar()}>
        {enviando ? "Enviando…" : "Enviar e-mail de teste"}
      </button>
    </section>
  );
}

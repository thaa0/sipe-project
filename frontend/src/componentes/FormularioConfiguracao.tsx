"use client";

import { useState, type FormEvent } from "react";

import { enviarJson, ErroApi } from "@/lib/cliente/api";
import type { Configuracao } from "@/lib/cliente/modelos";
import { formatarDataHora } from "@/lib/formatacao";
import { validarIntervaloInspecao } from "@/lib/validacao";

/**
 * Intervalo de inspeção (SIPE-02). A antecedência do alerta é editada na SIPE-09.
 */
export function FormularioConfiguracao({ inicial }: { inicial: Configuracao }) {
  const [configuracao, setConfiguracao] = useState(inicial);
  const [valor, setValor] = useState(String(inicial.frequencia_inspecao_dias));
  const [erro, setErro] = useState<string | null>(null);
  const [sucesso, setSucesso] = useState(false);
  const [salvando, setSalvando] = useState(false);

  async function salvar(evento: FormEvent) {
    evento.preventDefault();
    setSucesso(false);
    const erroValidacao = validarIntervaloInspecao(valor);
    setErro(erroValidacao);
    if (erroValidacao) return;

    setSalvando(true);
    try {
      const atualizada = await enviarJson<Configuracao>("configuracao", "PATCH", {
        frequencia_inspecao_dias: Number(valor),
      });
      setConfiguracao(atualizada);
      setValor(String(atualizada.frequencia_inspecao_dias));
      setSucesso(true);
    } catch (e) {
      setErro(e instanceof ErroApi ? e.message : "Não foi possível salvar. Tente novamente.");
    } finally {
      setSalvando(false);
    }
  }

  return (
    <form onSubmit={salvar} noValidate className="cartao" style={{ display: "grid", gap: 16, maxWidth: 480 }}>
      <div className="campo">
        <label htmlFor="intervalo">Intervalo de inspeção (dias)</label>
        <input
          id="intervalo"
          type="number"
          inputMode="numeric"
          min={1}
          step={1}
          value={valor}
          onChange={(e) => {
            setValor(e.target.value);
            setSucesso(false);
          }}
          aria-invalid={Boolean(erro)}
          aria-describedby="intervalo-ajuda"
        />
        {erro ? (
          <span id="intervalo-ajuda" className="erro-campo">{erro}</span>
        ) : (
          <span id="intervalo-ajuda" className="dica">
            Dias entre uma inspeção e a próxima, contados da última inspeção.
          </span>
        )}
      </div>

      {sucesso && (
        <p role="status" className="aviso aviso-sucesso" style={{ margin: 0 }}>
          Configuração salva.
        </p>
      )}

      <button type="submit" className="botao botao-primario" disabled={salvando}>
        {salvando ? "Salvando…" : "Salvar"}
      </button>
      <p className="dica" style={{ margin: 0, color: "var(--texto-suave)", fontSize: "0.875rem" }}>
        Última atualização: <time dateTime={configuracao.atualizado_em}>{formatarDataHora(configuracao.atualizado_em)}</time>
      </p>
    </form>
  );
}

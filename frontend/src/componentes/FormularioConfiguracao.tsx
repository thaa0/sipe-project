"use client";

import { useState, type FormEvent } from "react";

import { enviarJson, ErroApi } from "@/lib/cliente/api";
import type { Configuracao } from "@/lib/cliente/modelos";
import { formatarDataHora } from "@/lib/formatacao";
import { DIAS, validarInteiroMinimo } from "@/lib/validacao";

type Campo = "frequencia_inspecao_dias" | "dias_antecedencia_alerta";

const CAMPOS: { nome: Campo; rotulo: string; dica: string }[] = [
  {
    nome: "frequencia_inspecao_dias",
    rotulo: "Intervalo de inspeção (dias)",
    dica: "Dias entre uma inspeção e a próxima, contados da última inspeção.",
  },
  {
    nome: "dias_antecedencia_alerta",
    rotulo: "Antecedência do alerta (dias)",
    dica: "Quantos dias antes de cada vencimento os Gestores recebem o aviso. Vale para recarga, teste hidrostático e inspeção.",
  },
];

function valoresDe(configuracao: Configuracao): Record<Campo, string> {
  return {
    frequencia_inspecao_dias: String(configuracao.frequencia_inspecao_dias),
    dias_antecedencia_alerta: String(configuracao.dias_antecedencia_alerta),
  };
}

/**
 * Configuração da instância (SIPE-02 e SIPE-09). Envia só os campos alterados.
 */
export function FormularioConfiguracao({ inicial }: { inicial: Configuracao }) {
  const [configuracao, setConfiguracao] = useState(inicial);
  const [valores, setValores] = useState(valoresDe(inicial));
  const [erros, setErros] = useState<Partial<Record<Campo, string>>>({});
  const [aviso, setAviso] = useState<{ tipo: "sucesso" | "erro" | "info"; texto: string } | null>(null);
  const [salvando, setSalvando] = useState(false);

  async function salvar(evento: FormEvent) {
    evento.preventDefault();
    setAviso(null);
    const errosValidacao: Partial<Record<Campo, string>> = {};
    for (const { nome } of CAMPOS) {
      const erro = validarInteiroMinimo(valores[nome], 1, DIAS);
      if (erro) errosValidacao[nome] = erro;
    }
    setErros(errosValidacao);
    if (Object.keys(errosValidacao).length > 0) return;

    const alterados = Object.fromEntries(
      CAMPOS.filter(({ nome }) => Number(valores[nome]) !== configuracao[nome]).map(({ nome }) => [
        nome,
        Number(valores[nome]),
      ]),
    );
    if (Object.keys(alterados).length === 0) {
      setAviso({ tipo: "info", texto: "Nenhuma alteração para salvar." });
      return;
    }

    setSalvando(true);
    try {
      const atualizada = await enviarJson<Configuracao>("configuracao", "PATCH", alterados);
      setConfiguracao(atualizada);
      setValores(valoresDe(atualizada));
      setAviso({ tipo: "sucesso", texto: "Configuração salva." });
    } catch (e) {
      if (e instanceof ErroApi && e.detalhes.length > 0) {
        setErros(Object.fromEntries(e.detalhes.map((d) => [d.campo, d.mensagem])));
      } else {
        setAviso({ tipo: "erro", texto: e instanceof ErroApi ? e.message : "Não foi possível salvar. Tente novamente." });
      }
    } finally {
      setSalvando(false);
    }
  }

  return (
    <form onSubmit={salvar} noValidate className="cartao" style={{ display: "grid", gap: 20, maxWidth: 520 }}>
      {CAMPOS.map(({ nome, rotulo, dica }) => (
        <div className="campo" key={nome}>
          <label htmlFor={nome}>{rotulo}</label>
          <input
            id={nome}
            type="number"
            inputMode="numeric"
            min={1}
            step={1}
            value={valores[nome]}
            onChange={(e) => {
              setValores({ ...valores, [nome]: e.target.value });
              setAviso(null);
            }}
            aria-invalid={Boolean(erros[nome])}
            aria-describedby={`${nome}-ajuda`}
          />
          {erros[nome] ? (
            <span id={`${nome}-ajuda`} className="erro-campo">{erros[nome]}</span>
          ) : (
            <span id={`${nome}-ajuda`} className="dica">{dica}</span>
          )}
        </div>
      ))}

      {aviso && (
        <p
          role={aviso.tipo === "erro" ? "alert" : "status"}
          className={`aviso ${aviso.tipo === "info" ? "" : `aviso-${aviso.tipo}`}`}
          style={{ margin: 0, background: aviso.tipo === "info" ? "var(--superficie-2)" : undefined }}
        >
          {aviso.texto}
        </p>
      )}

      <button type="submit" className="botao botao-primario" disabled={salvando}>
        {salvando ? "Salvando…" : "Salvar"}
      </button>
      <p style={{ margin: 0, color: "var(--texto-suave)", fontSize: "0.875rem" }}>
        Última atualização:{" "}
        <time dateTime={configuracao.atualizado_em}>{formatarDataHora(configuracao.atualizado_em)}</time>
      </p>
    </form>
  );
}

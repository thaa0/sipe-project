"use client";

import { useState, type FormEvent } from "react";

import { enviarJson, ErroApi } from "@/lib/cliente/api";
import { NOME_TIPO_AGENTE, type RegraVencimento } from "@/lib/cliente/modelos";
import { MESES, validarInteiroMinimo } from "@/lib/validacao";

import estilos from "./RegrasVencimento.module.css";

type Props = { iniciais: RegraVencimento[]; podeEditar: boolean };

/** Uma linha por tipo de agente: edição para o Admin, leitura para o Gestor (SIPE-08). */
export function RegrasVencimento({ iniciais, podeEditar }: Props) {
  return (
    <ul className={estilos.lista}>
      {iniciais.map((regra) => (
        <li key={regra.tipo_agente} className={`cartao ${estilos.regra}`}>
          <h2>{NOME_TIPO_AGENTE[regra.tipo_agente]}</h2>
          {podeEditar ? <FormularioRegra inicial={regra} /> : <LeituraRegra regra={regra} />}
        </li>
      ))}
    </ul>
  );
}

function LeituraRegra({ regra }: { regra: RegraVencimento }) {
  return (
    <dl className={estilos.leitura}>
      <div>
        <dt>Recarga</dt>
        <dd>{meses(regra.prazo_recarga_meses)}</dd>
      </div>
      <div>
        <dt>Teste hidrostático</dt>
        <dd>{meses(regra.prazo_teste_hidrostatico_meses)}</dd>
      </div>
    </dl>
  );
}

type Campo = "prazo_recarga_meses" | "prazo_teste_hidrostatico_meses";

function FormularioRegra({ inicial }: { inicial: RegraVencimento }) {
  const tipo = inicial.tipo_agente;
  const [valores, setValores] = useState<Record<Campo, string>>({
    prazo_recarga_meses: String(inicial.prazo_recarga_meses),
    prazo_teste_hidrostatico_meses: String(inicial.prazo_teste_hidrostatico_meses),
  });
  const [erros, setErros] = useState<Partial<Record<Campo, string>>>({});
  const [aviso, setAviso] = useState<{ tipo: "sucesso" | "erro"; texto: string } | null>(null);
  const [salvando, setSalvando] = useState(false);

  async function salvar(evento: FormEvent) {
    evento.preventDefault();
    setAviso(null);
    const errosValidacao: Partial<Record<Campo, string>> = {};
    for (const campo of Object.keys(valores) as Campo[]) {
      const erro = validarInteiroMinimo(valores[campo], 1, MESES);
      if (erro) errosValidacao[campo] = erro;
    }
    setErros(errosValidacao);
    if (Object.keys(errosValidacao).length > 0) return;

    setSalvando(true);
    try {
      const salva = await enviarJson<RegraVencimento>(`regras-vencimento/${tipo}`, "PUT", {
        prazo_recarga_meses: Number(valores.prazo_recarga_meses),
        prazo_teste_hidrostatico_meses: Number(valores.prazo_teste_hidrostatico_meses),
      });
      setValores({
        prazo_recarga_meses: String(salva.prazo_recarga_meses),
        prazo_teste_hidrostatico_meses: String(salva.prazo_teste_hidrostatico_meses),
      });
      setAviso({ tipo: "sucesso", texto: "Prazos salvos." });
    } catch (e) {
      if (e instanceof ErroApi && e.detalhes.length > 0) {
        setErros(Object.fromEntries(e.detalhes.map((d) => [d.campo, d.mensagem])));
      } else {
        setAviso({ tipo: "erro", texto: e instanceof ErroApi ? e.message : "Não foi possível salvar." });
      }
    } finally {
      setSalvando(false);
    }
  }

  function campo(nome: Campo, rotulo: string) {
    const id = `${tipo}-${nome}`;
    return (
      <div className="campo">
        <label htmlFor={id}>{rotulo}</label>
        <input
          id={id}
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
          aria-describedby={erros[nome] ? `${id}-erro` : undefined}
        />
        {erros[nome] && <span id={`${id}-erro`} className="erro-campo">{erros[nome]}</span>}
      </div>
    );
  }

  return (
    <form onSubmit={salvar} noValidate aria-label={`Prazos de ${NOME_TIPO_AGENTE[tipo]}`} className={estilos.formulario}>
      <div className={estilos.campos}>
        {campo("prazo_recarga_meses", "Recarga (meses)")}
        {campo("prazo_teste_hidrostatico_meses", "Teste hidrostático (meses)")}
      </div>
      {aviso && (
        <p role={aviso.tipo === "erro" ? "alert" : "status"} className={`aviso aviso-${aviso.tipo}`} style={{ margin: 0 }}>
          {aviso.texto}
        </p>
      )}
      <button type="submit" className="botao botao-primario" disabled={salvando}>
        {salvando ? "Salvando…" : "Salvar"}
      </button>
    </form>
  );
}

function meses(valor: number): string {
  return `${valor} ${valor === 1 ? "mês" : "meses"}`;
}

"use client";

import { useState, type FormEvent } from "react";

import { ErroApi } from "@/lib/cliente/api";
import { NOME_TIPO_AGENTE, type Extintor, type TipoAgente } from "@/lib/cliente/modelos";

import estilos from "./CadastroExtintor.module.css";

export type Campo =
  | "cod_extintor"
  | "tipo_agente"
  | "capacidade"
  | "data_fabricacao"
  | "data_ultima_recarga"
  | "data_ultimo_teste_hidrostatico"
  | "data_ultima_inspecao"
  | "localizacao";

export type DadosFormulario = Record<Campo, string>;

export const FORMULARIO_VAZIO: DadosFormulario = {
  cod_extintor: "",
  tipo_agente: "",
  capacidade: "",
  data_fabricacao: "",
  data_ultima_recarga: "",
  data_ultimo_teste_hidrostatico: "",
  data_ultima_inspecao: "",
  localizacao: "",
};

const OBRIGATORIOS: Campo[] = [
  "cod_extintor",
  "tipo_agente",
  "capacidade",
  "data_fabricacao",
  "data_ultima_inspecao",
  "localizacao",
];

const TIPOS: TipoAgente[] = ["po_quimico", "agua", "co2"];

export function dadosDe(extintor: Extintor): DadosFormulario {
  return {
    cod_extintor: extintor.cod_extintor,
    tipo_agente: extintor.tipo_agente,
    capacidade: extintor.capacidade,
    data_fabricacao: extintor.data_fabricacao,
    data_ultima_recarga: extintor.data_ultima_recarga ?? "",
    data_ultimo_teste_hidrostatico: extintor.data_ultimo_teste_hidrostatico ?? "",
    data_ultima_inspecao: extintor.data_ultima_inspecao,
    localizacao: extintor.localizacao,
  };
}

type Props = {
  inicial?: DadosFormulario;
  textoSalvar: string;
  /** Envia o corpo (opcionais vazios como null). Lança ErroApi para o formulário mostrar nos campos. */
  aoEnviar: (corpo: Record<Campo, string | null>) => Promise<void>;
};

/**
 * Campos do extintor, usados no cadastro (SIPE-11) e na edição (SIPE-13).
 */
export function FormularioExtintor({ inicial = FORMULARIO_VAZIO, textoSalvar, aoEnviar }: Props) {
  const [dados, setDados] = useState<DadosFormulario>(inicial);
  const [erros, setErros] = useState<Partial<Record<Campo, string>>>({});
  const [erroGeral, setErroGeral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  function alterar(campo: Campo, valor: string) {
    setDados({ ...dados, [campo]: valor });
    if (erros[campo]) setErros({ ...erros, [campo]: undefined });
  }

  async function salvar(evento: FormEvent) {
    evento.preventDefault();
    setErroGeral(null);
    const errosValidacao: Partial<Record<Campo, string>> = {};
    for (const campo of OBRIGATORIOS) {
      if (!dados[campo].trim()) errosValidacao[campo] = campo === "tipo_agente" ? "Escolha o tipo." : "Campo obrigatório.";
    }
    setErros(errosValidacao);
    if (Object.keys(errosValidacao).length > 0) return;

    setEnviando(true);
    try {
      const corpo = Object.fromEntries(
        Object.entries(dados).map(([campo, valor]) => [campo, valor.trim() === "" ? null : valor.trim()]),
      ) as Record<Campo, string | null>;
      await aoEnviar(corpo);
    } catch (e) {
      if (e instanceof ErroApi && e.codigo === "COD_EXTINTOR_DUPLICADO") {
        setErros({ cod_extintor: "Já existe um extintor com este código." });
      } else if (e instanceof ErroApi && e.detalhes.length > 0) {
        setErros(Object.fromEntries(e.detalhes.map((d) => [d.campo, d.mensagem])));
      } else {
        setErroGeral(e instanceof ErroApi ? e.message : "Não foi possível salvar. Tente novamente.");
      }
    } finally {
      setEnviando(false);
    }
  }

  function campoTexto(campo: Campo, rotulo: string, placeholder?: string) {
    return (
      <div className="campo">
        <label htmlFor={campo}>{rotulo}</label>
        <input
          id={campo}
          type="text"
          value={dados[campo]}
          placeholder={placeholder}
          onChange={(e) => alterar(campo, e.target.value)}
          aria-invalid={Boolean(erros[campo])}
          aria-describedby={erros[campo] ? `${campo}-erro` : undefined}
        />
        {erros[campo] && <span id={`${campo}-erro`} className="erro-campo">{erros[campo]}</span>}
      </div>
    );
  }

  function campoData(campo: Campo, rotulo: string, opcional = false) {
    return (
      <div className="campo">
        <label htmlFor={campo}>
          {rotulo}
          {opcional && <span className={estilos.opcional}> (opcional)</span>}
        </label>
        <input
          id={campo}
          type="date"
          value={dados[campo]}
          onChange={(e) => alterar(campo, e.target.value)}
          aria-invalid={Boolean(erros[campo])}
          aria-describedby={erros[campo] ? `${campo}-erro` : undefined}
        />
        {erros[campo] && <span id={`${campo}-erro`} className="erro-campo">{erros[campo]}</span>}
      </div>
    );
  }

  return (
    <form onSubmit={salvar} noValidate className={`cartao ${estilos.formulario}`}>
      {erroGeral && (
        <p role="alert" className="aviso aviso-erro" style={{ margin: 0 }}>
          {erroGeral}
        </p>
      )}

      <fieldset className={estilos.grupo}>
        <legend>Identificação</legend>
        {campoTexto("cod_extintor", "Código do extintor", "Ex.: EXT-001")}
        <div className="campo">
          <span id="tipo-rotulo" className={estilos.rotulo}>
            Tipo de agente
          </span>
          <div role="radiogroup" aria-labelledby="tipo-rotulo" className={estilos.tipos}>
            {TIPOS.map((tipo) => (
              <label key={tipo} className={estilos.tipo}>
                <input
                  type="radio"
                  name="tipo_agente"
                  value={tipo}
                  checked={dados.tipo_agente === tipo}
                  onChange={() => alterar("tipo_agente", tipo)}
                />
                <span>{NOME_TIPO_AGENTE[tipo]}</span>
              </label>
            ))}
          </div>
          {erros.tipo_agente && <span className="erro-campo">{erros.tipo_agente}</span>}
        </div>
        {campoTexto("capacidade", "Capacidade", "Ex.: 6 kg")}
        {campoTexto("localizacao", "Localização", "Ex.: Bloco A, corredor 2")}
      </fieldset>

      <fieldset className={estilos.grupo}>
        <legend>Datas</legend>
        <div className={estilos.datas}>
          {campoData("data_fabricacao", "Fabricação")}
          {campoData("data_ultima_inspecao", "Última inspeção")}
          {campoData("data_ultima_recarga", "Última recarga", true)}
          {campoData("data_ultimo_teste_hidrostatico", "Último teste hidrostático", true)}
        </div>
        <p className={estilos.dica}>Sem recarga ou teste anterior, os prazos contam da data de fabricação.</p>
      </fieldset>

      <button type="submit" className="botao botao-primario botao-bloco" disabled={enviando}>
        {enviando ? "Salvando…" : textoSalvar}
      </button>
    </form>
  );
}

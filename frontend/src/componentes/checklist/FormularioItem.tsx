"use client";

import { useState, type FormEvent } from "react";

import { TAMANHO_MAXIMO_DESCRICAO_ITEM, validarDescricaoItem } from "@/lib/validacao";

type Props = {
  id: string;
  rotulo: string;
  inicial?: string;
  textoSalvar: string;
  /** Salva e devolve a mensagem de erro da API, ou null se deu certo. */
  aoSalvar: (descricao: string) => Promise<string | null>;
  aoCancelar: () => void;
};

/** Campo de descrição de item, usado para criar e para editar. */
export function FormularioItem({ id, rotulo, inicial = "", textoSalvar, aoSalvar, aoCancelar }: Props) {
  const [descricao, setDescricao] = useState(inicial);
  const [erro, setErro] = useState<string | null>(null);
  const [salvando, setSalvando] = useState(false);

  async function salvar(evento: FormEvent) {
    evento.preventDefault();
    const erroValidacao = validarDescricaoItem(descricao);
    setErro(erroValidacao);
    if (erroValidacao) return;
    setSalvando(true);
    const erroApi = await aoSalvar(descricao.trim());
    setSalvando(false);
    setErro(erroApi);
  }

  return (
    <form onSubmit={salvar} noValidate style={{ display: "grid", gap: 12 }}>
      <div className="campo">
        <label htmlFor={id}>{rotulo}</label>
        <input
          id={id}
          type="text"
          value={descricao}
          maxLength={TAMANHO_MAXIMO_DESCRICAO_ITEM + 20}
          autoFocus
          onChange={(e) => setDescricao(e.target.value)}
          aria-invalid={Boolean(erro)}
          aria-describedby={erro ? `${id}-erro` : undefined}
          placeholder="Ex.: Lacre e pino de segurança intactos"
        />
        {erro && <span id={`${id}-erro`} className="erro-campo">{erro}</span>}
      </div>
      <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
        <button type="submit" className="botao botao-primario" disabled={salvando} style={{ flex: 1 }}>
          {salvando ? "Salvando…" : textoSalvar}
        </button>
        <button type="button" className="botao botao-secundario" onClick={aoCancelar} style={{ flex: 1 }}>
          Cancelar
        </button>
      </div>
    </form>
  );
}

"use client";

import { useState, type FormEvent } from "react";

import { enviarJson, ErroApi } from "@/lib/cliente/api";
import type { Usuario } from "@/lib/cliente/modelos";
import { TAMANHO_MINIMO_SENHA, validarNovoUsuario, type ErrosCampos } from "@/lib/validacao";

import type { Recurso } from "./textos";

type Campo = "nome" | "email" | "senha";
type Props = {
  recurso: Recurso;
  titulo: string;
  aoCadastrar: (usuario: Usuario) => void;
  aoCancelar: () => void;
};

/** Cadastro de Gestor ou Inspetor (nome, e-mail e senha inicial). */
export function FormularioUsuario({ recurso, titulo, aoCadastrar, aoCancelar }: Props) {
  const [dados, setDados] = useState({ nome: "", email: "", senha: "" });
  const [erros, setErros] = useState<ErrosCampos<Campo>>({});
  const [erroGeral, setErroGeral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  async function cadastrar(evento: FormEvent) {
    evento.preventDefault();
    setErroGeral(null);
    const errosValidacao = validarNovoUsuario(dados);
    setErros(errosValidacao);
    if (Object.keys(errosValidacao).length > 0) return;

    setEnviando(true);
    try {
      aoCadastrar(await enviarJson<Usuario>(recurso, "POST", { ...dados, email: dados.email.trim() }));
    } catch (e) {
      tratarErro(e);
    } finally {
      setEnviando(false);
    }
  }

  function tratarErro(e: unknown) {
    if (!(e instanceof ErroApi)) {
      setErroGeral("Não foi possível cadastrar. Tente novamente.");
    } else if (e.codigo === "EMAIL_JA_CADASTRADO") {
      setErros({ email: "Este e-mail já está cadastrado." });
    } else if (e.detalhes.length > 0) {
      setErros(Object.fromEntries(e.detalhes.map((d) => [d.campo, d.mensagem])));
    } else {
      setErroGeral(e.message);
    }
  }

  function campo(nome: Campo, rotulo: string, tipo: string, autoComplete: string, dica?: string) {
    const idErro = `${nome}-erro`;
    return (
      <div className="campo">
        <label htmlFor={`usuario-${nome}`}>{rotulo}</label>
        <input
          id={`usuario-${nome}`}
          type={tipo}
          autoComplete={autoComplete}
          value={dados[nome]}
          onChange={(e) => setDados({ ...dados, [nome]: e.target.value })}
          aria-invalid={Boolean(erros[nome])}
          aria-describedby={erros[nome] ? idErro : undefined}
        />
        {erros[nome] ? (
          <span id={idErro} className="erro-campo">{erros[nome]}</span>
        ) : (
          dica && <span className="dica">{dica}</span>
        )}
      </div>
    );
  }

  return (
    <form
      onSubmit={cadastrar}
      noValidate
      className="cartao"
      aria-label={titulo}
      style={{ display: "grid", gap: 16, marginBottom: 20, borderTop: "4px solid var(--primaria)" }}
    >
      <h2 style={{ fontSize: "1.15rem" }}>{titulo}</h2>
      {erroGeral && (
        <p role="alert" className="aviso aviso-erro" style={{ margin: 0 }}>
          {erroGeral}
        </p>
      )}
      {campo("nome", "Nome", "text", "name")}
      {campo("email", "E-mail", "email", "email")}
      {campo("senha", "Senha inicial", "password", "new-password", `Pelo menos ${TAMANHO_MINIMO_SENHA} caracteres.`)}
      <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
        <button type="submit" className="botao botao-primario" disabled={enviando} style={{ flex: 1 }}>
          {enviando ? "Cadastrando…" : "Cadastrar"}
        </button>
        <button type="button" className="botao botao-secundario" onClick={aoCancelar} style={{ flex: 1 }}>
          Cancelar
        </button>
      </div>
    </form>
  );
}

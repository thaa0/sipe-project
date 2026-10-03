"use client";

import { useState, type FormEvent } from "react";

import { validarLogin, type ErrosCampos } from "@/lib/validacao";

import estilos from "./FormularioLogin.module.css";

type Props = {
  destino: string;
  /** Navegação após o login; substituível nos testes. */
  aoEntrar?: (destino: string) => void;
};

export function FormularioLogin({ destino, aoEntrar = (url) => window.location.assign(url) }: Props) {
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erros, setErros] = useState<ErrosCampos<"email" | "senha">>({});
  const [erroGeral, setErroGeral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  async function entrar(evento: FormEvent) {
    evento.preventDefault();
    setErroGeral(null);
    const errosValidacao = validarLogin(email, senha);
    setErros(errosValidacao);
    if (Object.keys(errosValidacao).length > 0) return;

    setEnviando(true);
    try {
      const resposta = await fetch("/api/auth/login", {
        method: "POST",
        headers: { "content-type": "application/json" },
        body: JSON.stringify({ email: email.trim(), senha }),
      });
      if (resposta.ok) {
        aoEntrar(destino);
        return;
      }
      setErroGeral(
        resposta.status === 401
          ? "Credenciais inválidas."
          : "O sistema está indisponível no momento. Tente novamente em instantes.",
      );
    } catch {
      setErroGeral("Não foi possível conectar. Verifique sua internet e tente novamente.");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <form onSubmit={entrar} noValidate className={estilos.formulario}>
      {erroGeral && (
        <p role="alert" className="aviso aviso-erro">
          {erroGeral}
        </p>
      )}
      <div className="campo">
        <label htmlFor="email">E-mail</label>
        <input
          id="email"
          type="email"
          inputMode="email"
          autoComplete="username"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          aria-invalid={Boolean(erros.email)}
          aria-describedby={erros.email ? "email-erro" : undefined}
        />
        {erros.email && <span id="email-erro" className="erro-campo">{erros.email}</span>}
      </div>
      <div className="campo">
        <label htmlFor="senha">Senha</label>
        <input
          id="senha"
          type="password"
          autoComplete="current-password"
          value={senha}
          onChange={(e) => setSenha(e.target.value)}
          aria-invalid={Boolean(erros.senha)}
          aria-describedby={erros.senha ? "senha-erro" : undefined}
        />
        {erros.senha && <span id="senha-erro" className="erro-campo">{erros.senha}</span>}
      </div>
      <button type="submit" className="botao botao-primario botao-bloco" disabled={enviando}>
        {enviando ? "Entrando…" : "Entrar"}
      </button>
    </form>
  );
}

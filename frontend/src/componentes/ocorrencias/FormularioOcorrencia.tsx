"use client";

import Link from "next/link";
import { useRef, useState } from "react";

import { chamarApi, ErroApi } from "@/lib/cliente/api";
import { NOME_TIPO_OCORRENCIA, type TipoOcorrencia } from "@/lib/cliente/modelos";
import { useConectado } from "@/lib/conexao";
import { MENSAGEM_NAO_ENCONTRADO } from "@/lib/inspecao";

import { CampoFoto } from "../CampoFoto";
import estilos from "./FormularioOcorrencia.module.css";

const TIPOS: TipoOcorrencia[] = ["uso_emergencial", "dano", "extravio_furto", "outro"];

/** O que acontece com o extintor em cada tipo (Fonte §3.3). */
const EFEITO: Partial<Record<TipoOcorrencia, string>> = {
  uso_emergencial: "O extintor ficará pendente de recarga.",
  extravio_furto: "O extintor será desativado e sairá das listas, inspeções e alertas.",
};

type Props = {
  extintor: { id_extintor: string; cod_extintor: string; localizacao: string };
  voltar: { href: string; rotulo: string };
};

/** Registro de ocorrência (SIPE-26) por Gestor ou Inspetor, com foto opcional. Só funciona com internet. */
export function FormularioOcorrencia({ extintor, voltar }: Props) {
  const conectado = useConectado();
  const [tipo, setTipo] = useState<TipoOcorrencia | null>(null);
  const [descricao, setDescricao] = useState("");
  const [foto, setFoto] = useState<Blob | null>(null);
  const [preparandoFoto, setPreparandoFoto] = useState(false);
  const [erros, setErros] = useState<{ tipo?: string; descricao?: string }>({});
  const [erroGeral, setErroGeral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);
  const [registrada, setRegistrada] = useState<TipoOcorrencia | null>(null);
  const resumoErro = useRef<HTMLParagraphElement>(null);

  if (registrada) {
    return (
      <section className={`cartao ${estilos.sucesso}`}>
        <p role="status" className="aviso aviso-sucesso">
          Ocorrência registrada. Os Gestores serão avisados por e-mail.
        </p>
        {EFEITO[registrada] && <p className="texto-auxiliar">{EFEITO[registrada]}</p>}
        <Link href={voltar.href} className="botao botao-primario botao-bloco">
          {voltar.rotulo}
        </Link>
      </section>
    );
  }

  async function registrar(evento: React.FormEvent) {
    evento.preventDefault();
    setErroGeral(null);
    const novosErros = {
      tipo: tipo ? undefined : "Escolha o tipo.",
      descricao: descricao.trim() ? undefined : "Descreva o que aconteceu.",
    };
    setErros(novosErros);
    if (!tipo || novosErros.descricao) {
      return;
    }
    const corpo = new FormData();
    corpo.append(
      "dados",
      new Blob([JSON.stringify({ extintor_id: extintor.id_extintor, tipo, descricao: descricao.trim() })], {
        type: "application/json",
      }),
    );
    if (foto) {
      corpo.append("foto", foto, "foto.jpg");
    }
    setEnviando(true);
    try {
      await chamarApi("ocorrencias", { method: "POST", body: corpo });
      setRegistrada(tipo);
    } catch (erro) {
      setErroGeral(
        erro instanceof ErroApi && erro.status === 404
          ? MENSAGEM_NAO_ENCONTRADO
          : erro instanceof Error
            ? erro.message
            : "Algo deu errado. Tente novamente.",
      );
      resumoErro.current?.focus();
    } finally {
      setEnviando(false);
    }
  }

  const destrutiva = tipo === "extravio_furto";

  return (
    <form className={estilos.formulario} onSubmit={registrar} noValidate>
      <p className={estilos.extintor}>
        Extintor <strong>{extintor.cod_extintor}</strong> · {extintor.localizacao}
      </p>

      {!conectado && (
        <p className="aviso aviso-alerta" role="status">
          Sem internet. Ocorrências só podem ser registradas online; conecte-se para continuar.
        </p>
      )}
      <p ref={resumoErro} tabIndex={-1} className={erroGeral ? "aviso aviso-erro" : "visualmente-oculto"} role="alert">
        {erroGeral}
      </p>

      <fieldset className={estilos.grupo} disabled={!conectado}>
        <legend className={estilos.rotulo}>Tipo</legend>
        <div className={estilos.tipos} aria-describedby={erros.tipo ? "erro-tipo" : undefined}>
          {TIPOS.map((t) => (
            <label key={t} className={`${estilos.tipo} ${t === "extravio_furto" ? estilos.perigo : ""}`}>
              <input
                type="radio"
                name="tipo"
                value={t}
                checked={tipo === t}
                onChange={() => {
                  setTipo(t);
                  setErros((e) => ({ ...e, tipo: undefined }));
                }}
              />
              <span>{NOME_TIPO_OCORRENCIA[t]}</span>
            </label>
          ))}
        </div>
        {erros.tipo && (
          <span id="erro-tipo" className="erro-campo">
            {erros.tipo}
          </span>
        )}
        {tipo && EFEITO[tipo] && (
          <p className={`aviso ${destrutiva ? "aviso-erro" : "aviso-info"}`}>{EFEITO[tipo]}</p>
        )}
      </fieldset>

      <div className="campo">
        <label htmlFor="descricao">Descrição</label>
        <textarea
          id="descricao"
          rows={4}
          maxLength={2000}
          disabled={!conectado}
          value={descricao}
          aria-invalid={Boolean(erros.descricao)}
          aria-describedby={erros.descricao ? "erro-descricao" : undefined}
          onChange={(e) => setDescricao(e.target.value)}
        />
        {erros.descricao && (
          <span id="erro-descricao" className="erro-campo">
            {erros.descricao}
          </span>
        )}
      </div>

      {conectado && <CampoFoto aoMudar={setFoto} aoPreparar={setPreparandoFoto} />}

      <button
        type="submit"
        className={`botao ${destrutiva ? "botao-perigo" : "botao-primario"} ${estilos.registrar}`}
        disabled={!conectado || enviando || preparandoFoto}
      >
        {enviando ? "Registrando..." : destrutiva ? "Registrar e desativar extintor" : "Registrar ocorrência"}
      </button>
    </form>
  );
}

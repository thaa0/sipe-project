"use client";

import Link from "next/link";
import { useState, type FormEvent } from "react";

import { enviarJson, ErroApi } from "@/lib/cliente/api";
import { NOME_TIPO_AGENTE, type Extintor, type TipoAgente } from "@/lib/cliente/modelos";
import { formatarDataSimples } from "@/lib/formatacao";

import { TituloPagina } from "../TituloPagina";
import estilos from "./CadastroExtintor.module.css";
import { SeloSituacao } from "./SeloSituacao";

type Campo =
  | "cod_extintor"
  | "tipo_agente"
  | "capacidade"
  | "data_fabricacao"
  | "data_ultima_recarga"
  | "data_ultimo_teste_hidrostatico"
  | "data_ultima_inspecao"
  | "localizacao";

type Dados = Record<Campo, string>;

const VAZIO: Dados = {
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

function validar(dados: Dados): Partial<Record<Campo, string>> {
  const erros: Partial<Record<Campo, string>> = {};
  for (const campo of OBRIGATORIOS) {
    if (!dados[campo].trim()) erros[campo] = campo === "tipo_agente" ? "Escolha o tipo." : "Campo obrigatório.";
  }
  return erros;
}

/**
 * Cadastro de extintor (SIPE-11). Depois de salvar, mostra o QR (só o UUID) e os vencimentos calculados.
 */
export function CadastroExtintor() {
  const [dados, setDados] = useState<Dados>(VAZIO);
  const [erros, setErros] = useState<Partial<Record<Campo, string>>>({});
  const [erroGeral, setErroGeral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);
  const [criado, setCriado] = useState<Extintor | null>(null);

  function alterar(campo: Campo, valor: string) {
    setDados({ ...dados, [campo]: valor });
    if (erros[campo]) setErros({ ...erros, [campo]: undefined });
  }

  async function salvar(evento: FormEvent) {
    evento.preventDefault();
    setErroGeral(null);
    const errosValidacao = validar(dados);
    setErros(errosValidacao);
    if (Object.keys(errosValidacao).length > 0) return;

    setEnviando(true);
    try {
      const corpo = Object.fromEntries(
        Object.entries(dados).map(([campo, valor]) => [campo, valor.trim() === "" ? null : valor.trim()]),
      );
      setCriado(await enviarJson<Extintor>("extintores", "POST", corpo));
    } catch (e) {
      if (e instanceof ErroApi && e.codigo === "COD_EXTINTOR_DUPLICADO") {
        setErros({ cod_extintor: "Já existe um extintor com este código." });
      } else if (e instanceof ErroApi && e.detalhes.length > 0) {
        setErros(Object.fromEntries(e.detalhes.map((d) => [d.campo, d.mensagem])));
      } else {
        setErroGeral(e instanceof ErroApi ? e.message : "Não foi possível cadastrar. Tente novamente.");
      }
    } finally {
      setEnviando(false);
    }
  }

  if (criado) {
    return (
      <Sucesso
        extintor={criado}
        aoCadastrarOutro={() => {
          setCriado(null);
          setDados(VAZIO);
          setErros({});
        }}
      />
    );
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
    <>
      <TituloPagina
        titulo="Novo extintor"
        descricao="O QR code é gerado automaticamente ao salvar."
        acao={
          <Link href="/extintores/importar" className="botao botao-secundario">
            Importar planilha
          </Link>
        }
      />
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
          {enviando ? "Salvando…" : "Cadastrar extintor"}
        </button>
      </form>
    </>
  );
}

function Sucesso({ extintor, aoCadastrarOutro }: { extintor: Extintor; aoCadastrarOutro: () => void }) {
  const qr = `/api/extintores/${extintor.id_extintor}/qrcode`;
  return (
    <section className={`cartao ${estilos.sucesso}`} aria-labelledby="sucesso-titulo">
      <p role="status" className="aviso aviso-sucesso" style={{ margin: 0 }}>
        Extintor cadastrado.
      </p>
      <h1 id="sucesso-titulo">{extintor.cod_extintor}</h1>
      <p className={estilos.subtitulo}>
        {NOME_TIPO_AGENTE[extintor.tipo_agente]} · {extintor.capacidade} · {extintor.localizacao}
      </p>
      <SeloSituacao situacao={extintor.situacao} />
      {/* eslint-disable-next-line @next/next/no-img-element -- imagem gerada pela API via BFF, com sessão */}
      <img src={qr} alt={`QR code do extintor ${extintor.cod_extintor}`} width={220} height={220} className={estilos.qr} />
      <h2 className={estilos.tituloVencimentos}>Próximos vencimentos</h2>
      <dl className={estilos.vencimentos}>
        <div>
          <dt>Recarga</dt>
          <dd>{formatarDataSimples(extintor.vencimentos.recarga)}</dd>
        </div>
        <div>
          <dt>Teste hidrostático</dt>
          <dd>{formatarDataSimples(extintor.vencimentos.teste_hidrostatico)}</dd>
        </div>
        <div>
          <dt>Inspeção</dt>
          <dd>{formatarDataSimples(extintor.vencimentos.inspecao)}</dd>
        </div>
      </dl>
      <div className={estilos.acoes}>
        <a href={qr} download={`qr-${extintor.cod_extintor}.png`} className="botao botao-secundario">
          Baixar QR
        </a>
        <button type="button" className="botao botao-primario" onClick={aoCadastrarOutro}>
          Cadastrar outro
        </button>
      </div>
    </section>
  );
}

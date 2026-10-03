"use client";

import Link from "next/link";
import { useRef, useState, type FormEvent } from "react";

import { enviarArquivo, ErroApi, type DetalheErro } from "@/lib/cliente/api";

import { TituloPagina } from "../TituloPagina";
import estilos from "./ImportacaoExtintores.module.css";

type Resultado =
  | { tipo: "sucesso"; total: number }
  | { tipo: "erros"; mensagem: string; detalhes: DetalheErro[] }
  | { tipo: "falha"; mensagem: string };

/**
 * Carga em lote por planilha CSV (SIPE-12). Tudo ou nada: com qualquer erro, nada é importado.
 */
export function ImportacaoExtintores() {
  const campoArquivo = useRef<HTMLInputElement>(null);
  const [arquivo, setArquivo] = useState<File | null>(null);
  const [erroArquivo, setErroArquivo] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);
  const [resultado, setResultado] = useState<Resultado | null>(null);

  async function importar(evento: FormEvent) {
    evento.preventDefault();
    setResultado(null);
    if (!arquivo) {
      setErroArquivo("Escolha o arquivo .csv da planilha.");
      return;
    }
    setErroArquivo(null);
    setEnviando(true);
    try {
      const { total_criados } = await enviarArquivo<{ total_criados: number }>("extintores/lote", "arquivo", arquivo);
      setResultado({ tipo: "sucesso", total: total_criados });
      setArquivo(null);
      if (campoArquivo.current) campoArquivo.current.value = "";
    } catch (e) {
      if (e instanceof ErroApi && e.codigo === "LOTE_INVALIDO") {
        setResultado({ tipo: "erros", mensagem: e.message, detalhes: e.detalhes });
      } else {
        setResultado({ tipo: "falha", mensagem: e instanceof ErroApi ? e.message : "Não foi possível importar." });
      }
    } finally {
      setEnviando(false);
    }
  }

  return (
    <>
      <TituloPagina
        titulo="Importar extintores"
        descricao="Cadastre vários extintores de uma vez a partir de uma planilha CSV."
        acao={
          <Link href="/extintores/novo" className="botao botao-secundario">
            Cadastrar um a um
          </Link>
        }
      />

      <div className={`cartao ${estilos.cartao}`}>
        <ol className={estilos.passos}>
          <li>
            <a href="/api/extintores/lote/modelo" download className={estilos.link}>
              Baixe o modelo da planilha
            </a>{" "}
            e preencha uma linha por extintor.
          </li>
          <li>
            Datas no formato <strong>DD-MM-AAAA</strong>; tipo <strong>po_quimico</strong>, <strong>agua</strong> ou{" "}
            <strong>co2</strong>. Última recarga e último teste hidrostático podem ficar vazios.
          </li>
          <li>Salve como CSV UTF-8, separado por ponto e vírgula, e envie abaixo.</li>
        </ol>

        <form onSubmit={importar} noValidate className={estilos.formulario}>
          <div className="campo">
            <label htmlFor="arquivo">Planilha (.csv)</label>
            <input
              ref={campoArquivo}
              id="arquivo"
              type="file"
              accept=".csv,text/csv"
              onChange={(e) => {
                setArquivo(e.target.files?.[0] ?? null);
                setErroArquivo(null);
                setResultado(null);
              }}
              aria-invalid={Boolean(erroArquivo)}
              aria-describedby={erroArquivo ? "arquivo-erro" : undefined}
              className={estilos.arquivo}
            />
            {erroArquivo && (
              <span id="arquivo-erro" className="erro-campo">
                {erroArquivo}
              </span>
            )}
          </div>
          <button type="submit" className="botao botao-primario" disabled={enviando}>
            {enviando ? "Importando…" : "Importar"}
          </button>
        </form>
      </div>

      {resultado?.tipo === "sucesso" && (
        <p role="status" className="aviso aviso-sucesso">
          {resultado.total === 1 ? "1 extintor importado." : `${resultado.total} extintores importados.`}{" "}
          <Link href="/extintores">Ver a lista</Link>
        </p>
      )}
      {resultado?.tipo === "falha" && (
        <p role="alert" className="aviso aviso-erro">
          {resultado.mensagem}
        </p>
      )}
      {resultado?.tipo === "erros" && (
        <section className={estilos.erros} aria-labelledby="erros-titulo">
          <p role="alert" className="aviso aviso-erro">
            <strong id="erros-titulo">Nada foi importado.</strong>{" "}
            {resultado.mensagem.replace(/^A planilha tem erros e nada foi importado\. /, "")}
          </p>
          <div className={estilos.rolagem}>
            <table className={estilos.tabela}>
              <thead>
                <tr>
                  <th scope="col">Linha</th>
                  <th scope="col">Coluna</th>
                  <th scope="col">Problema</th>
                </tr>
              </thead>
              <tbody>
                {resultado.detalhes.map((detalhe, i) => (
                  <tr key={i}>
                    <td>{detalhe.linha ?? "-"}</td>
                    <td>{detalhe.coluna ? quebravelNoSublinhado(detalhe.coluna) : "-"}</td>
                    <td>{detalhe.mensagem}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </>
  );
}

/** Nomes de coluna como no cabeçalho da planilha, podendo quebrar a linha só depois de "_". */
function quebravelNoSublinhado(coluna: string): string {
  return coluna.replaceAll("_", "_\u200B");
}

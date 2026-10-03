"use client";

import { useEffect, useRef, useState, type FormEvent } from "react";

import { chamarApi, enviarArquivo, ErroApi } from "@/lib/cliente/api";
import type { MetadadosPlanta } from "@/lib/cliente/modelos";
import { formatarDataHora } from "@/lib/formatacao";

import { TituloPagina } from "../TituloPagina";
import estilos from "./Planta.module.css";

export const TAMANHO_MAXIMO_PLANTA = 15 * 1024 * 1024;
const TIPOS_ACEITOS = ["image/png", "image/jpeg"];

export function validarImagemPlanta(arquivo: File): string | null {
  if (!TIPOS_ACEITOS.includes(arquivo.type)) return "Formato não aceito. Escolha uma imagem PNG ou JPEG.";
  if (arquivo.size > TAMANHO_MAXIMO_PLANTA) return "A imagem tem mais de 15 MB. Reduza e tente de novo.";
  return null;
}

/**
 * Envio da planta baixa pelo Admin (SIPE-16), com pré-visualização antes de enviar. Enviar de novo substitui.
 */
export function EnvioPlanta({ inicial }: { inicial: MetadadosPlanta | null }) {
  const [atual, setAtual] = useState(inicial);
  const [arquivo, setArquivo] = useState<File | null>(null);
  const [previa, setPrevia] = useState<string | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  const [sucesso, setSucesso] = useState(false);
  const [enviando, setEnviando] = useState(false);
  const campoArquivo = useRef<HTMLInputElement>(null);

  useEffect(() => () => {
    if (previa) URL.revokeObjectURL(previa);
  }, [previa]);

  function escolher(selecionado: File | null) {
    setSucesso(false);
    setArquivo(null);
    setPrevia(null);
    if (!selecionado) return;
    const problema = validarImagemPlanta(selecionado);
    setErro(problema);
    if (problema) return;
    setArquivo(selecionado);
    setPrevia(URL.createObjectURL(selecionado));
  }

  async function enviar(evento: FormEvent) {
    evento.preventDefault();
    if (!arquivo) {
      setErro("Escolha a imagem da planta.");
      return;
    }
    setEnviando(true);
    setErro(null);
    try {
      await enviarArquivo<void>("planta-baixa", "arquivo", arquivo, "PUT");
      setAtual(await chamarApi<MetadadosPlanta>("planta-baixa/metadados"));
      setArquivo(null);
      setPrevia(null);
      setSucesso(true);
      if (campoArquivo.current) campoArquivo.current.value = "";
    } catch (e) {
      setErro(e instanceof ErroApi ? e.message : "Não foi possível enviar a planta.");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <>
      <TituloPagina
        titulo="Planta baixa"
        descricao="Uma imagem da planta do campus, onde os Gestores marcam a posição de cada extintor."
      />
      {sucesso && (
        <p role="status" className="aviso aviso-sucesso">
          Planta enviada.
        </p>
      )}

      <div className={estilos.envio}>
        <section className="cartao" aria-labelledby="titulo-atual">
          <h2 id="titulo-atual" className={estilos.subtitulo}>
            {previa ? "Pré-visualização" : "Planta atual"}
          </h2>
          {previa ? (
            // eslint-disable-next-line @next/next/no-img-element -- prévia local (object URL)
            <img src={previa} alt="Pré-visualização da nova planta" className={estilos.imagem} />
          ) : atual ? (
            <>
              {/* eslint-disable-next-line @next/next/no-img-element -- imagem da API via BFF, com sessão */}
              <img
                src={`/api/planta-baixa?v=${encodeURIComponent(atual.atualizado_em)}`}
                alt="Planta baixa atual"
                className={estilos.imagem}
              />
              <p className={estilos.legenda}>Enviada em {formatarDataHora(atual.atualizado_em)}</p>
            </>
          ) : (
            <p className={estilos.vazio}>Nenhuma planta enviada ainda.</p>
          )}
        </section>

        <form onSubmit={enviar} noValidate className={`cartao ${estilos.formulario}`}>
          <div className="campo">
            <label htmlFor="planta">{atual ? "Substituir por outra imagem" : "Imagem da planta"}</label>
            <input
              ref={campoArquivo}
              id="planta"
              type="file"
              accept="image/png,image/jpeg"
              onChange={(e) => escolher(e.target.files?.[0] ?? null)}
              aria-invalid={Boolean(erro)}
              aria-describedby="planta-ajuda"
              className={estilos.arquivo}
            />
            {erro ? (
              <span id="planta-ajuda" className="erro-campo" role="alert">
                {erro}
              </span>
            ) : (
              <span id="planta-ajuda" className="dica">
                PNG ou JPEG, até 15 MB. Exporte em alta resolução (ex.: 6000 px de largura) para a planta continuar nítida
                com zoom. As posições já marcadas são relativas à imagem: troque por uma planta com o mesmo enquadramento.
              </span>
            )}
          </div>
          <button type="submit" className="botao botao-primario" disabled={enviando || !arquivo}>
            {enviando ? "Enviando…" : "Enviar planta"}
          </button>
        </form>
      </div>
    </>
  );
}

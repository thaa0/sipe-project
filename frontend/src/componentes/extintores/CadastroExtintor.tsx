"use client";

import Link from "next/link";
import { useState } from "react";

import { enviarJson } from "@/lib/cliente/api";
import type { Extintor } from "@/lib/cliente/modelos";

import { TituloPagina } from "../TituloPagina";
import estilos from "./CadastroExtintor.module.css";
import { FormularioExtintor } from "./FormularioExtintor";
import { ResumoExtintor } from "./ResumoExtintor";

/**
 * Cadastro de extintor (SIPE-11). Depois de salvar, mostra o QR (só o UUID) e os vencimentos calculados.
 */
export function CadastroExtintor() {
  const [criado, setCriado] = useState<Extintor | null>(null);
  const [versaoFormulario, setVersaoFormulario] = useState(0);

  if (criado) {
    const qr = `/api/extintores/${criado.id_extintor}/qrcode`;
    return (
      <section className={`cartao ${estilos.sucesso}`} aria-labelledby="resumo-titulo">
        <p role="status" className="aviso aviso-sucesso" style={{ margin: 0 }}>
          Extintor cadastrado.
        </p>
        <ResumoExtintor extintor={criado} />
        {/* eslint-disable-next-line @next/next/no-img-element -- imagem gerada pela API via BFF, com sessão */}
        <img src={qr} alt={`QR code do extintor ${criado.cod_extintor}`} width={220} height={220} className={estilos.qr} />
        <div className={estilos.acoes}>
          <a href={qr} download={`qr-${criado.cod_extintor}.png`} className="botao botao-secundario">
            Baixar QR
          </a>
          <Link href={`/extintores/${criado.id_extintor}`} className="botao botao-secundario">
            Ver extintor
          </Link>
          <button
            type="button"
            className="botao botao-primario"
            onClick={() => {
              setCriado(null);
              setVersaoFormulario((v) => v + 1);
            }}
          >
            Cadastrar outro
          </button>
        </div>
      </section>
    );
  }

  return (
    <>
      <Link href="/extintores" style={{ color: "var(--texto-suave)", textDecoration: "none", fontWeight: 600 }}>
        ← Extintores
      </Link>
      <TituloPagina
        titulo="Novo extintor"
        descricao="O QR code é gerado automaticamente ao salvar."
        acao={
          <Link href="/extintores/importar" className="botao botao-secundario">
            Importar planilha
          </Link>
        }
      />
      <FormularioExtintor
        key={versaoFormulario}
        textoSalvar="Cadastrar extintor"
        aoEnviar={async (corpo) => setCriado(await enviarJson<Extintor>("extintores", "POST", corpo))}
      />
    </>
  );
}

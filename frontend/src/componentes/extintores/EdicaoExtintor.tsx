"use client";

import { useState } from "react";

import { enviarJson } from "@/lib/cliente/api";
import type { Extintor } from "@/lib/cliente/modelos";

import { TituloPagina } from "../TituloPagina";
import estilos from "./CadastroExtintor.module.css";
import { dadosDe, FormularioExtintor } from "./FormularioExtintor";
import { ResumoExtintor } from "./ResumoExtintor";

/**
 * Edição do extintor (SIPE-13). O UUID não muda: o QR impresso continua válido.
 */
export function EdicaoExtintor({ extintor }: { extintor: Extintor }) {
  const [salvo, setSalvo] = useState<Extintor | null>(null);

  return (
    <>
      <TituloPagina
        titulo={`Editar ${extintor.cod_extintor}`}
        descricao="Vencimentos e situação são recalculados ao salvar. O QR code continua o mesmo."
      />
      {salvo && (
        <section className={`cartao ${estilos.sucesso}`} style={{ marginBottom: 16 }} aria-labelledby="resumo-titulo">
          <p role="status" className="aviso aviso-sucesso" style={{ margin: 0 }}>
            Alterações salvas.
          </p>
          <ResumoExtintor extintor={salvo} />
        </section>
      )}
      <FormularioExtintor
        inicial={dadosDe(extintor)}
        textoSalvar="Salvar alterações"
        aoEnviar={async (corpo) =>
          setSalvo(await enviarJson<Extintor>(`extintores/${extintor.id_extintor}`, "PUT", corpo))
        }
      />
    </>
  );
}

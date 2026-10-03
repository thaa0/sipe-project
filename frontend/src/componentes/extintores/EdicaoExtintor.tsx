"use client";

import Link from "next/link";
import { useState } from "react";

import { enviarJson } from "@/lib/cliente/api";
import type { Extintor } from "@/lib/cliente/modelos";

import { TituloPagina } from "../TituloPagina";
import estilos from "./CadastroExtintor.module.css";
import { DesativarExtintor } from "./DesativarExtintor";
import { dadosDe, FormularioExtintor } from "./FormularioExtintor";
import { ResumoExtintor } from "./ResumoExtintor";
import { SeloDesativado } from "./SeloDesativado";

/**
 * Edição do extintor (SIPE-13). O UUID não muda: o QR impresso continua válido.
 */
export function EdicaoExtintor({ extintor }: { extintor: Extintor }) {
  const [salvo, setSalvo] = useState<Extintor | null>(null);
  const [ativo, setAtivo] = useState(extintor.ativo);

  return (
    <>
      <Link href={`/extintores/${extintor.id_extintor}`} className="link-voltar">
        {extintor.cod_extintor}
      </Link>
      <TituloPagina
        titulo={`Editar ${extintor.cod_extintor}`}
        descricao="Vencimentos e situação são recalculados ao salvar. O QR code continua o mesmo."
      />
      {salvo && (
        <section className={`cartao ${estilos.sucesso} ${estilos.salvo}`} aria-labelledby="resumo-titulo">
          <p role="status" className="aviso aviso-sucesso">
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
      <section className={`cartao ${estilos.foraDeUso}`} aria-labelledby="titulo-desativar">
        <h2 id="titulo-desativar">Extintor fora de uso</h2>
        {ativo ? (
          <>
            <p>Desative quando o extintor for retirado do campus. O histórico é mantido.</p>
            <DesativarExtintor extintor={extintor} aoDesativar={(e) => setAtivo(e.ativo)} />
          </>
        ) : (
          <p role="status" className={estilos.desativado}>
            <SeloDesativado /> Este extintor está desativado.
          </p>
        )}
      </section>
    </>
  );
}

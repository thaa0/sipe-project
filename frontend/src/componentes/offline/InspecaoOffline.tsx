"use client";

import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useEffect, useState } from "react";

import { useConectado } from "@/lib/conexao";
import { ehUuid } from "@/lib/inspecao";
import { lerChecklist, type ChecklistEmCache } from "@/lib/offline/checklist";
import { rotuloIdentificador } from "@/lib/offline/pendentes";
import { EVENTO_FILA } from "@/lib/offline/sincronizacao";

import { FormularioInspecao } from "../inspecoes/FormularioInspecao";
import { LeitorQr, type ExtintorIdentificado } from "../inspecoes/LeitorQr";
import { TituloPagina } from "../TituloPagina";
import estilos from "./InspecaoOffline.module.css";
import { PrepararOffline } from "./PrepararOffline";

type Estado = { tipo: "carregando" } | { tipo: "sem-checklist" } | { tipo: "pronto"; checklist: ChecklistEmCache };

/** Identificador vindo da URL quando o service worker redireciona /inspecoes/nova?extintor=…|cod=… sem rede. */
function identificadoNaUrl(parametros: URLSearchParams): ExtintorIdentificado | null {
  const id = parametros.get("extintor");
  if (id && ehUuid(id)) return { origem: "qr_id", valor: id.trim().toLowerCase() };
  const cod = parametros.get("cod")?.trim();
  return cod ? { origem: "cod_manual", valor: cod } : null;
}

/**
 * Inspeção sem internet (SIPE-23). O extintor não é validado: o app guarda o UUID do QR ou o código digitado e o
 * formulário usa o checklist ativo em cache. A inspeção vai para a fila do aparelho e é enviada depois (SIPE-24).
 */
export function InspecaoOffline() {
  const conectado = useConectado();
  const parametros = useSearchParams();
  const [estado, setEstado] = useState<Estado>({ tipo: "carregando" });
  const [extintor, setExtintor] = useState<ExtintorIdentificado | null>(() => identificadoNaUrl(parametros));
  const [rodada, setRodada] = useState(0);

  useEffect(() => {
    lerChecklist()
      .then((checklist) => setEstado(checklist?.itens.length ? { tipo: "pronto", checklist } : { tipo: "sem-checklist" }))
      .catch(() => setEstado({ tipo: "sem-checklist" }));
  }, []);

  function proximo() {
    window.dispatchEvent(new Event(EVENTO_FILA));
    setExtintor(null);
    setRodada((r) => r + 1);
  }


  return (
    <>
      {conectado && <PrepararOffline />}
      <TituloPagina
        titulo="Inspeção sem internet"
        descricao="A inspeção fica salva no aparelho e é enviada quando houver conexão (em até 24 horas)."
      />
      {conectado && (
        <p className="aviso aviso-info">
          Você está online. Para validar o extintor na hora, use{" "}
          <Link href="/inspecoes/escanear">Escanear</Link>.
        </p>
      )}

      {estado.tipo === "carregando" && <p className="texto-auxiliar">Carregando o checklist salvo…</p>}
      {estado.tipo === "sem-checklist" && (
        <p className="aviso aviso-alerta" role="alert">
          Este aparelho ainda não tem o checklist salvo. Abra o app com internet pelo menos uma vez (tela Escanear)
          para poder inspecionar sem conexão.
        </p>
      )}

      {estado.tipo === "pronto" &&
        (extintor ? (
          <div className="pilha">
            <p className={`cartao ${estilos.identificado}`}>
              <span className="texto-auxiliar">{extintor.origem === "qr_id" ? "QR lido" : "Código digitado"}</span>
              <strong>{extintor.valor}</strong>
            </p>
            <FormularioInspecao
              key={rodada}
              contexto={{
                id_extintor: "",
                cod_extintor: rotuloIdentificador(extintor.origem, extintor.valor),
                tipo_agente: "agua",
                capacidade: "",
                localizacao: "",
                posicionado: true,
                checklist: estado.checklist.itens,
              }}
              offline={{ identificador: extintor.valor, origem: extintor.origem, aoProximo: proximo }}
            />
          </div>
        ) : (
          <LeitorQr key={rodada} aoIdentificar={setExtintor} />
        ))}
    </>
  );
}

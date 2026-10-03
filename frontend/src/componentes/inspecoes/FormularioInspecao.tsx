"use client";

import Link from "next/link";
import { useEffect, useRef, useState } from "react";

import { chamarApi, ErroApi } from "@/lib/cliente/api";
import {
  NOME_STATUS_ITEM,
  type ContextoInspecao,
  type InspecaoRegistrada,
  type StatusItem,
} from "@/lib/cliente/modelos";
import { agoraComFuso, hojeLocal, itensSemResposta, MENSAGEM_NAO_ENCONTRADO, type Resposta } from "@/lib/inspecao";
import { guardarChecklist } from "@/lib/offline/checklist";
import { salvarPendente, type NovaPendente, type OrigemIdentificador } from "@/lib/offline/pendentes";

import { CampoFoto } from "../CampoFoto";
import estilos from "./FormularioInspecao.module.css";
import { SeloStatusInspecao } from "./SeloStatusInspecao";

const STATUS: StatusItem[] = ["conforme", "nao_conforme", "nao_aplicavel"];
const SEM_RESPOSTA = "Escolha uma opção.";

type Manutencao = { realizada: boolean; data: string };

type Props = {
  contexto: ContextoInspecao;
  /**
   * Modo offline (SIPE-23): o extintor não é validado; a inspeção vai para a fila do aparelho com o identificador lido
   * (UUID do QR ou código digitado) e será enviada na sincronização (SIPE-24).
   */
  offline?: { identificador: string; origem: OrigemIdentificador; aoProximo: () => void };
};

/**
 * Formulário de inspeção (SIPE-21): cada item ativo recebe Conforme / Não conforme / Não aplicável, com observação
 * opcional; foto única e opcional ao final; recarga e teste hidrostático realizados com data.
 */
export function FormularioInspecao({ contexto, offline }: Props) {
  const ids = contexto.checklist.map((item) => item.id_item_checklist);
  const [respostas, setRespostas] = useState<Record<string, Resposta>>({});
  const [comObservacao, setComObservacao] = useState<Set<string>>(new Set());
  const [faltando, setFaltando] = useState<string[]>([]);
  const [observacaoGeral, setObservacaoGeral] = useState("");
  const [recarga, setRecarga] = useState<Manutencao>({ realizada: false, data: "" });
  const [teste, setTeste] = useState<Manutencao>({ realizada: false, data: "" });
  const [foto, setFoto] = useState<Blob | null>(null);
  const [preparandoFoto, setPreparandoFoto] = useState(false);
  const [erroGeral, setErroGeral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);
  const [registrada, setRegistrada] = useState<InspecaoRegistrada | null>(null);
  const [salvaNoAparelho, setSalvaNoAparelho] = useState(false);
  const [semConexao, setSemConexao] = useState<NovaPendente | null>(null);
  const resumoErro = useRef<HTMLParagraphElement>(null);

  // Online, cada abertura do formulário atualiza a cópia do checklist usada sem internet.
  useEffect(() => {
    if (!offline && contexto.checklist.length > 0) {
      guardarChecklist(contexto.checklist).catch(() => undefined);
    }
  }, [offline, contexto.checklist]);

  if (ids.length === 0) {
    return (
      <p className="aviso aviso-alerta" role="alert">
        O checklist não tem itens ativos, então a inspeção não pode ser registrada. Peça ao Gestor para cadastrar os
        itens.
      </p>
    );
  }

  if (salvaNoAparelho) {
    return (
      <section className={`cartao ${estilos.sucesso}`} aria-labelledby="inspecao-salva">
        <p id="inspecao-salva" role="status" className="aviso aviso-sucesso">
          Inspeção do extintor {contexto.cod_extintor} salva neste aparelho.
        </p>
        <p className="aviso aviso-alerta">
          Ela será enviada quando houver internet. Fique online em até 24 horas: depois disso, as inspeções pendentes
          são apagadas do aparelho.
        </p>
        {offline ? (
          <button type="button" className="botao botao-primario botao-bloco" onClick={offline.aoProximo}>
            Inspecionar próximo extintor
          </button>
        ) : (
          <Link href="/inspecoes/escanear" className="botao botao-primario botao-bloco">
            Escanear próximo extintor
          </Link>
        )}
        <Link href="/inspecoes/pendentes" className="botao botao-secundario botao-bloco">
          Ver pendentes de sincronização
        </Link>
      </section>
    );
  }

  if (registrada) {
    return (
      <section className={`cartao ${estilos.sucesso}`} aria-labelledby="inspecao-registrada">
        <p id="inspecao-registrada" role="status" className="aviso aviso-sucesso">
          Inspeção do extintor {contexto.cod_extintor} registrada.
        </p>
        <p className={estilos.resultado}>
          Resultado: <SeloStatusInspecao status={registrada.status_geral} />
        </p>
        <Link href="/inspecoes/escanear" className="botao botao-primario botao-bloco">
          Escanear próximo extintor
        </Link>
      </section>
    );
  }

  function responder(id: string, status: StatusItem) {
    setRespostas((atuais) => ({ ...atuais, [id]: { status, observacao: atuais[id]?.observacao ?? "" } }));
    setFaltando((atuais) => atuais.filter((f) => f !== id));
  }

  function anotar(id: string, observacao: string) {
    setRespostas((atuais) => ({ ...atuais, [id]: { status: atuais[id]?.status ?? null, observacao } }));
  }

  function marcarRestantesConforme() {
    setRespostas((atuais) => {
      const novas = { ...atuais };
      for (const id of itensSemResposta(ids, atuais)) {
        novas[id] = { status: "conforme", observacao: atuais[id]?.observacao ?? "" };
      }
      return novas;
    });
    setFaltando([]);
  }

  async function registrar(evento: React.FormEvent) {
    evento.preventDefault();
    setErroGeral(null);
    const semResposta = itensSemResposta(ids, respostas);
    const dataFaltando = (recarga.realizada && !recarga.data) || (teste.realizada && !teste.data);
    if (semResposta.length > 0 || dataFaltando) {
      setFaltando(semResposta);
      setErroGeral(
        semResposta.length > 0
          ? `Falta responder ${semResposta.length === 1 ? "1 item" : `${semResposta.length} itens`} do checklist.`
          : "Informe a data da recarga ou do teste hidrostático marcado.",
      );
      resumoErro.current?.focus();
      return;
    }

    const comum = {
      data_inspecao: agoraComFuso(),
      observacao_geral: observacaoGeral.trim() || null,
      recarga_realizada_em: recarga.realizada ? recarga.data : null,
      teste_hidrostatico_realizado_em: teste.realizada ? teste.data : null,
      itens: ids.map((id) => ({
        item_checklist_id: id,
        status: respostas[id].status!,
        observacao: respostas[id].observacao.trim() || null,
      })),
    };
    const { itens, ...resto } = comum;

    if (offline) {
      await salvarNoAparelho({
        ...resto,
        identificador_extintor: offline.identificador,
        origem_identificador: offline.origem,
        respostas: itens,
        foto_anexo: foto,
      });
      return;
    }

    const corpo = new FormData();
    corpo.append("dados", new Blob([JSON.stringify({ extintor_id: contexto.id_extintor, ...comum })], { type: "application/json" }));
    if (foto) {
      corpo.append("foto", foto, "foto.jpg");
    }

    setEnviando(true);
    try {
      setRegistrada(await chamarApi<InspecaoRegistrada>("inspecoes", { method: "POST", body: corpo }));
    } catch (erro) {
      if (erro instanceof ErroApi && erro.codigo === "SEM_CONEXAO") {
        // A internet caiu no envio: oferece guardar na fila offline (o QR já identificou o extintor).
        setSemConexao({
          ...resto,
          identificador_extintor: contexto.id_extintor,
          origem_identificador: "qr_id",
          respostas: itens,
          foto_anexo: foto,
        });
      }
      setErroGeral(mensagemDeErro(erro));
      resumoErro.current?.focus();
    } finally {
      setEnviando(false);
    }
  }

  async function salvarNoAparelho(pendente: NovaPendente) {
    setEnviando(true);
    try {
      await salvarPendente(pendente);
      setSalvaNoAparelho(true);
    } catch {
      setErroGeral("Não foi possível salvar a inspeção neste aparelho. Verifique o espaço de armazenamento.");
      resumoErro.current?.focus();
    } finally {
      setEnviando(false);
    }
  }

  const respondidos = ids.length - itensSemResposta(ids, respostas).length;

  return (
    <form className={estilos.formulario} onSubmit={registrar} noValidate>
      <p ref={resumoErro} tabIndex={-1} className={erroGeral ? "aviso aviso-erro" : "visualmente-oculto"} role="alert">
        {erroGeral}
      </p>
      {semConexao && (
        <button type="button" className="botao botao-secundario" onClick={() => salvarNoAparelho(semConexao)}>
          Salvar no aparelho e enviar depois
        </button>
      )}

      <section className="cartao" aria-labelledby="titulo-checklist">
        <div className={estilos.cabecalhoChecklist}>
          <h2 id="titulo-checklist" className={estilos.subtitulo}>
            Checklist
          </h2>
          <span className="texto-auxiliar" aria-live="polite">
            {respondidos} de {ids.length} respondidos
          </span>
        </div>
        {respondidos < ids.length && (
          <button type="button" className={`botao botao-secundario ${estilos.todos}`} onClick={marcarRestantesConforme}>
            Marcar restantes como conforme
          </button>
        )}

        <ol className={estilos.itens}>
          {contexto.checklist.map((item, indice) => {
            const id = item.id_item_checklist;
            const resposta = respostas[id];
            const semResposta = faltando.includes(id);
            const mostrarObservacao = comObservacao.has(id) || resposta?.status === "nao_conforme";
            return (
              <li key={id} className={estilos.item}>
                <fieldset
                  className={estilos.grupo}
                  aria-invalid={semResposta || undefined}
                  aria-describedby={semResposta ? `erro-${id}` : undefined}
                >
                  <legend className={estilos.pergunta}>
                    <span className={estilos.numero}>{indice + 1}.</span> {item.descricao}
                  </legend>
                  <div className={estilos.opcoes}>
                    {STATUS.map((status) => (
                      <label key={status} className={`${estilos.opcao} ${estilos[status]}`}>
                        <input
                          type="radio"
                          name={`item-${id}`}
                          value={status}
                          checked={resposta?.status === status}
                          onChange={() => responder(id, status)}
                        />
                        <span>{NOME_STATUS_ITEM[status]}</span>
                      </label>
                    ))}
                  </div>
                  {semResposta && (
                    <span id={`erro-${id}`} className="erro-campo">
                      {SEM_RESPOSTA}
                    </span>
                  )}
                </fieldset>
                {mostrarObservacao ? (
                  <div className="campo">
                    <label htmlFor={`obs-${id}`}>
                      Observação <span className={estilos.opcional}>(opcional)</span>
                    </label>
                    <textarea
                      id={`obs-${id}`}
                      rows={2}
                      maxLength={2000}
                      value={resposta?.observacao ?? ""}
                      onChange={(e) => anotar(id, e.target.value)}
                    />
                  </div>
                ) : (
                  <button
                    type="button"
                    className={estilos.adicionarObservacao}
                    onClick={() => setComObservacao((atuais) => new Set(atuais).add(id))}
                  >
                    Adicionar observação
                  </button>
                )}
              </li>
            );
          })}
        </ol>
      </section>

      <section className={`cartao ${estilos.final}`} aria-labelledby="titulo-final">
        <h2 id="titulo-final" className={estilos.subtitulo}>
          Finalizar
        </h2>

        <div className="campo">
          <label htmlFor="observacao-geral">
            Observação geral <span className={estilos.opcional}>(opcional)</span>
          </label>
          <textarea
            id="observacao-geral"
            rows={3}
            maxLength={2000}
            value={observacaoGeral}
            onChange={(e) => setObservacaoGeral(e.target.value)}
          />
        </div>

        {campoManutencao("recarga", "Recarga realizada", recarga, setRecarga)}
        {campoManutencao("teste", "Teste hidrostático realizado", teste, setTeste)}

        <CampoFoto aoMudar={setFoto} aoPreparar={setPreparandoFoto} />
      </section>

      <button type="submit" className={`botao botao-primario ${estilos.registrar}`} disabled={enviando || preparandoFoto}>
        {enviando ? "Registrando..." : offline ? "Salvar inspeção no aparelho" : "Registrar inspeção"}
      </button>
    </form>
  );
}

function campoManutencao(
  nome: string,
  rotulo: string,
  valor: Manutencao,
  alterar: (valor: Manutencao) => void,
) {
  return (
    <div className={estilos.manutencao}>
      <label className={estilos.marcar}>
        <input
          type="checkbox"
          checked={valor.realizada}
          onChange={(e) => alterar({ realizada: e.target.checked, data: valor.data || hojeLocal() })}
        />
        {rotulo}
      </label>
      {valor.realizada && (
        <div className="campo">
          <label htmlFor={`data-${nome}`}>Data</label>
          <input
            id={`data-${nome}`}
            type="date"
            max={hojeLocal()}
            value={valor.data}
            onChange={(e) => alterar({ ...valor, data: e.target.value })}
          />
        </div>
      )}
    </div>
  );
}

function mensagemDeErro(erro: unknown): string {
  if (!(erro instanceof ErroApi)) {
    return "Algo deu errado. Tente novamente.";
  }
  if (erro.status === 404) {
    return MENSAGEM_NAO_ENCONTRADO;
  }
  if (erro.codigo === "SEM_CONEXAO") {
    return "Sem internet no momento. Você pode salvar a inspeção no aparelho e ela será enviada depois.";
  }
  if (erro.codigo === "CHECKLIST_INCOMPLETO" || (erro.codigo === "DADOS_INVALIDOS" && erro.detalhes.some((d) => d.campo?.startsWith("itens")))) {
    return "O checklist mudou desde que você abriu o formulário. Recarregue a página e responda de novo.";
  }
  return erro.message;
}

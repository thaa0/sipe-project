"use client";

import { useState } from "react";

import { chamarApi, enviarJson, ErroApi } from "@/lib/cliente/api";
import type { ItemChecklist } from "@/lib/cliente/modelos";

import { DialogoConfirmacao } from "../DialogoConfirmacao";
import { IconeDescer, IconeEditar, IconeMais, IconeSubir } from "../Icones";
import { TituloPagina } from "../TituloPagina";
import { FormularioItem } from "./FormularioItem";
import estilos from "./GerenciadorChecklist.module.css";

type Aviso = { tipo: "sucesso" | "erro"; texto: string } | null;

/**
 * Checklist de inspeção (SIPE-10): criar, editar, reordenar (subir/descer e salvar), desativar e reativar.
 */
export function GerenciadorChecklist({ iniciais }: { iniciais: ItemChecklist[] }) {
  const [itens, setItens] = useState(iniciais);
  const [ordemLocal, setOrdemLocal] = useState<ItemChecklist[] | null>(null);
  const [criando, setCriando] = useState(false);
  const [editando, setEditando] = useState<string | null>(null);
  const [aDesativar, setADesativar] = useState<ItemChecklist | null>(null);
  const [aviso, setAviso] = useState<Aviso>(null);
  const [ocupado, setOcupado] = useState(false);

  const ativos = ordemLocal ?? itens.filter((item) => item.ativo);
  const inativos = itens.filter((item) => !item.ativo);
  const reordenando = ordemLocal !== null;

  async function recarregar() {
    setItens(await chamarApi<ItemChecklist[]>("checklist/itens?somente_ativos=false"));
  }

  async function executar(acao: () => Promise<unknown>, sucesso: string): Promise<string | null> {
    setOcupado(true);
    setAviso(null);
    try {
      await acao();
      await recarregar();
      setAviso({ tipo: "sucesso", texto: sucesso });
      return null;
    } catch (e) {
      const mensagem = e instanceof ErroApi ? e.message : "Não foi possível concluir. Tente novamente.";
      setAviso({ tipo: "erro", texto: mensagem });
      return mensagem;
    } finally {
      setOcupado(false);
    }
  }

  function mover(indice: number, deslocamento: -1 | 1) {
    const nova = [...ativos];
    const destino = indice + deslocamento;
    [nova[indice], nova[destino]] = [nova[destino], nova[indice]];
    setOrdemLocal(nova);
    setAviso(null);
  }

  async function salvarOrdem() {
    const ids = ativos.map((item) => item.id_item_checklist);
    const erro = await executar(() => enviarJson("checklist/itens/ordem", "PUT", { ids_em_ordem: ids }), "Nova ordem salva.");
    if (!erro) setOrdemLocal(null);
  }

  return (
    <>
      <TituloPagina
        titulo="Checklist de inspeção"
        descricao="Itens verificados em toda inspeção, na ordem em que aparecem para o Inspetor. Vale para todos os tipos de extintor."
        acao={
          !criando && (
            <button type="button" className="botao botao-primario" onClick={() => setCriando(true)} disabled={reordenando}>
              <IconeMais width={20} height={20} />
              <span>Novo item</span>
            </button>
          )
        }
      />

      {aviso && (
        <p role={aviso.tipo === "erro" ? "alert" : "status"} className={`aviso aviso-${aviso.tipo}`}>
          {aviso.texto}
        </p>
      )}

      {criando && (
        <div className={`cartao ${estilos.novo}`}>
          <FormularioItem
            id="novo-item"
            rotulo="Novo item"
            textoSalvar="Adicionar"
            aoCancelar={() => setCriando(false)}
            aoSalvar={async (descricao) => {
              const erro = await executar(
                () => enviarJson("checklist/itens", "POST", { descricao }),
                "Item adicionado ao fim da lista.",
              );
              if (!erro) setCriando(false);
              return erro;
            }}
          />
        </div>
      )}

      {reordenando && (
        <div className={estilos.barraOrdem} role="region" aria-label="Ordem alterada">
          <span>Ordem alterada</span>
          <div>
            <button type="button" className="botao botao-secundario" onClick={() => setOrdemLocal(null)} disabled={ocupado}>
              Desfazer
            </button>
            <button type="button" className="botao botao-primario" onClick={salvarOrdem} disabled={ocupado}>
              Salvar ordem
            </button>
          </div>
        </div>
      )}

      {ativos.length === 0 ? (
        <p className={`cartao ${estilos.vazio}`}>
          Nenhum item ativo. Crie o primeiro item do checklist para que ele apareça nas inspeções.
        </p>
      ) : (
        <ol className={estilos.lista} aria-label="Itens ativos">
          {ativos.map((item, indice) => (
            <li key={item.id_item_checklist} className={`cartao ${estilos.item}`}>
              <span className={estilos.numero} aria-hidden="true">
                {indice + 1}
              </span>
              {editando === item.id_item_checklist ? (
                <div className={estilos.edicao}>
                  <FormularioItem
                    id={`editar-${item.id_item_checklist}`}
                    rotulo="Descrição do item"
                    inicial={item.descricao}
                    textoSalvar="Salvar"
                    aoCancelar={() => setEditando(null)}
                    aoSalvar={async (descricao) => {
                      const erro = await executar(
                        () => enviarJson(`checklist/itens/${item.id_item_checklist}`, "PUT", { descricao }),
                        "Item atualizado.",
                      );
                      if (!erro) setEditando(null);
                      return erro;
                    }}
                  />
                </div>
              ) : (
                <>
                  <span className={estilos.descricao}>{item.descricao}</span>
                  <div className={estilos.acoes}>
                    <button
                      type="button"
                      className={estilos.icone}
                      aria-label={`Subir “${item.descricao}”`}
                      disabled={indice === 0 || ocupado}
                      onClick={() => mover(indice, -1)}
                    >
                      <IconeSubir />
                    </button>
                    <button
                      type="button"
                      className={estilos.icone}
                      aria-label={`Descer “${item.descricao}”`}
                      disabled={indice === ativos.length - 1 || ocupado}
                      onClick={() => mover(indice, 1)}
                    >
                      <IconeDescer />
                    </button>
                    <button
                      type="button"
                      className={estilos.icone}
                      aria-label={`Editar “${item.descricao}”`}
                      disabled={reordenando || ocupado}
                      onClick={() => setEditando(item.id_item_checklist)}
                    >
                      <IconeEditar />
                    </button>
                    <button
                      type="button"
                      className={estilos.texto}
                      disabled={reordenando || ocupado}
                      onClick={() => setADesativar(item)}
                    >
                      Desativar
                    </button>
                  </div>
                </>
              )}
            </li>
          ))}
        </ol>
      )}

      {inativos.length > 0 && (
        <section className={estilos.inativos} aria-labelledby="titulo-inativos">
          <h2 id="titulo-inativos">Itens inativos</h2>
          <p>Não aparecem nas novas inspeções. As inspeções já registradas guardam o texto da época.</p>
          <ul className={estilos.lista} aria-label="Itens inativos">
            {inativos.map((item) => (
              <li key={item.id_item_checklist} className={`cartao ${estilos.item} ${estilos.itemInativo}`}>
                <span className={estilos.descricao}>{item.descricao}</span>
                <div className={estilos.acoes}>
                  <button
                    type="button"
                    className={estilos.texto}
                    disabled={reordenando || ocupado}
                    onClick={() =>
                      executar(
                        () => enviarJson(`checklist/itens/${item.id_item_checklist}/ativo`, "PATCH", { ativo: true }),
                        "Item reativado no fim da lista.",
                      )
                    }
                  >
                    Reativar
                  </button>
                </div>
              </li>
            ))}
          </ul>
        </section>
      )}

      <DialogoConfirmacao
        aberto={aDesativar !== null}
        titulo="Desativar este item?"
        mensagem={`“${aDesativar?.descricao ?? ""}” deixa de aparecer nas novas inspeções. As inspeções já registradas não mudam e você pode reativá-lo depois.`}
        textoConfirmar="Desativar"
        aoCancelar={() => setADesativar(null)}
        aoConfirmar={() => {
          const item = aDesativar!;
          setADesativar(null);
          void executar(
            () => enviarJson(`checklist/itens/${item.id_item_checklist}/ativo`, "PATCH", { ativo: false }),
            "Item desativado.",
          );
        }}
      />
    </>
  );
}

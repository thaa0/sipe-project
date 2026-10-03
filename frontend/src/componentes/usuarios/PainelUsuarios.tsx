"use client";

import { useState } from "react";

import { chamarApi, enviarJson, ErroApi } from "@/lib/cliente/api";
import type { Usuario } from "@/lib/cliente/modelos";

import { IconeMais } from "../Icones";
import { TituloPagina } from "../TituloPagina";
import { DialogoConfirmacao } from "../DialogoConfirmacao";
import { FormularioUsuario } from "./FormularioUsuario";
import { ListaUsuarios } from "./ListaUsuarios";
import { TEXTOS, type Recurso } from "./textos";

type Props = { recurso: Recurso; iniciais: Usuario[]; idUsuarioLogado: string };

/**
 * Lista + cadastro + ativação (SIPE-05, 06 e 07). Serve para Gestores (Admin) e Inspetores (Gestor).
 */
export function PainelUsuarios({ recurso, iniciais, idUsuarioLogado }: Props) {
  const textos = TEXTOS[recurso];
  const [usuarios, setUsuarios] = useState(iniciais);
  const [formularioAberto, setFormularioAberto] = useState(false);
  const [aviso, setAviso] = useState<{ tipo: "sucesso" | "erro"; texto: string } | null>(null);
  const [aDesativar, setADesativar] = useState<Usuario | null>(null);
  const [alterando, setAlterando] = useState<string | null>(null);

  async function recarregar() {
    setUsuarios(await chamarApi<Usuario[]>(recurso));
  }

  async function aoCadastrar(novo: Usuario) {
    setFormularioAberto(false);
    setAviso({ tipo: "sucesso", texto: `Cadastro concluído: ${novo.nome}.` });
    await recarregar();
  }

  async function alterarSituacao(usuario: Usuario, ativo: boolean) {
    setAlterando(usuario.id_usuario);
    setAviso(null);
    try {
      await enviarJson<Usuario>(`${recurso}/${usuario.id_usuario}/ativo`, "PATCH", { ativo });
      setAviso({ tipo: "sucesso", texto: `${usuario.nome}: situação alterada para ${ativo ? "Ativo" : "Inativo"}.` });
      await recarregar();
    } catch (e) {
      setAviso({ tipo: "erro", texto: e instanceof ErroApi ? e.message : "Não foi possível alterar." });
    } finally {
      setAlterando(null);
    }
  }

  function aoAlternar(usuario: Usuario) {
    if (usuario.ativo) {
      setADesativar(usuario);
    } else {
      void alterarSituacao(usuario, true);
    }
  }

  return (
    <>
      <TituloPagina
        titulo={textos.titulo}
        descricao={textos.descricao}
        acao={
          !formularioAberto && (
            <button type="button" className="botao botao-primario" onClick={() => setFormularioAberto(true)}>
              <IconeMais width={20} height={20} />
              <span>Novo {textos.singular}</span>
            </button>
          )
        }
      />

      {aviso && (
        <p role={aviso.tipo === "erro" ? "alert" : "status"} className={`aviso aviso-${aviso.tipo}`}>
          {aviso.texto}
        </p>
      )}

      {formularioAberto && (
        <FormularioUsuario
          recurso={recurso}
          titulo={`Novo ${textos.singular}`}
          aoCadastrar={aoCadastrar}
          aoCancelar={() => setFormularioAberto(false)}
        />
      )}

      <ListaUsuarios
        usuarios={usuarios}
        idUsuarioLogado={idUsuarioLogado}
        alterando={alterando}
        textoVazio={textos.vazio}
        aoAlternar={aoAlternar}
      />

      <DialogoConfirmacao
        aberto={aDesativar !== null}
        titulo={`Desativar ${aDesativar?.nome ?? ""}?`}
        mensagem="A pessoa não conseguirá mais entrar no sistema. O histórico dela é mantido e você pode reativá-la depois."
        textoConfirmar="Desativar"
        aoConfirmar={() => {
          const usuario = aDesativar!;
          setADesativar(null);
          void alterarSituacao(usuario, false);
        }}
        aoCancelar={() => setADesativar(null)}
      />
    </>
  );
}

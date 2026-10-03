package com.demo.sipe.checklist.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.AcessoNegadoException;

/**
 * O Inspetor só lê itens ativos.
 */
public class ListagemChecklistNaoPermitidaException extends AcessoNegadoException {

    public ListagemChecklistNaoPermitidaException() {
        super("ACESSO_NEGADO", "Seu perfil só pode consultar os itens ativos do checklist.");
    }
}

package com.demo.sipe.inspecoes.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

/**
 * Não há itens ativos no checklist: a inspeção fica bloqueada até o Admin ou o Gestor cadastrar itens.
 */
public class ChecklistVazioException extends RegraNegocioException {

    public ChecklistVazioException() {
        super("CHECKLIST_VAZIO",
                "O checklist de inspeção não tem itens ativos. Peça ao Gestor para cadastrar os itens.");
    }
}

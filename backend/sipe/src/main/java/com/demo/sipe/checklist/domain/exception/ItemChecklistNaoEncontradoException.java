package com.demo.sipe.checklist.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RecursoNaoEncontradoException;

public class ItemChecklistNaoEncontradoException extends RecursoNaoEncontradoException {

    public ItemChecklistNaoEncontradoException() {
        super("ITEM_NAO_ENCONTRADO", "Item do checklist não encontrado.");
    }
}

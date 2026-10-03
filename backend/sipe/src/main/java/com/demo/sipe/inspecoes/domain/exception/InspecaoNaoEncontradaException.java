package com.demo.sipe.inspecoes.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RecursoNaoEncontradoException;

public class InspecaoNaoEncontradaException extends RecursoNaoEncontradoException {

    public InspecaoNaoEncontradaException() {
        super("INSPECAO_NAO_ENCONTRADA", "Inspeção não encontrada.");
    }
}

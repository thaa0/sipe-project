package com.demo.sipe.inspecoes.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RecursoNaoEncontradoException;

public class FotoInspecaoNaoEncontradaException extends RecursoNaoEncontradoException {

    public FotoInspecaoNaoEncontradaException() {
        super("FOTO_NAO_ENCONTRADA", "Esta inspeção não tem foto.");
    }
}

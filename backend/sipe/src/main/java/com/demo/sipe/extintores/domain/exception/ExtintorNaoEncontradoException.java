package com.demo.sipe.extintores.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RecursoNaoEncontradoException;

public class ExtintorNaoEncontradoException extends RecursoNaoEncontradoException {

    public ExtintorNaoEncontradoException() {
        super("EXTINTOR_NAO_ENCONTRADO", "Extintor não encontrado.");
    }
}

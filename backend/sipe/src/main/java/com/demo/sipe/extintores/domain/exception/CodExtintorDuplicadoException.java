package com.demo.sipe.extintores.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.ConflitoException;

public class CodExtintorDuplicadoException extends ConflitoException {

    public CodExtintorDuplicadoException() {
        super("COD_EXTINTOR_DUPLICADO", "Já existe um extintor com este código.");
    }
}

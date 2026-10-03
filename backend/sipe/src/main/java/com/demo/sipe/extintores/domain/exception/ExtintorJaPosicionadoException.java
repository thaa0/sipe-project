package com.demo.sipe.extintores.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.ConflitoException;

public class ExtintorJaPosicionadoException extends ConflitoException {

    public ExtintorJaPosicionadoException() {
        super("EXTINTOR_JA_POSICIONADO",
                "Este extintor já está marcado na planta. Para corrigir a posição, fale com o Gestor.");
    }
}

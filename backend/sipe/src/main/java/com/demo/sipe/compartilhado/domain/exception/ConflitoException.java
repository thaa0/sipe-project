package com.demo.sipe.compartilhado.domain.exception;

import java.util.List;

/**
 * Conflito com o estado atual (ex.: valor único já usado).
 */
public class ConflitoException extends DominioException {

    public ConflitoException(String codigo, String mensagem) {
        super(codigo, mensagem, List.of());
    }
}

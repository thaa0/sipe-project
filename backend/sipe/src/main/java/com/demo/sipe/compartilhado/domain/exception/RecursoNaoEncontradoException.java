package com.demo.sipe.compartilhado.domain.exception;

import java.util.List;

/**
 * Recurso inexistente (ou fora do escopo da operação).
 */
public class RecursoNaoEncontradoException extends DominioException {

    public RecursoNaoEncontradoException(String codigo, String mensagem) {
        super(codigo, mensagem, List.of());
    }
}

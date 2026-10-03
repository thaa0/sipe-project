package com.demo.sipe.compartilhado.domain.exception;

import java.util.List;

/**
 * Usuário autenticado sem direito de executar a operação.
 */
public class AcessoNegadoException extends DominioException {

    public AcessoNegadoException(String codigo, String mensagem) {
        super(codigo, mensagem, List.of());
    }
}

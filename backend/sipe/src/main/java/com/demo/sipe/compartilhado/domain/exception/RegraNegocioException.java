package com.demo.sipe.compartilhado.domain.exception;

import java.util.List;

/**
 * Violação de regra de negócio.
 */
public class RegraNegocioException extends DominioException {

    public RegraNegocioException(String codigo, String mensagem) {
        this(codigo, mensagem, List.of());
    }

    public RegraNegocioException(String codigo, String mensagem, List<DetalheErro> detalhes) {
        super(codigo, mensagem, detalhes);
    }
}

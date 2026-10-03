package com.demo.sipe.usuarios.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class OperacaoNaoPermitidaException extends RegraNegocioException {

    public OperacaoNaoPermitidaException(String mensagem) {
        super("OPERACAO_NAO_PERMITIDA", mensagem);
    }
}

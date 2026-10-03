package com.demo.sipe.checklist.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class OrdemInvalidaException extends RegraNegocioException {

    public OrdemInvalidaException(String mensagem) {
        super("ORDEM_INVALIDA", mensagem, List.of(new DetalheErro("ids_em_ordem", mensagem)));
    }
}

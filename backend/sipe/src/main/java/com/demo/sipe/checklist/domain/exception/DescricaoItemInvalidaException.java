package com.demo.sipe.checklist.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class DescricaoItemInvalidaException extends RegraNegocioException {

    public DescricaoItemInvalidaException(String mensagem) {
        super("DESCRICAO_INVALIDA", mensagem, List.of(new DetalheErro("descricao", mensagem)));
    }
}

package com.demo.sipe.configuracao.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class ConfiguracaoInvalidaException extends RegraNegocioException {

    public ConfiguracaoInvalidaException(String campo, String mensagem) {
        super("CONFIG_INVALIDA", mensagem, List.of(new DetalheErro(campo, mensagem)));
    }
}

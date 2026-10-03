package com.demo.sipe.configuracao.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class ConfiguracaoInvalidaException extends RegraNegocioException {

    public ConfiguracaoInvalidaException(String campo, String mensagem) {
        this(mensagem, List.of(new DetalheErro(campo, mensagem)));
    }

    public ConfiguracaoInvalidaException(String mensagem, List<DetalheErro> detalhes) {
        super("CONFIG_INVALIDA", mensagem, detalhes);
    }

    /** Campo presente no corpo, mas sem um número inteiro. */
    public static ConfiguracaoInvalidaException doCampo(String campo) {
        return new ConfiguracaoInvalidaException(campo, "Informe um número inteiro de dias (mínimo 1).");
    }
}

package com.demo.sipe.compartilhado.domain.exception;

import java.util.List;

/**
 * Um serviço externo necessário à operação falhou (ex.: SMTP). O cliente deve tentar de novo depois (HTTP 503).
 */
public class ServicoIndisponivelException extends DominioException {

    public ServicoIndisponivelException(String codigo, String mensagem) {
        super(codigo, mensagem, List.of());
    }
}

package com.demo.sipe.autenticacao.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.NaoAutenticadoException;

public class TokenInvalidoException extends NaoAutenticadoException {

    public TokenInvalidoException() {
        super("TOKEN_INVALIDO", "Sessão inválida. Faça login novamente.");
    }
}

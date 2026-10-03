package com.demo.sipe.autenticacao.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.NaoAutenticadoException;

public class TokenExpiradoException extends NaoAutenticadoException {

    public TokenExpiradoException() {
        super("TOKEN_EXPIRADO", "Sessão expirada.");
    }
}

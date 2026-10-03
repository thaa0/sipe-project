package com.demo.sipe.autenticacao;

import org.springframework.http.HttpStatus;

import com.demo.sipe.compartilhado.erro.ApiException;

public class TokenExpiradoException extends ApiException {

    public TokenExpiradoException() {
        super(HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRADO", "Sessão expirada.");
    }
}

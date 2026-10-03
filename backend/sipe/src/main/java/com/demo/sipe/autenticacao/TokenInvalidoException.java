package com.demo.sipe.autenticacao;

import org.springframework.http.HttpStatus;

import com.demo.sipe.compartilhado.erro.ApiException;

public class TokenInvalidoException extends ApiException {

    public TokenInvalidoException() {
        super(HttpStatus.UNAUTHORIZED, "TOKEN_INVALIDO", "Sessão inválida. Faça login novamente.");
    }
}

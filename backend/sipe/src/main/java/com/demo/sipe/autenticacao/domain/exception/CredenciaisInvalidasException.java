package com.demo.sipe.autenticacao.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.NaoAutenticadoException;

/**
 * Mensagem genérica de propósito: não revela se o e-mail existe, se a senha está errada ou se o usuário está inativo.
 */
public class CredenciaisInvalidasException extends NaoAutenticadoException {

    public CredenciaisInvalidasException() {
        super("CREDENCIAIS_INVALIDAS", "Credenciais inválidas.");
    }
}

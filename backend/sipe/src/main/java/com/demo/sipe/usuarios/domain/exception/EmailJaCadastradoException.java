package com.demo.sipe.usuarios.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.ConflitoException;

/**
 * O e-mail é único em toda a tabela de usuários, qualquer que seja o perfil.
 */
public class EmailJaCadastradoException extends ConflitoException {

    public EmailJaCadastradoException() {
        super("EMAIL_JA_CADASTRADO", "Já existe um usuário com este e-mail.");
    }
}

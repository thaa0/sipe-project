package com.demo.sipe.usuarios.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RecursoNaoEncontradoException;

/**
 * Usuário inexistente ou de outro perfil que não o da operação.
 */
public class UsuarioNaoEncontradoException extends RecursoNaoEncontradoException {

    public UsuarioNaoEncontradoException() {
        super("USUARIO_NAO_ENCONTRADO", "Usuário não encontrado.");
    }
}

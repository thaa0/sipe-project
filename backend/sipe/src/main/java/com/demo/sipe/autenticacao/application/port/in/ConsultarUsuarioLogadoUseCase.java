package com.demo.sipe.autenticacao.application.port.in;

import java.util.UUID;

import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;

public interface ConsultarUsuarioLogadoUseCase {

    /**
     * @throws com.demo.sipe.autenticacao.domain.exception.TokenInvalidoException se o usuário não existe ou está
     *         inativo
     */
    UsuarioAutenticavel consultar(UUID idUsuario);
}

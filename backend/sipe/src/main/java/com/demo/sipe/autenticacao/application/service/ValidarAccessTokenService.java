package com.demo.sipe.autenticacao.application.service;

import com.demo.sipe.autenticacao.application.port.in.ValidarAccessTokenUseCase;
import com.demo.sipe.autenticacao.application.port.out.TokenPort;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;

/**
 * Valida o access token sem consultar o banco (stateless).
 */
public class ValidarAccessTokenService implements ValidarAccessTokenUseCase {

    private final TokenPort tokens;

    public ValidarAccessTokenService(TokenPort tokens) {
        this.tokens = tokens;
    }

    @Override
    public UsuarioAutenticado validar(String accessToken) {
        return tokens.validarAccessToken(accessToken);
    }
}

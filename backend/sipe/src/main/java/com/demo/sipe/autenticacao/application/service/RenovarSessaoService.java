package com.demo.sipe.autenticacao.application.service;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.autenticacao.application.port.in.ConsultarUsuarioLogadoUseCase;
import com.demo.sipe.autenticacao.application.port.in.RenovarSessaoUseCase;
import com.demo.sipe.autenticacao.application.port.out.TokenPort;
import com.demo.sipe.autenticacao.domain.model.ParTokens;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;

/**
 * Renova a sessão relendo o usuário: quem foi desativado depois do login não renova.
 */
public class RenovarSessaoService implements RenovarSessaoUseCase {

    private final TokenPort tokens;
    private final ConsultarUsuarioLogadoUseCase consultarUsuarioLogado;

    public RenovarSessaoService(TokenPort tokens, ConsultarUsuarioLogadoUseCase consultarUsuarioLogado) {
        this.tokens = tokens;
        this.consultarUsuarioLogado = consultarUsuarioLogado;
    }

    @Override
    @Transactional(readOnly = true)
    public ParTokens renovar(String refreshToken) {
        UsuarioAutenticavel usuario = consultarUsuarioLogado.consultar(tokens.validarRefreshToken(refreshToken));
        return new ParTokens(tokens.gerarAccessToken(usuario), tokens.gerarRefreshToken(usuario));
    }
}

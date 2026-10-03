package com.demo.sipe.autenticacao.adapter.in.web;

import java.util.UUID;

import com.demo.sipe.autenticacao.domain.model.Sessao;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;

record LoginResposta(String accessToken, String refreshToken, UsuarioResumo usuario) {

    record UsuarioResumo(UUID idUsuario, String nome, String perfil) {

        static UsuarioResumo de(UsuarioAutenticavel usuario) {
            return new UsuarioResumo(usuario.idUsuario(), usuario.nome(), usuario.perfil().getCodigo());
        }
    }

    static LoginResposta de(Sessao sessao) {
        return new LoginResposta(sessao.tokens().accessToken(), sessao.tokens().refreshToken(),
                UsuarioResumo.de(sessao.usuario()));
    }
}

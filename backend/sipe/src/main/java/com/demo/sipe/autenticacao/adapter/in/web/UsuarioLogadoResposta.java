package com.demo.sipe.autenticacao.adapter.in.web;

import java.util.UUID;

import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;

record UsuarioLogadoResposta(UUID idUsuario, String nome, String email, String perfil) {

    static UsuarioLogadoResposta de(UsuarioAutenticavel usuario) {
        return new UsuarioLogadoResposta(usuario.idUsuario(), usuario.nome(), usuario.email(),
                usuario.perfil().getCodigo());
    }
}

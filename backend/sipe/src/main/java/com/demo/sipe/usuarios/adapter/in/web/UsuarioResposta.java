package com.demo.sipe.usuarios.adapter.in.web;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.demo.sipe.usuarios.domain.model.Usuario;

/**
 * Dados públicos de um usuário: nunca inclui a senha nem o hash.
 */
record UsuarioResposta(UUID idUsuario, String nome, String email, String perfil, boolean ativo,
        OffsetDateTime criadoEm) {

    static UsuarioResposta de(Usuario usuario) {
        return new UsuarioResposta(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getPerfil().getCodigo(), usuario.isAtivo(), usuario.getCriadoEm());
    }
}

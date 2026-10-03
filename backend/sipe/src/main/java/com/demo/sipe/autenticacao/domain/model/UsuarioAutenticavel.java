package com.demo.sipe.autenticacao.domain.model;

import java.util.UUID;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;

/**
 * Visão do usuário de que a autenticação precisa (inclui o hash para conferir a senha).
 */
public record UsuarioAutenticavel(UUID idUsuario, String nome, String email, String senhaHash, Perfil perfil,
        boolean ativo) {
}

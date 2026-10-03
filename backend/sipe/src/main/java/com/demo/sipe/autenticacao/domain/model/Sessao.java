package com.demo.sipe.autenticacao.domain.model;

/**
 * Resultado de um login: os tokens e o usuário que entrou.
 */
public record Sessao(ParTokens tokens, UsuarioAutenticavel usuario) {
}

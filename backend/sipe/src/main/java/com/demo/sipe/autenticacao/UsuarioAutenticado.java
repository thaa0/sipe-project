package com.demo.sipe.autenticacao;

import java.util.UUID;

import com.demo.sipe.usuarios.Perfil;

/**
 * Principal da requisição autenticada, extraído do access token.
 */
public record UsuarioAutenticado(UUID idUsuario, Perfil perfil) {
}

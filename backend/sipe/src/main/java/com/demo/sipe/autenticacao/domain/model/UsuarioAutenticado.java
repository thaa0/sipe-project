package com.demo.sipe.autenticacao.domain.model;

import java.util.UUID;

import com.demo.sipe.usuarios.domain.model.Perfil;

/**
 * Identidade comprovada por um access token válido.
 */
public record UsuarioAutenticado(UUID idUsuario, Perfil perfil) {
}

package com.demo.sipe.compartilhado.domain.acesso;

import java.util.UUID;

/**
 * Identidade comprovada por um access token válido.
 */
public record UsuarioAutenticado(UUID idUsuario, Perfil perfil) {
}

package com.demo.sipe.usuarios.application.port.in;

import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.usuarios.domain.model.Usuario;

/**
 * Consulta de usuários, usada por outros módulos (ex.: autenticação).
 */
public interface ConsultarUsuarioUseCase {

    Optional<Usuario> buscarPorEmail(String email);

    Optional<Usuario> buscarPorId(UUID idUsuario);
}

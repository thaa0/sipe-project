package com.demo.sipe.usuarios.application.port.in;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

/**
 * Consulta de usuários, usada por outros módulos (ex.: autenticação).
 */
public interface ConsultarUsuarioUseCase {

    Optional<Usuario> buscarPorEmail(String email);

    Optional<Usuario> buscarPorId(UUID idUsuario);

    /** Usuários ativos do perfil (ex.: Gestores que recebem os avisos por e-mail). */
    List<Usuario> ativosDoPerfil(Perfil perfil);
}

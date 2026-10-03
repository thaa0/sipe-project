package com.demo.sipe.usuarios.application.port.out;

import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.usuarios.domain.model.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

public interface UsuarioRepositoryPort {

    Usuario salvar(Usuario usuario);

    Optional<Usuario> buscarPorEmail(String email);

    Optional<Usuario> buscarPorId(UUID idUsuario);

    boolean existePorPerfil(Perfil perfil);

    long contarPorPerfil(Perfil perfil);
}

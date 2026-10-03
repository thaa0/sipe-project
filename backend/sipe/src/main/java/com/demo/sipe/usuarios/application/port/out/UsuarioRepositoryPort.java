package com.demo.sipe.usuarios.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

public interface UsuarioRepositoryPort {

    /**
     * @throws com.demo.sipe.usuarios.domain.exception.EmailJaCadastradoException se o e-mail já estiver em uso
     */
    Usuario salvar(Usuario usuario);

    boolean existePorEmail(String email);

    List<Usuario> listarPorPerfil(Perfil perfil);

    Optional<Usuario> buscarPorEmail(String email);

    Optional<Usuario> buscarPorId(UUID idUsuario);

    boolean existePorPerfil(Perfil perfil);

    long contarPorPerfil(Perfil perfil);
}

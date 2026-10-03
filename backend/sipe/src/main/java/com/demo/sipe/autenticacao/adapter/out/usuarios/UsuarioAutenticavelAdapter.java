package com.demo.sipe.autenticacao.adapter.out.usuarios;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.autenticacao.application.port.out.UsuarioAutenticavelPort;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;
import com.demo.sipe.usuarios.application.port.in.ConsultarUsuarioUseCase;
import com.demo.sipe.usuarios.domain.model.Usuario;

/**
 * Liga a autenticação ao módulo de usuários pelo port de entrada dele.
 */
@Component
class UsuarioAutenticavelAdapter implements UsuarioAutenticavelPort {

    private final ConsultarUsuarioUseCase consultarUsuario;

    UsuarioAutenticavelAdapter(ConsultarUsuarioUseCase consultarUsuario) {
        this.consultarUsuario = consultarUsuario;
    }

    @Override
    public Optional<UsuarioAutenticavel> buscarPorEmail(String email) {
        return consultarUsuario.buscarPorEmail(email).map(UsuarioAutenticavelAdapter::converter);
    }

    @Override
    public Optional<UsuarioAutenticavel> buscarPorId(UUID idUsuario) {
        return consultarUsuario.buscarPorId(idUsuario).map(UsuarioAutenticavelAdapter::converter);
    }

    private static UsuarioAutenticavel converter(Usuario usuario) {
        return new UsuarioAutenticavel(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getSenhaHash(),
                usuario.getPerfil(), usuario.isAtivo());
    }
}

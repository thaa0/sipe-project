package com.demo.sipe.usuarios.application.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.application.port.in.ConsultarUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.domain.model.Usuario;

public class ConsultarUsuarioService implements ConsultarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;

    public ConsultarUsuarioService(UsuarioRepositoryPort usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.buscarPorEmail(Usuario.normalizarEmail(email));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(UUID idUsuario) {
        return usuarioRepository.buscarPorId(idUsuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> ativosDoPerfil(Perfil perfil) {
        return usuarioRepository.listarPorPerfil(perfil).stream().filter(Usuario::isAtivo).toList();
    }
}

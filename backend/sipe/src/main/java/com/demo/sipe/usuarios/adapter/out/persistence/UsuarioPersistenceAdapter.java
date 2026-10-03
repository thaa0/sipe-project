package com.demo.sipe.usuarios.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.domain.model.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

@Component
class UsuarioPersistenceAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository jpaRepository;

    UsuarioPersistenceAdapter(UsuarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        return jpaRepository.save(UsuarioJpaEntity.de(usuario)).paraDominio();
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return jpaRepository.findByEmail(email).map(UsuarioJpaEntity::paraDominio);
    }

    @Override
    public Optional<Usuario> buscarPorId(UUID idUsuario) {
        return jpaRepository.findById(idUsuario).map(UsuarioJpaEntity::paraDominio);
    }

    @Override
    public boolean existePorPerfil(Perfil perfil) {
        return jpaRepository.existsByPerfil(perfil);
    }

    @Override
    public long contarPorPerfil(Perfil perfil) {
        return jpaRepository.countByPerfil(perfil);
    }
}

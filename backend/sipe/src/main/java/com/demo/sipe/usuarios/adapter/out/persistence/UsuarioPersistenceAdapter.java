package com.demo.sipe.usuarios.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.domain.exception.EmailJaCadastradoException;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

@Component
class UsuarioPersistenceAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository jpaRepository;

    UsuarioPersistenceAdapter(UsuarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    private static final String RESTRICAO_EMAIL_UNICO = "uq_usuario_email";

    @Override
    public Usuario salvar(Usuario usuario) {
        try {
            return jpaRepository.saveAndFlush(UsuarioJpaEntity.de(usuario)).paraDominio();
        } catch (DataIntegrityViolationException e) {
            // Corrida entre a verificação prévia e a gravação: a restrição única do banco é a garantia final.
            if (e.getMostSpecificCause().getMessage().contains(RESTRICAO_EMAIL_UNICO)) {
                throw new EmailJaCadastradoException();
            }
            throw e;
        }
    }

    @Override
    public boolean existePorEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public List<Usuario> listarPorPerfil(Perfil perfil) {
        return jpaRepository.findByPerfilOrderByNomeAsc(perfil).stream().map(UsuarioJpaEntity::paraDominio).toList();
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

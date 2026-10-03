package com.demo.sipe.usuarios.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;

interface UsuarioJpaRepository extends JpaRepository<UsuarioJpaEntity, UUID> {

    Optional<UsuarioJpaEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    List<UsuarioJpaEntity> findByPerfilOrderByNomeAsc(Perfil perfil);

    boolean existsByPerfil(Perfil perfil);

    long countByPerfil(Perfil perfil);
}

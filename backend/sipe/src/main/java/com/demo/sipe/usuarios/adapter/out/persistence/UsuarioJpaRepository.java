package com.demo.sipe.usuarios.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.sipe.usuarios.domain.model.Perfil;

interface UsuarioJpaRepository extends JpaRepository<UsuarioJpaEntity, UUID> {

    Optional<UsuarioJpaEntity> findByEmail(String email);

    boolean existsByPerfil(Perfil perfil);

    long countByPerfil(Perfil perfil);
}

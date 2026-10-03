package com.demo.sipe.usuarios;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    boolean existsByPerfil(Perfil perfil);

    long countByPerfil(Perfil perfil);
}

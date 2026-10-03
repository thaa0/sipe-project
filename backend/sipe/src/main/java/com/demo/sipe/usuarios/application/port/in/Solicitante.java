package com.demo.sipe.usuarios.application.port.in;

import java.util.UUID;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;

/**
 * Quem está pedindo a operação (o usuário autenticado).
 */
public record Solicitante(UUID idUsuario, Perfil perfil) {
}

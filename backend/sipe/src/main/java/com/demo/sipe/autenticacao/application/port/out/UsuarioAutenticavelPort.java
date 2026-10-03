package com.demo.sipe.autenticacao.application.port.out;

import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;

public interface UsuarioAutenticavelPort {

    Optional<UsuarioAutenticavel> buscarPorEmail(String email);

    Optional<UsuarioAutenticavel> buscarPorId(UUID idUsuario);
}

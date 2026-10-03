package com.demo.sipe.autenticacao.application.service;

import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.autenticacao.application.port.in.ConsultarUsuarioLogadoUseCase;
import com.demo.sipe.autenticacao.application.port.out.UsuarioAutenticavelPort;
import com.demo.sipe.autenticacao.domain.exception.TokenInvalidoException;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;

public class ConsultarUsuarioLogadoService implements ConsultarUsuarioLogadoUseCase {

    private final UsuarioAutenticavelPort usuarios;

    public ConsultarUsuarioLogadoService(UsuarioAutenticavelPort usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioAutenticavel consultar(UUID idUsuario) {
        return usuarios.buscarPorId(idUsuario)
                .filter(UsuarioAutenticavel::ativo)
                .orElseThrow(TokenInvalidoException::new);
    }
}

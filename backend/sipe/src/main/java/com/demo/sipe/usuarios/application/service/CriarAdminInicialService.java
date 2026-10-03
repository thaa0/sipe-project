package com.demo.sipe.usuarios.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.usuarios.application.port.in.CriarAdminInicialUseCase;
import com.demo.sipe.usuarios.application.port.out.CodificadorSenhaPort;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

public class CriarAdminInicialService implements CriarAdminInicialUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final CodificadorSenhaPort codificadorSenha;
    private final Clock relogio;

    public CriarAdminInicialService(UsuarioRepositoryPort usuarioRepository, CodificadorSenhaPort codificadorSenha,
            Clock relogio) {
        this.usuarioRepository = usuarioRepository;
        this.codificadorSenha = codificadorSenha;
        this.relogio = relogio;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeAdmin() {
        return usuarioRepository.existePorPerfil(Perfil.ADMIN);
    }

    @Override
    @Transactional
    public Usuario criarAdminInicial(CriarAdminInicialComando comando) {
        Usuario admin = Usuario.novo(comando.nome(), comando.email(), codificadorSenha.codificar(comando.senha()),
                Perfil.ADMIN, OffsetDateTime.now(relogio));
        return usuarioRepository.salvar(admin);
    }
}

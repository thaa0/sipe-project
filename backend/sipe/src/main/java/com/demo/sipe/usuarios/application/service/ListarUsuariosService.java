package com.demo.sipe.usuarios.application.service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.usuarios.application.port.in.ListarUsuariosUseCase;
import com.demo.sipe.usuarios.application.port.in.Solicitante;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.domain.exception.GestaoDePerfilNaoPermitidaException;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

public class ListarUsuariosService implements ListarUsuariosUseCase {

    private final UsuarioRepositoryPort usuarioRepository;

    public ListarUsuariosService(UsuarioRepositoryPort usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar(Perfil perfil, Solicitante solicitante) {
        if (!solicitante.perfil().gerencia(perfil)) {
            throw new GestaoDePerfilNaoPermitidaException();
        }
        return usuarioRepository.listarPorPerfil(perfil);
    }
}

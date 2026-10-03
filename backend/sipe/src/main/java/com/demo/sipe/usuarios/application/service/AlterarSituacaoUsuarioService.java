package com.demo.sipe.usuarios.application.service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.usuarios.application.port.in.AlterarSituacaoUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.domain.exception.DadosUsuarioInvalidosException;
import com.demo.sipe.usuarios.domain.exception.GestaoDePerfilNaoPermitidaException;
import com.demo.sipe.usuarios.domain.exception.OperacaoNaoPermitidaException;
import com.demo.sipe.usuarios.domain.exception.UsuarioNaoEncontradoException;
import com.demo.sipe.usuarios.domain.model.Usuario;

public class AlterarSituacaoUsuarioService implements AlterarSituacaoUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;

    public AlterarSituacaoUsuarioService(UsuarioRepositoryPort usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public Usuario alterar(AlterarSituacaoComando comando) {
        if (comando.ativo() == null) {
            throw new DadosUsuarioInvalidosException(
                    List.of(new DetalheErro("ativo", "Informe se o usuário fica ativo (true) ou inativo (false).")));
        }
        if (!comando.solicitante().perfil().gerencia(comando.perfil())) {
            throw new GestaoDePerfilNaoPermitidaException();
        }
        if (comando.idUsuario().equals(comando.solicitante().idUsuario())) {
            throw new OperacaoNaoPermitidaException("Você não pode alterar a sua própria situação.");
        }
        Usuario usuario = usuarioRepository.buscarPorId(comando.idUsuario())
                .filter(u -> u.getPerfil() == comando.perfil())
                .orElseThrow(UsuarioNaoEncontradoException::new);
        if (usuario.isAtivo() == comando.ativo()) {
            return usuario;
        }
        return usuarioRepository.salvar(usuario.comSituacao(comando.ativo()));
    }
}

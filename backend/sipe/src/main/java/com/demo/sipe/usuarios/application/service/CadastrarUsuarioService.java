package com.demo.sipe.usuarios.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.usuarios.application.port.in.CadastrarUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.out.CodificadorSenhaPort;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.domain.exception.DadosUsuarioInvalidosException;
import com.demo.sipe.usuarios.domain.exception.EmailJaCadastradoException;
import com.demo.sipe.usuarios.domain.exception.GestaoDePerfilNaoPermitidaException;
import com.demo.sipe.usuarios.domain.model.RegrasCadastroUsuario;
import com.demo.sipe.usuarios.domain.model.Usuario;

/**
 * Serviço comum de cadastro (Gestor pelo Admin, Inspetor pelo Gestor).
 */
public class CadastrarUsuarioService implements CadastrarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final CodificadorSenhaPort codificadorSenha;
    private final RegrasCadastroUsuario regras;
    private final Clock relogio;

    public CadastrarUsuarioService(UsuarioRepositoryPort usuarioRepository, CodificadorSenhaPort codificadorSenha,
            RegrasCadastroUsuario regras, Clock relogio) {
        this.usuarioRepository = usuarioRepository;
        this.codificadorSenha = codificadorSenha;
        this.regras = regras;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public Usuario cadastrar(NovoUsuarioComando comando) {
        if (!comando.solicitante().perfil().gerencia(comando.perfil())) {
            throw new GestaoDePerfilNaoPermitidaException();
        }
        List<DetalheErro> problemas = regras.validar(comando.nome(), comando.email(), comando.senha());
        if (!problemas.isEmpty()) {
            throw new DadosUsuarioInvalidosException(problemas);
        }
        if (usuarioRepository.existePorEmail(Usuario.normalizarEmail(comando.email()))) {
            throw new EmailJaCadastradoException();
        }
        Usuario novo = Usuario.novo(comando.nome(), comando.email(), codificadorSenha.codificar(comando.senha()),
                comando.perfil(), OffsetDateTime.now(relogio));
        return usuarioRepository.salvar(novo);
    }
}

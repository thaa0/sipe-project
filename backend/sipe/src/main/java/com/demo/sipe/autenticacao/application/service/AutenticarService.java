package com.demo.sipe.autenticacao.application.service;

import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.autenticacao.application.port.in.AutenticarUseCase;
import com.demo.sipe.autenticacao.application.port.out.TokenPort;
import com.demo.sipe.autenticacao.application.port.out.UsuarioAutenticavelPort;
import com.demo.sipe.autenticacao.application.port.out.VerificadorSenhaPort;
import com.demo.sipe.autenticacao.domain.exception.CredenciaisInvalidasException;
import com.demo.sipe.autenticacao.domain.model.ParTokens;
import com.demo.sipe.autenticacao.domain.model.Sessao;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;

public class AutenticarService implements AutenticarUseCase {

    private final UsuarioAutenticavelPort usuarios;
    private final VerificadorSenhaPort verificadorSenha;
    private final TokenPort tokens;

    public AutenticarService(UsuarioAutenticavelPort usuarios, VerificadorSenhaPort verificadorSenha,
            TokenPort tokens) {
        this.usuarios = usuarios;
        this.verificadorSenha = verificadorSenha;
        this.tokens = tokens;
    }

    @Override
    @Transactional(readOnly = true)
    public Sessao autenticar(String email, String senha) {
        Optional<UsuarioAutenticavel> encontrado = usuarios.buscarPorEmail(email);
        boolean senhaConfere = verificadorSenha.confere(senha,
                encontrado.map(UsuarioAutenticavel::senhaHash).orElse(null));
        UsuarioAutenticavel usuario = encontrado
                .filter(u -> senhaConfere && u.ativo())
                .orElseThrow(CredenciaisInvalidasException::new);
        return new Sessao(new ParTokens(tokens.gerarAccessToken(usuario), tokens.gerarRefreshToken(usuario)),
                usuario);
    }
}

package com.demo.sipe.autenticacao.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.autenticacao.application.port.in.AutenticarUseCase;
import com.demo.sipe.autenticacao.application.port.in.ConsultarUsuarioLogadoUseCase;
import com.demo.sipe.autenticacao.application.port.in.RenovarSessaoUseCase;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
class AutenticacaoController {

    private final AutenticarUseCase autenticar;
    private final RenovarSessaoUseCase renovarSessao;
    private final ConsultarUsuarioLogadoUseCase consultarUsuarioLogado;

    AutenticacaoController(AutenticarUseCase autenticar, RenovarSessaoUseCase renovarSessao,
            ConsultarUsuarioLogadoUseCase consultarUsuarioLogado) {
        this.autenticar = autenticar;
        this.renovarSessao = renovarSessao;
        this.consultarUsuarioLogado = consultarUsuarioLogado;
    }

    @PostMapping("/login")
    LoginResposta login(@Valid @RequestBody LoginRequisicao requisicao) {
        return LoginResposta.de(autenticar.autenticar(requisicao.email(), requisicao.senha()));
    }

    @PostMapping("/refresh")
    TokensResposta refresh(@Valid @RequestBody RefreshRequisicao requisicao) {
        return TokensResposta.de(renovarSessao.renovar(requisicao.refreshToken()));
    }

    /**
     * Stateless: não há sessão no servidor; o cliente (BFF) descarta os tokens.
     */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout() {
    }

    @GetMapping("/me")
    UsuarioLogadoResposta me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return UsuarioLogadoResposta.de(consultarUsuarioLogado.consultar(usuario.idUsuario()));
    }
}

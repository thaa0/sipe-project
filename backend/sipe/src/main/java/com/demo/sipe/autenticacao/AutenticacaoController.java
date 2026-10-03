package com.demo.sipe.autenticacao;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.autenticacao.AutenticacaoDtos.LoginRequisicao;
import com.demo.sipe.autenticacao.AutenticacaoDtos.LoginResposta;
import com.demo.sipe.autenticacao.AutenticacaoDtos.RefreshRequisicao;
import com.demo.sipe.autenticacao.AutenticacaoDtos.TokensResposta;
import com.demo.sipe.autenticacao.AutenticacaoDtos.UsuarioLogadoResposta;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AutenticacaoController {

    private final AutenticacaoService autenticacaoService;

    public AutenticacaoController(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    @PostMapping("/login")
    public LoginResposta login(@Valid @RequestBody LoginRequisicao requisicao) {
        return autenticacaoService.login(requisicao.email(), requisicao.senha());
    }

    @PostMapping("/refresh")
    public TokensResposta refresh(@Valid @RequestBody RefreshRequisicao requisicao) {
        return autenticacaoService.renovar(requisicao.refreshToken());
    }

    /**
     * Stateless: não há sessão no servidor; o cliente (BFF) descarta os tokens.
     */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {
    }

    @GetMapping("/me")
    public UsuarioLogadoResposta me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return UsuarioLogadoResposta.de(autenticacaoService.usuarioAtivo(usuario.idUsuario()));
    }
}

package com.demo.sipe.autenticacao.adapter.in.web;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.demo.sipe.autenticacao.application.port.in.ValidarAccessTokenUseCase;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.compartilhado.adapter.in.web.erro.ErroResposta;
import com.demo.sipe.compartilhado.adapter.in.web.erro.EscritorErroHttp;
import com.demo.sipe.compartilhado.adapter.in.web.erro.StatusHttpDeExcecao;
import com.demo.sipe.compartilhado.domain.exception.DominioException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Lê o access token do cabeçalho {@code Authorization: Bearer} e autentica a requisição.
 * Sem cabeçalho, segue anônima (a regra de autorização responde 401); com token inválido ou expirado, responde 401.
 */
public class JwtAutenticacaoFiltro extends OncePerRequestFilter {

    public static final Set<String> ROTAS_PUBLICAS = Set.of("/api/v1/saude", "/api/v1/auth/login",
            "/api/v1/auth/refresh");
    private static final String PREFIXO = "Bearer ";
    private static final String PREFIXO_PAPEL = "ROLE_";

    private final ValidarAccessTokenUseCase validarAccessToken;
    private final EscritorErroHttp escritorErro;

    public JwtAutenticacaoFiltro(ValidarAccessTokenUseCase validarAccessToken, EscritorErroHttp escritorErro) {
        this.validarAccessToken = validarAccessToken;
        this.escritorErro = escritorErro;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest requisicao) {
        String caminho = requisicao.getRequestURI().substring(requisicao.getContextPath().length());
        return ROTAS_PUBLICAS.contains(caminho);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        String cabecalho = requisicao.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecalho == null || !cabecalho.startsWith(PREFIXO)) {
            cadeia.doFilter(requisicao, resposta);
            return;
        }
        try {
            autenticar(validarAccessToken.validar(cabecalho.substring(PREFIXO.length()).trim()));
        } catch (DominioException e) {
            SecurityContextHolder.clearContext();
            escritorErro.escrever(resposta, StatusHttpDeExcecao.de(e), ErroResposta.de(e));
            return;
        }
        cadeia.doFilter(requisicao, resposta);
    }

    private static void autenticar(UsuarioAutenticado usuario) {
        var autenticacao = UsernamePasswordAuthenticationToken.authenticated(usuario, null,
                List.of(new SimpleGrantedAuthority(PREFIXO_PAPEL + usuario.perfil().name())));
        SecurityContextHolder.getContext().setAuthentication(autenticacao);
    }
}

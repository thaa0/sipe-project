package com.demo.sipe.autenticacao;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.demo.sipe.compartilhado.erro.ApiException;
import com.demo.sipe.compartilhado.erro.EscritorErroHttp;
import com.demo.sipe.compartilhado.erro.ErroResposta;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Lê o access token do cabeçalho {@code Authorization: Bearer} e autentica a requisição.
 * Sem cabeçalho, segue anônima (a regra de autorização responde 401); com token inválido ou expirado, responde 401.
 */
class JwtAutenticacaoFiltro extends OncePerRequestFilter {

    private static final String PREFIXO = "Bearer ";
    static final Set<String> ROTAS_PUBLICAS = Set.of("/api/v1/saude", "/api/v1/auth/login", "/api/v1/auth/refresh");

    private final JwtService jwtService;
    private final EscritorErroHttp escritorErro;

    JwtAutenticacaoFiltro(JwtService jwtService, EscritorErroHttp escritorErro) {
        this.jwtService = jwtService;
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
            UsuarioAutenticado usuario = jwtService.validarAccessToken(cabecalho.substring(PREFIXO.length()).trim());
            var autenticacao = UsernamePasswordAuthenticationToken.authenticated(usuario, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + usuario.perfil().name())));
            SecurityContextHolder.getContext().setAuthentication(autenticacao);
        } catch (ApiException e) {
            SecurityContextHolder.clearContext();
            escritorErro.escrever(resposta, e.getStatus(),
                    new ErroResposta(e.getCodigo(), e.getMessage(), e.getDetalhes()));
            return;
        }
        cadeia.doFilter(requisicao, resposta);
    }
}

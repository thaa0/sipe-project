package com.demo.sipe.autenticacao.adapter.out.jwt;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import com.demo.sipe.autenticacao.application.port.out.TokenPort;
import com.demo.sipe.autenticacao.domain.exception.TokenExpiradoException;
import com.demo.sipe.autenticacao.domain.exception.TokenInvalidoException;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

/**
 * Implementa o {@link TokenPort} com JWT HS256 (Nimbus JOSE + JWT).
 */
public class JwtTokenAdapter implements TokenPort {

    static final String CLAIM_PERFIL = "perfil";
    static final String CLAIM_TIPO = "tipo";
    private static final int TAMANHO_MINIMO_SEGREDO = 32;

    private final MACSigner assinador;
    private final MACVerifier verificador;
    private final Duration accessValidade;
    private final Duration refreshValidade;
    private final Clock relogio;

    public JwtTokenAdapter(JwtProperties propriedades, Clock relogio) {
        byte[] segredo = propriedades.segredo() == null ? new byte[0]
                : propriedades.segredo().getBytes(StandardCharsets.UTF_8);
        if (segredo.length < TAMANHO_MINIMO_SEGREDO) {
            throw new IllegalStateException("JWT_SECRET não definida ou curta demais: use pelo menos "
                    + TAMANHO_MINIMO_SEGREDO + " bytes (ex.: openssl rand -base64 48).");
        }
        try {
            this.assinador = new MACSigner(segredo);
            this.verificador = new MACVerifier(segredo);
        } catch (JOSEException e) {
            throw new IllegalStateException("JWT_SECRET inválida.", e);
        }
        this.accessValidade = propriedades.accessValidade();
        this.refreshValidade = propriedades.refreshValidade();
        this.relogio = relogio;
    }

    @Override
    public String gerarAccessToken(UsuarioAutenticavel usuario) {
        return gerar(usuario, TipoToken.ACCESS, accessValidade);
    }

    @Override
    public String gerarRefreshToken(UsuarioAutenticavel usuario) {
        return gerar(usuario, TipoToken.REFRESH, refreshValidade);
    }

    @Override
    public UsuarioAutenticado validarAccessToken(String token) {
        JWTClaimsSet claims = validar(token, TipoToken.ACCESS);
        try {
            return new UsuarioAutenticado(idUsuario(claims), Perfil.deCodigo(claims.getStringClaim(CLAIM_PERFIL)));
        } catch (ParseException | IllegalArgumentException e) {
            throw new TokenInvalidoException();
        }
    }

    @Override
    public UUID validarRefreshToken(String token) {
        return idUsuario(validar(token, TipoToken.REFRESH));
    }

    private String gerar(UsuarioAutenticavel usuario, TipoToken tipo, Duration validade) {
        Instant agora = relogio.instant();
        JWTClaimsSet.Builder claims = new JWTClaimsSet.Builder()
                .subject(usuario.idUsuario().toString())
                .jwtID(UUID.randomUUID().toString())
                .claim(CLAIM_TIPO, tipo.getClaim())
                .issueTime(Date.from(agora))
                .expirationTime(Date.from(agora.plus(validade)));
        if (tipo == TipoToken.ACCESS) {
            claims.claim(CLAIM_PERFIL, usuario.perfil().getCodigo());
        }
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims.build());
        try {
            jwt.sign(assinador);
        } catch (JOSEException e) {
            throw new IllegalStateException("Falha ao assinar o token.", e);
        }
        return jwt.serialize();
    }

    private JWTClaimsSet validar(String token, TipoToken tipoEsperado) {
        JWTClaimsSet claims = verificarAssinatura(token);
        Date expiracao = claims.getExpirationTime();
        if (expiracao == null) {
            throw new TokenInvalidoException();
        }
        if (!expiracao.toInstant().isAfter(relogio.instant())) {
            throw new TokenExpiradoException();
        }
        if (!tipoEsperado.getClaim().equals(claims.getClaim(CLAIM_TIPO))) {
            throw new TokenInvalidoException();
        }
        return claims;
    }

    private JWTClaimsSet verificarAssinatura(String token) {
        if (token == null || token.isBlank()) {
            throw new TokenInvalidoException();
        }
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(verificador)) {
                throw new TokenInvalidoException();
            }
            return jwt.getJWTClaimsSet();
        } catch (ParseException | JOSEException e) {
            throw new TokenInvalidoException();
        }
    }

    private static UUID idUsuario(JWTClaimsSet claims) {
        if (claims.getSubject() == null) {
            throw new TokenInvalidoException();
        }
        try {
            return UUID.fromString(claims.getSubject());
        } catch (IllegalArgumentException e) {
            throw new TokenInvalidoException();
        }
    }
}

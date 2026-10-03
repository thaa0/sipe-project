package com.demo.sipe.autenticacao;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.demo.sipe.usuarios.Perfil;
import com.demo.sipe.usuarios.Usuario;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

/**
 * Gera e valida os JWT (HS256) de acesso e de renovação. Stateless: nada é guardado no servidor.
 */
@Service
public class JwtService {

    static final String CLAIM_PERFIL = "perfil";
    static final String CLAIM_TIPO = "tipo";
    private static final int TAMANHO_MINIMO_SEGREDO = 32;

    private final MACSigner assinador;
    private final MACVerifier verificador;
    private final Duration accessValidade;
    private final Duration refreshValidade;
    private final Clock relogio;

    public JwtService(JwtProperties propriedades, Clock relogio) {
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

    public String gerarAccessToken(Usuario usuario) {
        return gerar(usuario, TipoToken.ACCESS, accessValidade);
    }

    public String gerarRefreshToken(Usuario usuario) {
        return gerar(usuario, TipoToken.REFRESH, refreshValidade);
    }

    /**
     * Valida um access token e devolve o usuário autenticado (id e perfil das claims).
     */
    public UsuarioAutenticado validarAccessToken(String token) {
        JWTClaimsSet claims = validar(token, TipoToken.ACCESS);
        try {
            return new UsuarioAutenticado(idUsuario(claims), Perfil.deCodigo(claims.getStringClaim(CLAIM_PERFIL)));
        } catch (ParseException | IllegalArgumentException | NullPointerException e) {
            throw new TokenInvalidoException();
        }
    }

    /**
     * Valida um refresh token e devolve o id do usuário; o chamador deve reler o usuário no banco.
     */
    public UUID validarRefreshToken(String token) {
        return idUsuario(validar(token, TipoToken.REFRESH));
    }

    private String gerar(Usuario usuario, TipoToken tipo, Duration validade) {
        Instant agora = relogio.instant();
        JWTClaimsSet.Builder claims = new JWTClaimsSet.Builder()
                .subject(usuario.getId().toString())
                .jwtID(UUID.randomUUID().toString())
                .claim(CLAIM_TIPO, tipo.getClaim())
                .issueTime(Date.from(agora))
                .expirationTime(Date.from(agora.plus(validade)));
        if (tipo == TipoToken.ACCESS) {
            claims.claim(CLAIM_PERFIL, usuario.getPerfil().getCodigo());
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
        if (token == null || token.isBlank()) {
            throw new TokenInvalidoException();
        }
        JWTClaimsSet claims;
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(verificador)) {
                throw new TokenInvalidoException();
            }
            claims = jwt.getJWTClaimsSet();
        } catch (ParseException | JOSEException e) {
            throw new TokenInvalidoException();
        }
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

    private static UUID idUsuario(JWTClaimsSet claims) {
        try {
            return UUID.fromString(claims.getSubject());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new TokenInvalidoException();
        }
    }
}

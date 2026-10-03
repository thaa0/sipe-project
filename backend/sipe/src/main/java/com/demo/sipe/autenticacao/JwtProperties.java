package com.demo.sipe.autenticacao;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Segredo de assinatura (JWT_SECRET) e validade dos tokens (JWT_ACCESS_VALIDADE, JWT_REFRESH_VALIDADE).
 */
@ConfigurationProperties(prefix = "sipe.jwt")
public record JwtProperties(String segredo, Duration accessValidade, Duration refreshValidade) {
}

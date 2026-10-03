package com.demo.sipe.usuarios.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Parâmetros do módulo usuarios (SIPE_SENHA_TAMANHO_MINIMO).
 */
@ConfigurationProperties(prefix = "sipe.usuarios")
public record UsuariosProperties(int senhaTamanhoMinimo) {
}

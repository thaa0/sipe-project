package com.demo.sipe.configuracao;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do módulo configuracao.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(CargaInicialProperties.class)
public class ConfiguracaoConfig {
}

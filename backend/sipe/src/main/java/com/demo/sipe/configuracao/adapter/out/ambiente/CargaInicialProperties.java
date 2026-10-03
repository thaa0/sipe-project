package com.demo.sipe.configuracao.adapter.out.ambiente;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Valores da carga inicial, lidos das variáveis SIPE_ADMIN_* e SIPE_* (ver application.yaml).
 * Os números ficam como texto para que a validação informe com clareza o que está errado.
 */
@ConfigurationProperties(prefix = "sipe.carga-inicial")
public record CargaInicialProperties(String adminNome, String adminEmail, String adminSenha,
        String frequenciaInspecaoDias, String diasAntecedenciaAlerta) {
}

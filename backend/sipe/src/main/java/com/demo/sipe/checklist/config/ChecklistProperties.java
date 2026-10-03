package com.demo.sipe.checklist.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Parâmetros do módulo checklist (SIPE_CHECKLIST_DESCRICAO_MAX).
 */
@ConfigurationProperties(prefix = "sipe.checklist")
public record ChecklistProperties(int descricaoTamanhoMaximo) {
}

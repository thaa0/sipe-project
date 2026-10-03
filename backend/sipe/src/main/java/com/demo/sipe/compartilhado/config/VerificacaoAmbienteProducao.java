package com.demo.sipe.compartilhado.config;

import java.util.List;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

/**
 * Em produção, a API não sobe sem as variáveis essenciais: confere logo depois de carregar a configuração, antes de
 * conectar no banco ou aplicar migrations, e diz quais faltam (em vez de usar padrões de desenvolvimento ou falhar
 * com um erro de conexão). Registrado em META-INF/spring.factories. Ver .env.example e o guia de implantação.
 */
public class VerificacaoAmbienteProducao implements EnvironmentPostProcessor, Ordered {

    static final List<String> OBRIGATORIAS = List.of("DB_URL", "DB_USER", "DB_PASSWORD", "JWT_SECRET", "SMTP_HOST",
            "SMTP_PORT", "SMTP_REMETENTE");

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment ambiente, SpringApplication aplicacao) {
        if (ambiente.acceptsProfiles(Profiles.of("prod"))) {
            verificar(ambiente);
        }
    }

    /** Depois do processamento da configuração (que define os perfis ativos). */
    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    static void verificar(Environment ambiente) {
        List<String> ausentes = OBRIGATORIAS.stream()
                .filter(nome -> {
                    String valor = ambiente.getProperty(nome);
                    return valor == null || valor.isBlank();
                })
                .toList();
        if (!ausentes.isEmpty()) {
            throw new AmbienteIncompletoException(ausentes);
        }
    }
}

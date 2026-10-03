package com.demo.sipe.compartilhado.config;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

/**
 * Relatório de falha de inicialização legível para quem implanta: quais variáveis faltam e onde defini-las.
 */
public class AmbienteIncompletoFailureAnalyzer extends AbstractFailureAnalyzer<AmbienteIncompletoException> {

    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, AmbienteIncompletoException cause) {
        return new FailureAnalysis(
                "A API não pode iniciar em produção sem estas variáveis de ambiente:\n  - "
                        + String.join("\n  - ", cause.getAusentes()),
                "Preencha essas variáveis no arquivo .env (modelo: .env.example) e suba de novo com "
                        + "\"docker compose -f docker-compose.prod.yml up -d\". Detalhes em docs/implantacao-on-prem.md.",
                cause);
    }
}

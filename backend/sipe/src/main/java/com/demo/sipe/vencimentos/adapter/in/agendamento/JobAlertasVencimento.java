package com.demo.sipe.vencimentos.adapter.in.agendamento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.demo.sipe.vencimentos.application.port.in.ExecutarAlertasVencimentoUseCase;

/**
 * Dispara a rotina uma vez por dia (RNF06), no horário de SIPE_ALERTAS_CRON e no fuso do campus.
 */
@Component
class JobAlertasVencimento {

    private static final Logger log = LoggerFactory.getLogger(JobAlertasVencimento.class);

    private final ExecutarAlertasVencimentoUseCase executarAlertas;

    JobAlertasVencimento(ExecutarAlertasVencimentoUseCase executarAlertas) {
        this.executarAlertas = executarAlertas;
    }

    @Scheduled(cron = "${sipe.alertas.cron}", zone = "${sipe.fuso-horario:America/Bahia}")
    void executar() {
        try {
            executarAlertas.executar();
        } catch (RuntimeException e) {
            log.error("Falha na rotina diária de alertas de vencimento.", e);
        }
    }
}

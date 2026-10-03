package com.demo.sipe.notificacao.adapter.in.eventos;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.demo.sipe.notificacao.application.port.in.NotificarOcorrenciaUseCase;
import com.demo.sipe.ocorrencias.domain.model.OcorrenciaRegistrada;

/**
 * Dispara o e-mail só depois do commit da ocorrência e fora da thread da requisição, para não atrasar a resposta.
 */
@Component
class OcorrenciaRegistradaOuvinte {

    private final NotificarOcorrenciaUseCase notificarOcorrencia;

    OcorrenciaRegistradaOuvinte(NotificarOcorrenciaUseCase notificarOcorrencia) {
        this.notificarOcorrencia = notificarOcorrencia;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void aoRegistrar(OcorrenciaRegistrada ocorrencia) {
        notificarOcorrencia.notificar(ocorrencia);
    }
}

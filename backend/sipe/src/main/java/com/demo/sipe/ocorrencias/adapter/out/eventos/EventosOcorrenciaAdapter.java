package com.demo.sipe.ocorrencias.adapter.out.eventos;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.demo.sipe.ocorrencias.application.port.out.EventosOcorrenciaPort;
import com.demo.sipe.ocorrencias.domain.model.OcorrenciaRegistrada;

/** Eventos de aplicação do Spring; os ouvintes usam @TransactionalEventListener (após o commit). */
@Component
class EventosOcorrenciaAdapter implements EventosOcorrenciaPort {

    private final ApplicationEventPublisher publicador;

    EventosOcorrenciaAdapter(ApplicationEventPublisher publicador) {
        this.publicador = publicador;
    }

    @Override
    public void publicar(OcorrenciaRegistrada evento) {
        publicador.publishEvent(evento);
    }
}

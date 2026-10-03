package com.demo.sipe.notificacao.adapter.out.extintores;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.notificacao.application.port.out.ExtintoresNotificacaoPort;

@Component
class ExtintoresNotificacaoAdapter implements ExtintoresNotificacaoPort {

    private final ConsultarExtintorUseCase consultarExtintor;

    ExtintoresNotificacaoAdapter(ConsultarExtintorUseCase consultarExtintor) {
        this.consultarExtintor = consultarExtintor;
    }

    @Override
    public Optional<ExtintorResumo> resumo(UUID idExtintor) {
        return consultarExtintor.buscarPorId(idExtintor)
                .map(d -> new ExtintorResumo(d.extintor().getCodExtintor(), d.extintor().getLocalizacao()));
    }
}

package com.demo.sipe.inspecoes.adapter.out.extintores;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.inspecoes.application.port.out.ExtintoresInspecaoPort;
import com.demo.sipe.inspecoes.domain.model.ExtintorInspecionavel;

@Component
class ExtintoresInspecaoAdapter implements ExtintoresInspecaoPort {

    private final ConsultarExtintorUseCase consultarExtintor;

    ExtintoresInspecaoAdapter(ConsultarExtintorUseCase consultarExtintor) {
        this.consultarExtintor = consultarExtintor;
    }

    @Override
    public Optional<ExtintorInspecionavel> ativoPorId(UUID idExtintor) {
        return consultarExtintor.buscarPorId(idExtintor).map(d -> d.extintor()).filter(Extintor::isAtivo)
                .map(ExtintoresInspecaoAdapter::converter);
    }

    @Override
    public Optional<ExtintorInspecionavel> ativoPorCodigo(String codExtintor) {
        return consultarExtintor.buscarPorCodigo(codExtintor).filter(Extintor::isAtivo)
                .map(ExtintoresInspecaoAdapter::converter);
    }

    private static ExtintorInspecionavel converter(Extintor e) {
        return new ExtintorInspecionavel(e.getId(), e.getCodExtintor(), e.getTipoAgente(), e.getCapacidade(),
                e.getLocalizacao());
    }
}

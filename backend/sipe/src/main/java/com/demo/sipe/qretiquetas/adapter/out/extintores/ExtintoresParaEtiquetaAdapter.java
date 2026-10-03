package com.demo.sipe.qretiquetas.adapter.out.extintores;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.qretiquetas.application.port.out.ExtintoresParaEtiquetaPort;

@Component
class ExtintoresParaEtiquetaAdapter implements ExtintoresParaEtiquetaPort {

    private final ConsultarExtintorUseCase consultarExtintor;

    ExtintoresParaEtiquetaAdapter(ConsultarExtintorUseCase consultarExtintor) {
        this.consultarExtintor = consultarExtintor;
    }

    @Override
    public Map<UUID, String> codigos(Collection<UUID> idsExtintores) {
        return consultarExtintor.buscarPorIds(idsExtintores).stream()
                .collect(Collectors.toMap(Extintor::getId, Extintor::getCodExtintor));
    }
}

package com.demo.sipe.ocorrencias.adapter.out.extintores;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.DesativarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.MarcarPendenteRecargaUseCase;
import com.demo.sipe.ocorrencias.application.port.out.ExtintoresOcorrenciaPort;

@Component
class ExtintoresOcorrenciaAdapter implements ExtintoresOcorrenciaPort {

    private final ConsultarExtintorUseCase consultarExtintor;
    private final MarcarPendenteRecargaUseCase marcarPendenteRecarga;
    private final DesativarExtintorUseCase desativarExtintor;

    ExtintoresOcorrenciaAdapter(ConsultarExtintorUseCase consultarExtintor,
            MarcarPendenteRecargaUseCase marcarPendenteRecarga, DesativarExtintorUseCase desativarExtintor) {
        this.consultarExtintor = consultarExtintor;
        this.marcarPendenteRecarga = marcarPendenteRecarga;
        this.desativarExtintor = desativarExtintor;
    }

    @Override
    public boolean estaAtivo(UUID idExtintor) {
        return consultarExtintor.buscarPorId(idExtintor).map(d -> d.extintor().isAtivo()).orElse(false);
    }

    @Override
    public void marcarPendenteRecarga(UUID idExtintor) {
        marcarPendenteRecarga.marcar(idExtintor);
    }

    @Override
    public void desativar(UUID idExtintor) {
        desativarExtintor.desativar(idExtintor);
    }
}

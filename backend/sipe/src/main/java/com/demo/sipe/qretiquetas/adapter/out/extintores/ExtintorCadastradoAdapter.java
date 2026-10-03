package com.demo.sipe.qretiquetas.adapter.out.extintores;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.qretiquetas.application.port.out.ExtintorCadastradoPort;

@Component
class ExtintorCadastradoAdapter implements ExtintorCadastradoPort {

    private final ConsultarExtintorUseCase consultarExtintor;

    ExtintorCadastradoAdapter(ConsultarExtintorUseCase consultarExtintor) {
        this.consultarExtintor = consultarExtintor;
    }

    @Override
    public boolean existe(UUID idExtintor) {
        return consultarExtintor.buscarPorId(idExtintor).isPresent();
    }
}

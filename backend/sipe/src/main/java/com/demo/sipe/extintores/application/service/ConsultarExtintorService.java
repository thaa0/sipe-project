package com.demo.sipe.extintores.application.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.model.CalculadoraVencimentos;

public class ConsultarExtintorService implements ConsultarExtintorUseCase {

    private final ExtintorRepositoryPort extintores;
    private final ParametrosVencimentoPort parametros;

    public ConsultarExtintorService(ExtintorRepositoryPort extintores, ParametrosVencimentoPort parametros) {
        this.extintores = extintores;
        this.parametros = parametros;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ExtintorDetalhado> buscarPorId(UUID idExtintor) {
        return extintores.buscarPorId(idExtintor).map(extintor -> new ExtintorDetalhado(extintor,
                CalculadoraVencimentos.calcular(extintor.referencias(), parametros.vigentes())));
    }
}

package com.demo.sipe.extintores.application.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.model.CalculadoraVencimentos;
import com.demo.sipe.extintores.domain.model.Extintor;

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

    @Override
    @Transactional(readOnly = true)
    public List<Extintor> buscarPorIds(Collection<UUID> ids) {
        return ids.isEmpty() ? List.of() : extintores.buscarPorIds(ids);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Extintor> buscarPorCodigo(String codExtintor) {
        return codExtintor == null || codExtintor.isBlank() ? Optional.empty()
                : extintores.buscarPorCodigo(codExtintor.trim());
    }
}

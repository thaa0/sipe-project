package com.demo.sipe.inspecoes.adapter.out.extintores;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.extintores.application.port.in.AplicarInspecaoNoExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.extintores.domain.model.EfeitosInspecao;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.inspecoes.application.port.out.ExtintoresInspecaoPort;
import com.demo.sipe.inspecoes.domain.model.EfeitosNoExtintor;
import com.demo.sipe.inspecoes.domain.model.ExtintorInspecionavel;
import com.demo.sipe.inspecoes.domain.model.OrigemIdentificador;

@Component
class ExtintoresInspecaoAdapter implements ExtintoresInspecaoPort {

    private final ConsultarExtintorUseCase consultarExtintor;
    private final AplicarInspecaoNoExtintorUseCase aplicarInspecao;

    ExtintoresInspecaoAdapter(ConsultarExtintorUseCase consultarExtintor,
            AplicarInspecaoNoExtintorUseCase aplicarInspecao) {
        this.consultarExtintor = consultarExtintor;
        this.aplicarInspecao = aplicarInspecao;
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

    @Override
    public Optional<String> codigoDe(UUID idExtintor) {
        return consultarExtintor.buscarPorId(idExtintor).map(d -> d.extintor().getCodExtintor());
    }

    @Override
    public Optional<ExtintorCadastrado> localizar(OrigemIdentificador origem, String identificador) {
        Optional<Extintor> extintor = switch (origem) {
            case QR_ID -> uuid(identificador).flatMap(id -> consultarExtintor.buscarPorId(id).map(d -> d.extintor()));
            case COD_MANUAL -> consultarExtintor.buscarPorCodigo(identificador);
        };
        return extintor.map(e -> new ExtintorCadastrado(e.getId(), e.isAtivo()));
    }

    @Override
    public void aplicarInspecao(UUID idExtintor, EfeitosNoExtintor efeitos) {
        aplicarInspecao.aplicar(idExtintor, new EfeitosInspecao(efeitos.dataInspecao(), efeitos.recargaRealizadaEm(),
                efeitos.testeHidrostaticoRealizadoEm()));
    }

    private static Optional<UUID> uuid(String texto) {
        try {
            return Optional.of(UUID.fromString(texto.trim()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private static ExtintorInspecionavel converter(Extintor e) {
        return new ExtintorInspecionavel(e.getId(), e.getCodExtintor(), e.getTipoAgente(), e.getCapacidade(),
                e.getLocalizacao(), e.posicionado());
    }
}

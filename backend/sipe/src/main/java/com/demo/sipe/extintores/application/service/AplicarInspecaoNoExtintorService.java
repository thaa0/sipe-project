package com.demo.sipe.extintores.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.AplicarInspecaoNoExtintorUseCase;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.extintores.domain.model.EfeitosInspecao;
import com.demo.sipe.extintores.domain.model.Extintor;

public class AplicarInspecaoNoExtintorService implements AplicarInspecaoNoExtintorUseCase {

    private final ExtintorRepositoryPort extintores;
    private final ParametrosVencimentoPort parametros;
    private final Clock relogio;
    private final ZoneId fusoHorario;

    public AplicarInspecaoNoExtintorService(ExtintorRepositoryPort extintores, ParametrosVencimentoPort parametros,
            Clock relogio, ZoneId fusoHorario) {
        this.extintores = extintores;
        this.parametros = parametros;
        this.relogio = relogio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    @Transactional
    public void aplicar(UUID idExtintor, EfeitosInspecao efeitos) {
        Extintor atual = extintores.buscarPorId(idExtintor).filter(Extintor::isAtivo)
                .orElseThrow(ExtintorNaoEncontradoException::new);
        extintores.salvar(atual.inspecionado(efeitos, parametros.vigentes(),
                LocalDate.now(relogio.withZone(fusoHorario))));
    }
}

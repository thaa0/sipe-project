package com.demo.sipe.extintores.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.AcompanharVencimentosUseCase;
import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.model.CalculadoraVencimentos;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.extintores.domain.model.ParametrosVencimento;

public class AcompanharVencimentosService implements AcompanharVencimentosUseCase {

    private final ExtintorRepositoryPort extintores;
    private final ParametrosVencimentoPort parametros;
    private final Clock relogio;
    private final ZoneId fusoHorario;

    public AcompanharVencimentosService(ExtintorRepositoryPort extintores, ParametrosVencimentoPort parametros,
            Clock relogio, ZoneId fusoHorario) {
        this.extintores = extintores;
        this.parametros = parametros;
        this.relogio = relogio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    @Transactional
    public int recalcularSituacoes() {
        LocalDate hoje = LocalDate.now(relogio.withZone(fusoHorario));
        ParametrosVencimento vigentes = parametros.vigentes();
        int alterados = 0;
        for (Extintor extintor : extintores.listarAtivos()) {
            Extintor atualizado = extintor.comSituacaoEm(
                    CalculadoraVencimentos.calcular(extintor.referencias(), vigentes), hoje);
            if (atualizado != extintor) {
                extintores.salvar(atualizado);
                alterados++;
            }
        }
        return alterados;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtintorDetalhado> ativosComVencimentos() {
        ParametrosVencimento vigentes = parametros.vigentes();
        return extintores.listarAtivos().stream()
                .map(e -> new ExtintorDetalhado(e, CalculadoraVencimentos.calcular(e.referencias(), vigentes)))
                .toList();
    }
}

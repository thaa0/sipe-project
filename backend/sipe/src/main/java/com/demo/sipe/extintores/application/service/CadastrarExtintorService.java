package com.demo.sipe.extintores.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.CadastrarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.exception.CodExtintorDuplicadoException;
import com.demo.sipe.extintores.domain.model.CalculadoraVencimentos;
import com.demo.sipe.extintores.domain.model.DadosBrutosExtintor;
import com.demo.sipe.extintores.domain.model.DadosExtintor;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.extintores.domain.model.RegrasCadastroExtintor;
import com.demo.sipe.extintores.domain.model.Vencimentos;

public class CadastrarExtintorService implements CadastrarExtintorUseCase {

    private final ExtintorRepositoryPort extintores;
    private final ParametrosVencimentoPort parametros;
    private final Clock relogio;
    private final ZoneId fusoHorario;

    public CadastrarExtintorService(ExtintorRepositoryPort extintores, ParametrosVencimentoPort parametros,
            Clock relogio, ZoneId fusoHorario) {
        this.extintores = extintores;
        this.parametros = parametros;
        this.relogio = relogio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    @Transactional
    public ExtintorDetalhado cadastrar(DadosBrutosExtintor brutos) {
        DadosExtintor dados = RegrasCadastroExtintor.converter(brutos, RegrasCadastroExtintor.ISO);
        if (extintores.existePorCodigo(dados.codExtintor())) {
            throw new CodExtintorDuplicadoException();
        }
        Vencimentos vencimentos = CalculadoraVencimentos.calcular(dados.referencias(), parametros.vigentes());
        LocalDate hoje = LocalDate.now(relogio.withZone(fusoHorario));
        Extintor salvo = extintores.salvar(Extintor.novo(dados, vencimentos, hoje, OffsetDateTime.now(relogio)));
        return new ExtintorDetalhado(salvo, vencimentos);
    }
}

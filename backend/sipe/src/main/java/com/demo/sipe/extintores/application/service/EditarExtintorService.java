package com.demo.sipe.extintores.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.EditarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.exception.CodExtintorDuplicadoException;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.extintores.domain.model.CalculadoraVencimentos;
import com.demo.sipe.extintores.domain.model.DadosBrutosExtintor;
import com.demo.sipe.extintores.domain.model.DadosExtintor;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.extintores.domain.model.RegrasCadastroExtintor;
import com.demo.sipe.extintores.domain.model.Vencimentos;

public class EditarExtintorService implements EditarExtintorUseCase {

    private final ExtintorRepositoryPort extintores;
    private final ParametrosVencimentoPort parametros;
    private final Clock relogio;
    private final ZoneId fusoHorario;

    public EditarExtintorService(ExtintorRepositoryPort extintores, ParametrosVencimentoPort parametros, Clock relogio,
            ZoneId fusoHorario) {
        this.extintores = extintores;
        this.parametros = parametros;
        this.relogio = relogio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    @Transactional
    public ExtintorDetalhado editar(UUID idExtintor, DadosBrutosExtintor brutos) {
        Extintor atual = extintores.buscarPorId(idExtintor).orElseThrow(ExtintorNaoEncontradoException::new);
        DadosExtintor dados = RegrasCadastroExtintor.converter(brutos, RegrasCadastroExtintor.ISO);
        if (extintores.existePorCodigoEmOutro(dados.codExtintor(), idExtintor)) {
            throw new CodExtintorDuplicadoException();
        }
        Vencimentos vencimentos = CalculadoraVencimentos.calcular(dados.referencias(), parametros.vigentes());
        Extintor editado = atual.editado(dados, vencimentos, LocalDate.now(relogio.withZone(fusoHorario)));
        return new ExtintorDetalhado(extintores.salvar(editado), vencimentos);
    }
}

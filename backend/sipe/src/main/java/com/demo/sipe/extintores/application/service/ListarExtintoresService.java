package com.demo.sipe.extintores.application.service;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.domain.paginacao.Pagina;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.application.port.in.ListarExtintoresUseCase;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.model.CalculadoraVencimentos;
import com.demo.sipe.extintores.domain.model.FiltroExtintores;
import com.demo.sipe.extintores.domain.model.ParametrosVencimento;

public class ListarExtintoresService implements ListarExtintoresUseCase {

    private final ExtintorRepositoryPort extintores;
    private final ParametrosVencimentoPort parametros;

    public ListarExtintoresService(ExtintorRepositoryPort extintores, ParametrosVencimentoPort parametros) {
        this.extintores = extintores;
        this.parametros = parametros;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<ExtintorDetalhado> listar(FiltroExtintores filtro, Paginacao paginacao) {
        ParametrosVencimento vigentes = parametros.vigentes();
        return extintores.listar(filtro, paginacao).map(extintor -> new ExtintorDetalhado(extintor,
                CalculadoraVencimentos.calcular(extintor.referencias(), vigentes)));
    }
}

package com.demo.sipe.extintores.application.service;

import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.DesativarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.extintores.domain.model.CalculadoraVencimentos;
import com.demo.sipe.extintores.domain.model.Extintor;

public class DesativarExtintorService implements DesativarExtintorUseCase {

    private final ExtintorRepositoryPort extintores;
    private final ParametrosVencimentoPort parametros;

    public DesativarExtintorService(ExtintorRepositoryPort extintores, ParametrosVencimentoPort parametros) {
        this.extintores = extintores;
        this.parametros = parametros;
    }

    @Override
    @Transactional
    public ExtintorDetalhado desativar(UUID idExtintor) {
        Extintor extintor = extintores.buscarPorId(idExtintor).orElseThrow(ExtintorNaoEncontradoException::new);
        Extintor desativado = extintor.isAtivo() ? extintores.salvar(extintor.desativado()) : extintor;
        return new ExtintorDetalhado(desativado,
                CalculadoraVencimentos.calcular(desativado.referencias(), parametros.vigentes()));
    }
}

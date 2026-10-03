package com.demo.sipe.extintores.application.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.application.port.in.PosicionarExtintorUseCase;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.application.port.out.PlantaBaixaPort;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.extintores.domain.exception.PlantaInexistenteException;
import com.demo.sipe.extintores.domain.model.CalculadoraVencimentos;
import com.demo.sipe.extintores.domain.model.Extintor;

public class PosicionarExtintorService implements PosicionarExtintorUseCase {

    private final ExtintorRepositoryPort extintores;
    private final PlantaBaixaPort planta;
    private final ParametrosVencimentoPort parametros;

    public PosicionarExtintorService(ExtintorRepositoryPort extintores, PlantaBaixaPort planta,
            ParametrosVencimentoPort parametros) {
        this.extintores = extintores;
        this.planta = planta;
        this.parametros = parametros;
    }

    @Override
    @Transactional
    public ExtintorDetalhado posicionar(UUID idExtintor, BigDecimal posicaoX, BigDecimal posicaoY) {
        Extintor extintor = extintores.buscarPorId(idExtintor).orElseThrow(ExtintorNaoEncontradoException::new);
        if (!planta.existe()) {
            throw new PlantaInexistenteException();
        }
        Extintor salvo = extintores.salvar(extintor.posicionado(posicaoX, posicaoY));
        return new ExtintorDetalhado(salvo, CalculadoraVencimentos.calcular(salvo.referencias(), parametros.vigentes()));
    }
}

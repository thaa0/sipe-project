package com.demo.sipe.extintores.application.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.MarcarPrimeiraPosicaoUseCase;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.PlantaBaixaPort;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.extintores.domain.exception.PlantaInexistenteException;
import com.demo.sipe.extintores.domain.model.Extintor;

public class MarcarPrimeiraPosicaoService implements MarcarPrimeiraPosicaoUseCase {

    private final ExtintorRepositoryPort extintores;
    private final PlantaBaixaPort planta;

    public MarcarPrimeiraPosicaoService(ExtintorRepositoryPort extintores, PlantaBaixaPort planta) {
        this.extintores = extintores;
        this.planta = planta;
    }

    @Override
    @Transactional
    public Extintor marcar(UUID idExtintor, BigDecimal posicaoX, BigDecimal posicaoY) {
        Extintor extintor = extintores.buscarPorId(idExtintor).filter(Extintor::isAtivo)
                .orElseThrow(ExtintorNaoEncontradoException::new);
        if (!planta.existe()) {
            throw new PlantaInexistenteException();
        }
        return extintores.salvar(extintor.posicionadoPelaPrimeiraVez(posicaoX, posicaoY));
    }
}

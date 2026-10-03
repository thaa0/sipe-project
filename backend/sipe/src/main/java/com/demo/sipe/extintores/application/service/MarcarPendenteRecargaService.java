package com.demo.sipe.extintores.application.service;

import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.MarcarPendenteRecargaUseCase;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.extintores.domain.model.Extintor;

public class MarcarPendenteRecargaService implements MarcarPendenteRecargaUseCase {

    private final ExtintorRepositoryPort extintores;

    public MarcarPendenteRecargaService(ExtintorRepositoryPort extintores) {
        this.extintores = extintores;
    }

    @Override
    @Transactional
    public void marcar(UUID idExtintor) {
        Extintor extintor = extintores.buscarPorId(idExtintor).filter(Extintor::isAtivo)
                .orElseThrow(ExtintorNaoEncontradoException::new);
        extintores.salvar(extintor.pendenteDeRecarga());
    }
}

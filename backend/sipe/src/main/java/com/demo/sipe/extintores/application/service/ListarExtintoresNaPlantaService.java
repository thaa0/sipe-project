package com.demo.sipe.extintores.application.service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.application.port.in.ListarExtintoresNaPlantaUseCase;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.domain.model.Extintor;

public class ListarExtintoresNaPlantaService implements ListarExtintoresNaPlantaUseCase {

    private final ExtintorRepositoryPort extintores;

    public ListarExtintoresNaPlantaService(ExtintorRepositoryPort extintores) {
        this.extintores = extintores;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Extintor> listar() {
        return extintores.listarAtivosPosicionados();
    }
}

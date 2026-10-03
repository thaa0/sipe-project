package com.demo.sipe.extintores.application.port.in;

import java.util.List;

import com.demo.sipe.extintores.domain.model.Extintor;

public interface ListarExtintoresNaPlantaUseCase {

    /** Extintores ativos que já têm posição na planta. */
    List<Extintor> listar();
}

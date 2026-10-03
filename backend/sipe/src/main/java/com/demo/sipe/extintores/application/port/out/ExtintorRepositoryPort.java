package com.demo.sipe.extintores.application.port.out;

import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.extintores.domain.model.Extintor;

public interface ExtintorRepositoryPort {

    boolean existePorCodigo(String codExtintor);

    Optional<Extintor> buscarPorId(UUID idExtintor);

    /**
     * @throws com.demo.sipe.extintores.domain.exception.CodExtintorDuplicadoException se o código já estiver em uso
     */
    Extintor salvar(Extintor extintor);
}

package com.demo.sipe.extintores.application.port.in;

import java.util.UUID;

public interface DesativarExtintorUseCase {

    /**
     * Desativa o extintor (idempotente). Ele sai das listagens padrão, dos alertas e não aceita inspeção nem
     * ocorrência.
     *
     * @throws com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException se não existe
     */
    ExtintorDetalhado desativar(UUID idExtintor);
}

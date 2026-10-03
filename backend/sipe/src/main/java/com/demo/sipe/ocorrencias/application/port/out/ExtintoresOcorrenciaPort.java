package com.demo.sipe.ocorrencias.application.port.out;

import java.util.UUID;

/**
 * O que as ocorrências precisam do módulo extintores.
 */
public interface ExtintoresOcorrenciaPort {

    /** Só extintores ativos aceitam ocorrência. */
    boolean estaAtivo(UUID idExtintor);

    void marcarPendenteRecarga(UUID idExtintor);

    void desativar(UUID idExtintor);
}

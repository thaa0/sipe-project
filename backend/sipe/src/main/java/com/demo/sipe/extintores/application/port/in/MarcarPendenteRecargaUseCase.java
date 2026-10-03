package com.demo.sipe.extintores.application.port.in;

import java.util.UUID;

/**
 * Ocorrência de uso emergencial (SIPE-26): o extintor passa a "pendente de recarga" até uma inspeção informar a
 * recarga realizada. Roda na transação de quem chama.
 */
public interface MarcarPendenteRecargaUseCase {

    /** @throws com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException se inexistente ou desativado */
    void marcar(UUID idExtintor);
}

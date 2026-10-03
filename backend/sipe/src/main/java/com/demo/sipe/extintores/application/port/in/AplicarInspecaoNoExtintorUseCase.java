package com.demo.sipe.extintores.application.port.in;

import java.util.UUID;

import com.demo.sipe.extintores.domain.model.EfeitosInspecao;

/**
 * Atualiza as datas de referência do extintor após uma inspeção e recalcula a situação (SIPE-21).
 * Roda na transação de quem chama. Extintor inexistente ou desativado → ExtintorNaoEncontradoException.
 */
public interface AplicarInspecaoNoExtintorUseCase {

    void aplicar(UUID idExtintor, EfeitosInspecao efeitos);
}

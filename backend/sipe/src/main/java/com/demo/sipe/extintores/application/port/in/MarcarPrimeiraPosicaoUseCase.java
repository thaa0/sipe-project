package com.demo.sipe.extintores.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

import com.demo.sipe.extintores.domain.model.Extintor;

/**
 * Inspetor marca na planta um extintor ativo que ainda não tem posição (SIPE-31).
 */
public interface MarcarPrimeiraPosicaoUseCase {

    /**
     * @throws com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException  inexistente ou desativado
     * @throws com.demo.sipe.extintores.domain.exception.ExtintorJaPosicionadoException já tem posição
     * @throws com.demo.sipe.extintores.domain.exception.PlantaInexistenteException     sem planta enviada
     * @throws com.demo.sipe.extintores.domain.exception.PosicaoInvalidaException       coordenada fora de 0–1
     */
    Extintor marcar(UUID idExtintor, BigDecimal posicaoX, BigDecimal posicaoY);
}

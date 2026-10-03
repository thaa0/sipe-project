package com.demo.sipe.extintores.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

public interface PosicionarExtintorUseCase {

    /**
     * Grava (ou substitui) a posição do extintor na planta, em coordenadas relativas de 0 a 1.
     *
     * @throws com.demo.sipe.extintores.domain.exception.PlantaInexistenteException sem planta enviada
     * @throws com.demo.sipe.extintores.domain.exception.PosicaoInvalidaException coordenada fora de 0–1
     */
    ExtintorDetalhado posicionar(UUID idExtintor, BigDecimal posicaoX, BigDecimal posicaoY);
}

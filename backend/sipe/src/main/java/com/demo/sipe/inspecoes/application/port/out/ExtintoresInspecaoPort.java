package com.demo.sipe.inspecoes.application.port.out;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.ExtintorInspecionavel;

/**
 * Extintores ativos (os desativados não são inspecionáveis e ficam de fora).
 */
public interface ExtintoresInspecaoPort {

    Optional<ExtintorInspecionavel> ativoPorId(UUID idExtintor);

    Optional<ExtintorInspecionavel> ativoPorCodigo(String codExtintor);

    /** Código do extintor, ativo ou desativado (o histórico continua após a desativação). */
    Optional<String> codigoDe(UUID idExtintor);

    /**
     * Leva a inspeção ao extintor: datas de inspeção, recarga e teste (só avançam) e situação recalculada.
     * Recarga e teste podem ser nulos (não informados).
     */
    void aplicarInspecao(UUID idExtintor, LocalDate dataInspecao, LocalDate recargaRealizadaEm,
            LocalDate testeHidrostaticoRealizadoEm);
}

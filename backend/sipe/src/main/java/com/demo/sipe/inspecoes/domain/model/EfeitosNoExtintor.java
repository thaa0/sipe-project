package com.demo.sipe.inspecoes.domain.model;

import java.time.LocalDate;

/**
 * O que a inspeção leva ao extintor: data (no fuso do campus) e, se informadas, recarga e teste hidrostático.
 */
public record EfeitosNoExtintor(LocalDate dataInspecao, LocalDate recargaRealizadaEm,
        LocalDate testeHidrostaticoRealizadoEm) {
}

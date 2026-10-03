package com.demo.sipe.extintores.domain.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * O que uma inspeção registrada muda no extintor: a data da inspeção e, se informadas, a recarga e o teste
 * hidrostático realizados (Fonte §3.2).
 */
public record EfeitosInspecao(LocalDate dataInspecao, LocalDate recargaRealizadaEm,
        LocalDate testeHidrostaticoRealizadoEm) {

    public EfeitosInspecao {
        Objects.requireNonNull(dataInspecao);
    }
}

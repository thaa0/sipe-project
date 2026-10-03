package com.demo.sipe.extintores.domain.model;

import java.time.LocalDate;
import java.util.stream.Stream;

/**
 * Datas de vencimento de recarga, teste hidrostático e inspeção.
 */
public record Vencimentos(LocalDate recarga, LocalDate testeHidrostatico, LocalDate inspecao) {

    /** Vencido quando a data de vencimento já passou (o próprio dia do vencimento ainda vale). */
    public boolean algumVencidoEm(LocalDate hoje) {
        return Stream.of(recarga, testeHidrostatico, inspecao).anyMatch(hoje::isAfter);
    }
}

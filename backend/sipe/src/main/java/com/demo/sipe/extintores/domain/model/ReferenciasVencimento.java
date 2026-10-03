package com.demo.sipe.extintores.domain.model;

import java.time.LocalDate;
import java.util.Objects;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

/**
 * Datas de referência de um extintor para o cálculo de vencimentos. Recarga e teste podem não ter ocorrido.
 */
public record ReferenciasVencimento(TipoAgente tipoAgente, LocalDate dataFabricacao, LocalDate dataUltimaRecarga,
        LocalDate dataUltimoTesteHidrostatico, LocalDate dataUltimaInspecao) {

    public ReferenciasVencimento {
        Objects.requireNonNull(tipoAgente);
        Objects.requireNonNull(dataFabricacao);
        Objects.requireNonNull(dataUltimaInspecao);
    }
}

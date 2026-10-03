package com.demo.sipe.extintores.domain.model;

import java.time.LocalDate;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

/**
 * Dados de cadastro já validados e convertidos.
 */
public record DadosExtintor(String codExtintor, TipoAgente tipoAgente, String capacidade, LocalDate dataFabricacao,
        LocalDate dataUltimaRecarga, LocalDate dataUltimoTesteHidrostatico, LocalDate dataUltimaInspecao,
        String localizacao) {

    public ReferenciasVencimento referencias() {
        return new ReferenciasVencimento(tipoAgente, dataFabricacao, dataUltimaRecarga, dataUltimoTesteHidrostatico,
                dataUltimaInspecao);
    }
}

package com.demo.sipe.extintores.domain.model;

import java.util.Map;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

/**
 * Parâmetros vigentes da instância: prazos por tipo (meses) e intervalo de inspeção (dias).
 */
public record ParametrosVencimento(Map<TipoAgente, Prazos> prazosPorTipo, int frequenciaInspecaoDias) {

    public record Prazos(int recargaMeses, int testeHidrostaticoMeses) {
    }

    public ParametrosVencimento {
        prazosPorTipo = Map.copyOf(prazosPorTipo);
    }

    public Prazos prazosDe(TipoAgente tipo) {
        Prazos prazos = prazosPorTipo.get(tipo);
        if (prazos == null) {
            throw new IllegalStateException("Sem regra de vencimento para o tipo " + tipo);
        }
        return prazos;
    }
}

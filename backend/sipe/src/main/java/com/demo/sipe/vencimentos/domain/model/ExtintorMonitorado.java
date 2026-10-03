package com.demo.sipe.vencimentos.domain.model;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * Extintor ativo com as datas de vencimento já calculadas pelas regras vigentes.
 */
public record ExtintorMonitorado(UUID id, String codExtintor, String localizacao,
        Map<TipoVencimento, LocalDate> vencimentos) {

    public ExtintorMonitorado {
        vencimentos = Map.copyOf(new EnumMap<>(vencimentos));
    }
}

package com.demo.sipe.inspecoes.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Dados da inspeção já validados e convertidos. {@code dataInspecao} é a hora do aparelho.
 */
public record DadosInspecao(UUID extintorId, OffsetDateTime dataInspecao, String observacaoGeral,
        LocalDate recargaRealizadaEm, LocalDate testeHidrostaticoRealizadoEm, List<RespostaItem> respostas) {

    public DadosInspecao {
        respostas = List.copyOf(respostas);
    }
}

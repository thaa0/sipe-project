package com.demo.sipe.inspecoes.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Pendência offline validada. O extintor ainda não foi localizado: só se sabe o identificador e a origem.
 */
public record DadosSincronizacao(String identificador, OrigemIdentificador origem, OffsetDateTime dataInspecao,
        String observacaoGeral, LocalDate recargaRealizadaEm, LocalDate testeHidrostaticoRealizadoEm,
        List<RespostaItem> respostas) {

    public DadosSincronizacao {
        respostas = List.copyOf(respostas);
    }

    public StatusGeral statusGeral() {
        return StatusGeral.de(respostas.stream().map(RespostaItem::status).toList());
    }
}

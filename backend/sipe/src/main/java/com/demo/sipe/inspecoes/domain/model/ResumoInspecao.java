package com.demo.sipe.inspecoes.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Linha do histórico de inspeções de um extintor (sem itens nem foto).
 */
public record ResumoInspecao(UUID idInspecao, OffsetDateTime dataInspecao, UUID inspetorId, String nomeInspetor,
        StatusGeral statusGeral) {

    public ResumoInspecao comNomeInspetor(String nome) {
        return new ResumoInspecao(idInspecao, dataInspecao, inspetorId, nome, statusGeral);
    }
}

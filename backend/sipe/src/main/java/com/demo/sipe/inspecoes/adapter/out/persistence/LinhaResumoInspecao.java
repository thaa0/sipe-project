package com.demo.sipe.inspecoes.adapter.out.persistence;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Projeção da listagem do histórico: sem foto nem itens, para não carregar os anexos.
 */
record LinhaResumoInspecao(UUID id, OffsetDateTime dataInspecao, UUID inspetorId, String statusGeral) {
}

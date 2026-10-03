package com.demo.sipe.ocorrencias.domain.model;

import java.util.UUID;

/**
 * Dados da ocorrência já validados.
 */
public record DadosOcorrencia(UUID extintorId, TipoOcorrencia tipo, String descricao) {
}

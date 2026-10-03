package com.demo.sipe.ocorrencias.domain.model;

/**
 * Dados da ocorrência como chegaram (texto), antes da validação.
 */
public record DadosBrutosOcorrencia(String extintorId, String tipo, String descricao) {
}

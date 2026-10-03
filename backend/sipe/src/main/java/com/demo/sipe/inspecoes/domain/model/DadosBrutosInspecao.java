package com.demo.sipe.inspecoes.domain.model;

import java.util.List;

/**
 * Dados da inspeção como chegaram (texto), antes da validação. A validação é do domínio e devolve 422 por campo.
 */
public record DadosBrutosInspecao(String extintorId, String dataInspecao, String observacaoGeral,
        String recargaRealizadaEm, String testeHidrostaticoRealizadoEm, List<RespostaBruta> itens) {

    public record RespostaBruta(String itemChecklistId, String status, String observacao) {
    }
}

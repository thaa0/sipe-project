package com.demo.sipe.inspecoes.domain.model;

import java.util.List;

/**
 * Pendência offline como chegou do aparelho (texto), antes da validação.
 */
public record DadosBrutosSincronizacao(String identificadorExtintor, String origemIdentificador, String dataInspecao,
        String observacaoGeral, String recargaRealizadaEm, String testeHidrostaticoRealizadoEm,
        List<DadosBrutosInspecao.RespostaBruta> respostas) {
}

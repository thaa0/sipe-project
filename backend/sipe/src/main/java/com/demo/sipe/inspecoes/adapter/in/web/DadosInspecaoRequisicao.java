package com.demo.sipe.inspecoes.adapter.in.web;

import java.util.List;

import com.demo.sipe.inspecoes.domain.model.DadosBrutosInspecao;

/**
 * Campos como texto: a validação de formato e de obrigatoriedade é do domínio, que devolve 422 por campo.
 */
record DadosInspecaoRequisicao(String extintorId, String dataInspecao, String observacaoGeral,
        String recargaRealizadaEm, String testeHidrostaticoRealizadoEm, List<RespostaRequisicao> itens) {

    record RespostaRequisicao(String itemChecklistId, String status, String observacao) {
    }

    DadosBrutosInspecao paraDados() {
        return new DadosBrutosInspecao(extintorId, dataInspecao, observacaoGeral, recargaRealizadaEm,
                testeHidrostaticoRealizadoEm, itens == null ? null : itens.stream()
                        .map(r -> r == null ? null
                                : new DadosBrutosInspecao.RespostaBruta(r.itemChecklistId(), r.status(),
                                        r.observacao()))
                        .toList());
    }
}

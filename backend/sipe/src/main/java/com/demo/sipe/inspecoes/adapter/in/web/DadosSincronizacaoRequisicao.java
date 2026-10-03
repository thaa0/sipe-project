package com.demo.sipe.inspecoes.adapter.in.web;

import java.util.List;

import com.demo.sipe.inspecoes.domain.model.DadosBrutosInspecao;
import com.demo.sipe.inspecoes.domain.model.DadosBrutosSincronizacao;

/**
 * Pendência offline como o aparelho envia (campos da store Inspecao_Pendente). Validação no domínio (422 por campo).
 */
record DadosSincronizacaoRequisicao(String identificadorExtintor, String origemIdentificador, String dataInspecao,
        String observacaoGeral, String recargaRealizadaEm, String testeHidrostaticoRealizadoEm,
        List<DadosInspecaoRequisicao.RespostaRequisicao> respostas) {

    DadosBrutosSincronizacao paraDados() {
        return new DadosBrutosSincronizacao(identificadorExtintor, origemIdentificador, dataInspecao, observacaoGeral,
                recargaRealizadaEm, testeHidrostaticoRealizadoEm, respostas == null ? null : respostas.stream()
                        .map(r -> r == null ? null
                                : new DadosBrutosInspecao.RespostaBruta(r.itemChecklistId(), r.status(),
                                        r.observacao()))
                        .toList());
    }
}

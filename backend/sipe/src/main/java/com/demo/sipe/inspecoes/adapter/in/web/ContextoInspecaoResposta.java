package com.demo.sipe.inspecoes.adapter.in.web;

import java.util.List;
import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.ContextoInspecao;

/** {@code posicionado}: se o extintor já tem ponto na planta (sem ponto, o Inspetor pode marcar — SIPE-31). */
record ContextoInspecaoResposta(UUID idExtintor, String codExtintor, String tipoAgente, String capacidade,
        String localizacao, boolean posicionado, List<ItemResposta> checklist) {

    record ItemResposta(UUID idItemChecklist, String descricao, int ordem) {
    }

    static ContextoInspecaoResposta de(ContextoInspecao contexto) {
        var e = contexto.extintor();
        return new ContextoInspecaoResposta(e.idExtintor(), e.codExtintor(), e.tipoAgente().getCodigo(),
                e.capacidade(), e.localizacao(), e.posicionado(), contexto.checklist().stream()
                        .map(i -> new ItemResposta(i.idItemChecklist(), i.descricao(), i.ordem())).toList());
    }
}

package com.demo.sipe.inspecoes.adapter.in.web;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.DetalheInspecao;

record DetalheInspecaoResposta(UUID idInspecao, Extintor extintor, Inspetor inspetor, OffsetDateTime dataInspecao,
        String statusGeral, String observacaoGeral, LocalDate recargaRealizadaEm,
        LocalDate testeHidrostaticoRealizadoEm, boolean temFoto, OffsetDateTime criadoEm, List<Item> itens) {

    record Extintor(UUID idExtintor, String codExtintor) {
    }

    record Inspetor(String nome) {
    }

    record Item(UUID idItemChecklist, String descricaoItem, String status, String observacao) {
    }

    static DetalheInspecaoResposta de(DetalheInspecao detalhe) {
        var i = detalhe.inspecao();
        return new DetalheInspecaoResposta(i.getId(), new Extintor(i.getExtintorId(), detalhe.codExtintor()),
                new Inspetor(detalhe.nomeInspetor()), i.getDataInspecao(), i.getStatusGeral().getCodigo(),
                i.getObservacaoGeral(), i.getRecargaRealizadaEm(), i.getTesteHidrostaticoRealizadoEm(),
                i.getFoto().isPresent(), i.getCriadoEm(),
                i.getItens().stream().map(item -> new Item(item.idItemChecklist(), item.descricaoItem(),
                        item.status().getCodigo(), item.observacao())).toList());
    }
}

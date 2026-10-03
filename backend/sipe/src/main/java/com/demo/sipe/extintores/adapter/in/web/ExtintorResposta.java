package com.demo.sipe.extintores.adapter.in.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.extintores.domain.model.Vencimentos;

record ExtintorResposta(UUID idExtintor, String codExtintor, String tipoAgente, String capacidade,
        LocalDate dataFabricacao, LocalDate dataUltimaRecarga, LocalDate dataUltimoTesteHidrostatico,
        LocalDate dataUltimaInspecao, String localizacao, BigDecimal posicaoX, BigDecimal posicaoY, String situacao,
        boolean ativo, OffsetDateTime criadoEm, VencimentosResposta vencimentos) {

    record VencimentosResposta(LocalDate recarga, LocalDate testeHidrostatico, LocalDate inspecao) {

        static VencimentosResposta de(Vencimentos v) {
            return new VencimentosResposta(v.recarga(), v.testeHidrostatico(), v.inspecao());
        }
    }

    static ExtintorResposta de(ExtintorDetalhado detalhado) {
        Extintor e = detalhado.extintor();
        return new ExtintorResposta(e.getId(), e.getCodExtintor(), e.getTipoAgente().getCodigo(), e.getCapacidade(),
                e.getDataFabricacao(), e.getDataUltimaRecarga(), e.getDataUltimoTesteHidrostatico(),
                e.getDataUltimaInspecao(), e.getLocalizacao(), e.getPosicaoX(), e.getPosicaoY(),
                e.getSituacao().getCodigo(), e.isAtivo(), e.getCriadoEm(),
                VencimentosResposta.de(detalhado.vencimentos()));
    }
}

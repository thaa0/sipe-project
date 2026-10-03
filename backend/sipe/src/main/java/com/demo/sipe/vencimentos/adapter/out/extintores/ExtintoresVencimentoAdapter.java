package com.demo.sipe.vencimentos.adapter.out.extintores;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.demo.sipe.extintores.application.port.in.AcompanharVencimentosUseCase;
import com.demo.sipe.vencimentos.application.port.out.ExtintoresVencimentoPort;
import com.demo.sipe.vencimentos.domain.model.ExtintorMonitorado;
import com.demo.sipe.vencimentos.domain.model.TipoVencimento;

@Component
class ExtintoresVencimentoAdapter implements ExtintoresVencimentoPort {

    private final AcompanharVencimentosUseCase acompanharVencimentos;

    ExtintoresVencimentoAdapter(AcompanharVencimentosUseCase acompanharVencimentos) {
        this.acompanharVencimentos = acompanharVencimentos;
    }

    @Override
    public int recalcularSituacoes() {
        return acompanharVencimentos.recalcularSituacoes();
    }

    @Override
    public List<ExtintorMonitorado> ativos() {
        return acompanharVencimentos.ativosComVencimentos().stream().map(d -> new ExtintorMonitorado(
                d.extintor().getId(), d.extintor().getCodExtintor(), d.extintor().getLocalizacao(),
                Map.of(TipoVencimento.RECARGA, d.vencimentos().recarga(),
                        TipoVencimento.TESTE_HIDROSTATICO, d.vencimentos().testeHidrostatico(),
                        TipoVencimento.INSPECAO, d.vencimentos().inspecao())))
                .toList();
    }
}

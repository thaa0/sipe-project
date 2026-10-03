package com.demo.sipe.extintores.adapter.out.configuracao;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.in.ConsultarRegrasVencimentoUseCase;
import com.demo.sipe.configuracao.domain.model.RegraVencimento;
import com.demo.sipe.configuracao.domain.model.TipoAgente;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.model.ParametrosVencimento;

/**
 * Busca no módulo de configuração os prazos por tipo e o intervalo de inspeção vigentes.
 */
@Component
class ParametrosVencimentoAdapter implements ParametrosVencimentoPort {

    private final ConsultarRegrasVencimentoUseCase regras;
    private final ConsultarConfiguracaoUseCase configuracao;

    ParametrosVencimentoAdapter(ConsultarRegrasVencimentoUseCase regras, ConsultarConfiguracaoUseCase configuracao) {
        this.regras = regras;
        this.configuracao = configuracao;
    }

    @Override
    public ParametrosVencimento vigentes() {
        Map<TipoAgente, ParametrosVencimento.Prazos> prazos = regras.listar().stream()
                .collect(Collectors.toMap(RegraVencimento::getTipoAgente, regra -> new ParametrosVencimento.Prazos(
                        regra.getPrazoRecargaMeses(), regra.getPrazoTesteHidrostaticoMeses())));
        return new ParametrosVencimento(prazos, configuracao.consultar().getFrequenciaInspecaoDias());
    }
}

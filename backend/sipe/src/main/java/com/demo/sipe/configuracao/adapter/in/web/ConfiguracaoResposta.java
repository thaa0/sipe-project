package com.demo.sipe.configuracao.adapter.in.web;

import java.time.OffsetDateTime;

import com.demo.sipe.configuracao.domain.model.Configuracao;

record ConfiguracaoResposta(int frequenciaInspecaoDias, int diasAntecedenciaAlerta, OffsetDateTime atualizadoEm) {

    static ConfiguracaoResposta de(Configuracao configuracao) {
        return new ConfiguracaoResposta(configuracao.getFrequenciaInspecaoDias(),
                configuracao.getDiasAntecedenciaAlerta(), configuracao.getAtualizadoEm());
    }
}

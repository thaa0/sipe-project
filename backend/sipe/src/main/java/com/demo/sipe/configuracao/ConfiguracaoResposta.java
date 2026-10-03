package com.demo.sipe.configuracao;

import java.time.OffsetDateTime;

public record ConfiguracaoResposta(int frequenciaInspecaoDias, int diasAntecedenciaAlerta,
        OffsetDateTime atualizadoEm) {

    static ConfiguracaoResposta de(Configuracao configuracao) {
        return new ConfiguracaoResposta(configuracao.getFrequenciaInspecaoDias(),
                configuracao.getDiasAntecedenciaAlerta(), configuracao.getAtualizadoEm());
    }
}

package com.demo.sipe.configuracao.adapter.in.web;

import java.util.UUID;

import com.demo.sipe.configuracao.domain.model.RegraVencimento;

record RegraVencimentoResposta(UUID idRegra, String tipoAgente, int prazoRecargaMeses,
        int prazoTesteHidrostaticoMeses) {

    static RegraVencimentoResposta de(RegraVencimento regra) {
        return new RegraVencimentoResposta(regra.getId(), regra.getTipoAgente().getCodigo(),
                regra.getPrazoRecargaMeses(), regra.getPrazoTesteHidrostaticoMeses());
    }
}

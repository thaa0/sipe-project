package com.demo.sipe.configuracao.application.port.in;

import com.demo.sipe.configuracao.domain.model.RegraVencimento;
import com.demo.sipe.configuracao.domain.model.TipoAgente;

public interface AtualizarRegraVencimentoUseCase {

    RegraVencimento atualizar(AtualizarRegraComando comando);

    record AtualizarRegraComando(TipoAgente tipoAgente, int prazoRecargaMeses, int prazoTesteHidrostaticoMeses) {
    }
}

package com.demo.sipe.vencimentos.domain.model;

import java.time.LocalDate;

/**
 * Alerta que entra no e-mail desta execução.
 */
public record AlertaPendente(ExtintorMonitorado extintor, TipoVencimento tipo, FaseAlerta fase,
        LocalDate dataVencimento) {

    public ChaveAlerta chave() {
        return new ChaveAlerta(extintor.id(), tipo, fase, dataVencimento);
    }
}

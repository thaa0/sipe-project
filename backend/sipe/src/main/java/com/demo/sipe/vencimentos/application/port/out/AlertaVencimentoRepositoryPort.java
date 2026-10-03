package com.demo.sipe.vencimentos.application.port.out;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Set;

import com.demo.sipe.vencimentos.domain.model.ChaveAlerta;

public interface AlertaVencimentoRepositoryPort {

    Set<ChaveAlerta> chavesRegistradas();

    /** Grava os alertas enviados (Alerta_Vencimento), todos com o mesmo instante de envio. */
    void registrar(Collection<ChaveAlerta> alertas, OffsetDateTime enviadoEm);
}

package com.demo.sipe.configuracao.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.configuracao.domain.exception.RegraVencimentoInvalidaException;

/**
 * Prazos de recarga e de teste hidrostático (em meses) de um tipo de agente. Uma regra por tipo.
 */
public final class RegraVencimento {

    public static final int PRAZO_MINIMO_MESES = 1;

    private final UUID id;
    private final TipoAgente tipoAgente;
    private int prazoRecargaMeses;
    private int prazoTesteHidrostaticoMeses;

    private RegraVencimento(UUID id, TipoAgente tipoAgente, int prazoRecargaMeses, int prazoTesteHidrostaticoMeses) {
        this.id = Objects.requireNonNull(id);
        this.tipoAgente = Objects.requireNonNull(tipoAgente);
        this.prazoRecargaMeses = prazoRecargaMeses;
        this.prazoTesteHidrostaticoMeses = prazoTesteHidrostaticoMeses;
    }

    public static RegraVencimento reconstituir(UUID id, TipoAgente tipoAgente, int prazoRecargaMeses,
            int prazoTesteHidrostaticoMeses) {
        return new RegraVencimento(id, tipoAgente, prazoRecargaMeses, prazoTesteHidrostaticoMeses);
    }

    public void alterarPrazos(int prazoRecargaMeses, int prazoTesteHidrostaticoMeses) {
        List<DetalheErro> problemas = new ArrayList<>();
        if (prazoRecargaMeses < PRAZO_MINIMO_MESES) {
            problemas.add(new DetalheErro("prazo_recarga_meses", "O prazo de recarga deve ser de pelo menos 1 mês."));
        }
        if (prazoTesteHidrostaticoMeses < PRAZO_MINIMO_MESES) {
            problemas.add(new DetalheErro("prazo_teste_hidrostatico_meses",
                    "O prazo do teste hidrostático deve ser de pelo menos 1 mês."));
        }
        if (!problemas.isEmpty()) {
            throw new RegraVencimentoInvalidaException(problemas);
        }
        this.prazoRecargaMeses = prazoRecargaMeses;
        this.prazoTesteHidrostaticoMeses = prazoTesteHidrostaticoMeses;
    }

    public UUID getId() {
        return id;
    }

    public TipoAgente getTipoAgente() {
        return tipoAgente;
    }

    public int getPrazoRecargaMeses() {
        return prazoRecargaMeses;
    }

    public int getPrazoTesteHidrostaticoMeses() {
        return prazoTesteHidrostaticoMeses;
    }
}

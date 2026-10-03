package com.demo.sipe.configuracao.domain.model;

import java.util.Optional;

/**
 * Tipos de agente extintor do MVP (Fonte §3.1).
 */
public enum TipoAgente {

    PO_QUIMICO("po_quimico"),
    AGUA("agua"),
    CO2("co2");

    private final String codigo;

    TipoAgente(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public static Optional<TipoAgente> deCodigo(String codigo) {
        for (TipoAgente tipo : values()) {
            if (tipo.codigo.equals(codigo)) {
                return Optional.of(tipo);
            }
        }
        return Optional.empty();
    }
}

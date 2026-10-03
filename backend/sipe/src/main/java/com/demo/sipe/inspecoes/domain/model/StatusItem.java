package com.demo.sipe.inspecoes.domain.model;

import java.util.Optional;

/**
 * Resposta de um item do checklist na inspeção.
 */
public enum StatusItem {

    CONFORME("conforme"),
    NAO_CONFORME("nao_conforme"),
    NAO_APLICAVEL("nao_aplicavel");

    private final String codigo;

    StatusItem(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public static Optional<StatusItem> deCodigo(String codigo) {
        for (StatusItem status : values()) {
            if (status.codigo.equals(codigo)) {
                return Optional.of(status);
            }
        }
        return Optional.empty();
    }
}

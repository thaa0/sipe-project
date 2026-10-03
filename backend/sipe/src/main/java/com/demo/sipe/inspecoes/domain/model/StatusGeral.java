package com.demo.sipe.inspecoes.domain.model;

import java.util.Collection;
import java.util.Optional;

/**
 * Resultado da inspeção, calculado no servidor a partir das respostas.
 */
public enum StatusGeral {

    CONFORME("conforme"),
    NAO_CONFORME("nao_conforme");

    private final String codigo;

    StatusGeral(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    /** Não conforme se algum item for não conforme; senão conforme ("não aplicável" não pesa). */
    public static StatusGeral de(Collection<StatusItem> respostas) {
        return respostas.contains(StatusItem.NAO_CONFORME) ? NAO_CONFORME : CONFORME;
    }

    public static Optional<StatusGeral> deCodigo(String codigo) {
        for (StatusGeral status : values()) {
            if (status.codigo.equals(codigo)) {
                return Optional.of(status);
            }
        }
        return Optional.empty();
    }
}

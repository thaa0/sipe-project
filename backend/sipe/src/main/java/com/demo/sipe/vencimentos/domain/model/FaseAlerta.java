package com.demo.sipe.vencimentos.domain.model;

/**
 * Antecipado: dentro da antecedência configurada; vencido: aviso único depois do vencimento.
 */
public enum FaseAlerta {

    ANTECIPADO("antecipado"),
    VENCIDO("vencido");

    private final String codigo;

    FaseAlerta(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public static FaseAlerta deCodigo(String codigo) {
        for (FaseAlerta fase : values()) {
            if (fase.codigo.equals(codigo)) {
                return fase;
            }
        }
        throw new IllegalArgumentException("Fase de alerta: " + codigo);
    }
}

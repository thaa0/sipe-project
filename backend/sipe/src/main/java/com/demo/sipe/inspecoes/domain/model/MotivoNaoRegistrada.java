package com.demo.sipe.inspecoes.domain.model;

/**
 * Por que uma inspeção offline não foi gravada na sincronização (Fonte §3.4).
 */
public enum MotivoNaoRegistrada {

    INEXISTENTE("inexistente"),
    DESATIVADO("desativado");

    private final String codigo;

    MotivoNaoRegistrada(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}

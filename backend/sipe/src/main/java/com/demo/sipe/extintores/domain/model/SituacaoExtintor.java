package com.demo.sipe.extintores.domain.model;

import java.util.Optional;

public enum SituacaoExtintor {

    EM_DIA("em_dia"),
    VENCIDO("vencido"),
    PENDENTE_RECARGA("pendente_recarga");

    private final String codigo;

    SituacaoExtintor(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public static Optional<SituacaoExtintor> deCodigo(String codigo) {
        for (SituacaoExtintor situacao : values()) {
            if (situacao.codigo.equals(codigo)) {
                return Optional.of(situacao);
            }
        }
        return Optional.empty();
    }
}

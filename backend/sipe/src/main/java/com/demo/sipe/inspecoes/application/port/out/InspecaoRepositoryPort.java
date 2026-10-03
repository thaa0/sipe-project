package com.demo.sipe.inspecoes.application.port.out;

import com.demo.sipe.inspecoes.domain.model.Inspecao;

public interface InspecaoRepositoryPort {

    /** Grava a inspeção com seus itens. Só inserção: inspeções são imutáveis. */
    void salvar(Inspecao inspecao);
}

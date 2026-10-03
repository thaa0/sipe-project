package com.demo.sipe.inspecoes.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Resposta do Inspetor a um item do checklist (observação opcional).
 */
public record RespostaItem(UUID idItemChecklist, StatusItem status, String observacao) {

    public RespostaItem {
        Objects.requireNonNull(idItemChecklist);
        Objects.requireNonNull(status);
    }
}

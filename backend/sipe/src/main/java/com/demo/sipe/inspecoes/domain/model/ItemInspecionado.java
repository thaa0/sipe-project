package com.demo.sipe.inspecoes.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Item gravado na inspeção, com o texto do item na época do registro ({@code descricaoItem}): editar ou desativar
 * o item depois não altera o histórico.
 */
public record ItemInspecionado(UUID idInspecaoItem, UUID idItemChecklist, String descricaoItem, StatusItem status,
        String observacao) {

    public ItemInspecionado {
        Objects.requireNonNull(idInspecaoItem);
        Objects.requireNonNull(idItemChecklist);
        Objects.requireNonNull(descricaoItem);
        Objects.requireNonNull(status);
    }
}

package com.demo.sipe.inspecoes.domain.model;

import java.util.UUID;

/**
 * Item ativo do checklist, como aparece no formulário (a inspeção guardará o texto da época).
 */
public record ItemDoChecklist(UUID idItemChecklist, String descricao, int ordem) {
}

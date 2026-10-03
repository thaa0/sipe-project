package com.demo.sipe.checklist.application.port.in;

import java.util.UUID;

import com.demo.sipe.checklist.domain.model.ItemChecklist;

public interface AlterarSituacaoItemChecklistUseCase {

    /** Desativa ou reativa (reativado volta no fim da lista). Idempotente. */
    ItemChecklist alterar(UUID idItem, Boolean ativo);
}

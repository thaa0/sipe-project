package com.demo.sipe.checklist.application.port.in;

import java.util.UUID;

import com.demo.sipe.checklist.domain.model.ItemChecklist;

public interface EditarItemChecklistUseCase {

    ItemChecklist editar(UUID idItem, String descricao);
}

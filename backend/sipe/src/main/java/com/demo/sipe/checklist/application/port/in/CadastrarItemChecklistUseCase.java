package com.demo.sipe.checklist.application.port.in;

import com.demo.sipe.checklist.domain.model.ItemChecklist;

public interface CadastrarItemChecklistUseCase {

    /** Cria o item ativo, no fim da lista. */
    ItemChecklist cadastrar(String descricao);
}

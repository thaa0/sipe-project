package com.demo.sipe.checklist.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.checklist.domain.model.ItemChecklist;

public interface ItemChecklistRepositoryPort {

    /** Itens em ordem crescente de exibição. */
    List<ItemChecklist> listar(boolean somenteAtivos);

    Optional<ItemChecklist> buscarPorId(UUID idItem);

    /** Maior ordem em uso (0 se não houver itens). */
    int maiorOrdem();

    ItemChecklist salvar(ItemChecklist item);

    void salvarTodos(List<ItemChecklist> itens);
}

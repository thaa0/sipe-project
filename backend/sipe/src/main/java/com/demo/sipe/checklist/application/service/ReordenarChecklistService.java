package com.demo.sipe.checklist.application.service;

import java.util.List;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.checklist.application.port.in.ReordenarChecklistUseCase;
import com.demo.sipe.checklist.application.port.out.ItemChecklistRepositoryPort;
import com.demo.sipe.checklist.domain.model.OrdenacaoChecklist;

public class ReordenarChecklistService implements ReordenarChecklistUseCase {

    private final ItemChecklistRepositoryPort itens;

    public ReordenarChecklistService(ItemChecklistRepositoryPort itens) {
        this.itens = itens;
    }

    @Override
    @Transactional
    public void reordenar(List<UUID> idsAtivosEmOrdem) {
        itens.salvarTodos(OrdenacaoChecklist.reordenar(itens.listar(false), idsAtivosEmOrdem));
    }
}

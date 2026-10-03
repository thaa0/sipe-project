package com.demo.sipe.checklist.application.service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.checklist.application.port.in.ListarItensChecklistUseCase;
import com.demo.sipe.checklist.application.port.out.ItemChecklistRepositoryPort;
import com.demo.sipe.checklist.domain.exception.ListagemChecklistNaoPermitidaException;
import com.demo.sipe.checklist.domain.model.ItemChecklist;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

public class ListarItensChecklistService implements ListarItensChecklistUseCase {

    private final ItemChecklistRepositoryPort itens;

    public ListarItensChecklistService(ItemChecklistRepositoryPort itens) {
        this.itens = itens;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemChecklist> listar(boolean somenteAtivos, Perfil solicitante) {
        if (solicitante == Perfil.INSPETOR && !somenteAtivos) {
            throw new ListagemChecklistNaoPermitidaException();
        }
        return itens.listar(somenteAtivos);
    }
}

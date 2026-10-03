package com.demo.sipe.checklist.application.service;

import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.checklist.application.port.in.EditarItemChecklistUseCase;
import com.demo.sipe.checklist.application.port.out.ItemChecklistRepositoryPort;
import com.demo.sipe.checklist.domain.exception.ItemChecklistNaoEncontradoException;
import com.demo.sipe.checklist.domain.model.ItemChecklist;
import com.demo.sipe.checklist.domain.model.RegrasDescricaoItem;

public class EditarItemChecklistService implements EditarItemChecklistUseCase {

    private final ItemChecklistRepositoryPort itens;
    private final RegrasDescricaoItem regras;

    public EditarItemChecklistService(ItemChecklistRepositoryPort itens, RegrasDescricaoItem regras) {
        this.itens = itens;
        this.regras = regras;
    }

    @Override
    @Transactional
    public ItemChecklist editar(UUID idItem, String descricao) {
        String validada = regras.validar(descricao);
        ItemChecklist item = itens.buscarPorId(idItem).orElseThrow(ItemChecklistNaoEncontradoException::new);
        return itens.salvar(item.comDescricao(validada));
    }
}

package com.demo.sipe.checklist.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.checklist.application.port.in.CadastrarItemChecklistUseCase;
import com.demo.sipe.checklist.application.port.out.ItemChecklistRepositoryPort;
import com.demo.sipe.checklist.domain.model.ItemChecklist;
import com.demo.sipe.checklist.domain.model.RegrasDescricaoItem;

public class CadastrarItemChecklistService implements CadastrarItemChecklistUseCase {

    private final ItemChecklistRepositoryPort itens;
    private final RegrasDescricaoItem regras;
    private final Clock relogio;

    public CadastrarItemChecklistService(ItemChecklistRepositoryPort itens, RegrasDescricaoItem regras, Clock relogio) {
        this.itens = itens;
        this.regras = regras;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public ItemChecklist cadastrar(String descricao) {
        String validada = regras.validar(descricao);
        return itens.salvar(ItemChecklist.novo(validada, itens.maiorOrdem() + 1, OffsetDateTime.now(relogio)));
    }
}

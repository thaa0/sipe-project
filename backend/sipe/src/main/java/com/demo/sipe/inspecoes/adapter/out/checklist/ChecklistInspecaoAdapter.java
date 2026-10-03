package com.demo.sipe.inspecoes.adapter.out.checklist;

import java.util.List;

import org.springframework.stereotype.Component;

import com.demo.sipe.checklist.application.port.in.ListarItensChecklistUseCase;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.inspecoes.application.port.out.ChecklistInspecaoPort;
import com.demo.sipe.inspecoes.domain.model.ItemDoChecklist;

@Component
class ChecklistInspecaoAdapter implements ChecklistInspecaoPort {

    private final ListarItensChecklistUseCase listarItens;

    ChecklistInspecaoAdapter(ListarItensChecklistUseCase listarItens) {
        this.listarItens = listarItens;
    }

    @Override
    public List<ItemDoChecklist> itensAtivos() {
        return listarItens.listar(true, Perfil.INSPETOR).stream()
                .map(item -> new ItemDoChecklist(item.getId(), item.getDescricao(), item.getOrdem()))
                .toList();
    }
}

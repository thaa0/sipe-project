package com.demo.sipe.checklist.application.port.in;

import java.util.List;

import com.demo.sipe.checklist.domain.model.ItemChecklist;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

public interface ListarItensChecklistUseCase {

    /**
     * Itens em ordem de exibição. O Inspetor só pode pedir os ativos.
     */
    List<ItemChecklist> listar(boolean somenteAtivos, Perfil solicitante);
}

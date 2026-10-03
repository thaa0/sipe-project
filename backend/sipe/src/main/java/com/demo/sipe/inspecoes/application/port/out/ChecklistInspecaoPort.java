package com.demo.sipe.inspecoes.application.port.out;

import java.util.List;

import com.demo.sipe.inspecoes.domain.model.ItemDoChecklist;

public interface ChecklistInspecaoPort {

    /** Itens ativos, na ordem de exibição. */
    List<ItemDoChecklist> itensAtivos();
}

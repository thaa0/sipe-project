package com.demo.sipe.inspecoes.application.port.out;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.ItemDoChecklist;

public interface ChecklistInspecaoPort {

    /** Itens ativos, na ordem de exibição. */
    List<ItemDoChecklist> itensAtivos();

    /** Posição de cada item no checklist, incluindo os desativados (itens nunca são apagados). */
    Map<UUID, Integer> ordemDeTodosOsItens();

    /** Texto atual de todos os itens, inclusive os desativados (itens nunca são apagados). */
    Map<UUID, String> descricaoDeTodosOsItens();
}

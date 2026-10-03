package com.demo.sipe.checklist.adapter.in.web;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.demo.sipe.checklist.domain.model.ItemChecklist;

record ItemChecklistResposta(UUID idItemChecklist, String descricao, int ordem, boolean ativo,
        OffsetDateTime criadoEm) {

    static ItemChecklistResposta de(ItemChecklist item) {
        return new ItemChecklistResposta(item.getId(), item.getDescricao(), item.getOrdem(), item.isAtivo(),
                item.getCriadoEm());
    }
}

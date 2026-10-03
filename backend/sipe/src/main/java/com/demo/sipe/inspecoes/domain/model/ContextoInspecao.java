package com.demo.sipe.inspecoes.domain.model;

import java.util.List;

/**
 * Tudo que o Inspetor precisa para preencher a inspeção de um extintor.
 */
public record ContextoInspecao(ExtintorInspecionavel extintor, List<ItemDoChecklist> checklist) {

    public ContextoInspecao {
        checklist = List.copyOf(checklist);
    }
}

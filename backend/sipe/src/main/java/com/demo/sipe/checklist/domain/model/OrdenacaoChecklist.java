package com.demo.sipe.checklist.domain.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.demo.sipe.checklist.domain.exception.OrdemInvalidaException;

/**
 * Reordenação do checklist: a lista recebida deve ter exatamente os itens ativos, sem repetição.
 * Os ativos ficam nas posições 1..n e os inativos vêm depois, mantendo a ordem relativa entre eles.
 */
public final class OrdenacaoChecklist {

    private OrdenacaoChecklist() {
    }

    public static List<ItemChecklist> reordenar(List<ItemChecklist> todos, List<UUID> idsAtivosEmOrdem) {
        if (idsAtivosEmOrdem == null) {
            throw new OrdemInvalidaException("Informe a lista de itens na nova ordem.");
        }
        Map<UUID, ItemChecklist> ativos = todos.stream().filter(ItemChecklist::isAtivo)
                .collect(Collectors.toMap(ItemChecklist::getId, Function.identity()));
        Set<UUID> recebidos = new HashSet<>(idsAtivosEmOrdem);
        if (recebidos.size() != idsAtivosEmOrdem.size()) {
            throw new OrdemInvalidaException("A lista tem itens repetidos.");
        }
        if (!recebidos.equals(ativos.keySet())) {
            throw new OrdemInvalidaException("A lista deve conter todos os itens ativos, e somente eles.");
        }

        List<ItemChecklist> resultado = new ArrayList<>();
        for (UUID id : idsAtivosEmOrdem) {
            resultado.add(ativos.get(id).naOrdem(resultado.size() + 1));
        }
        todos.stream().filter(item -> !item.isAtivo())
                .sorted(Comparator.comparingInt(ItemChecklist::getOrdem))
                .forEach(item -> resultado.add(item.naOrdem(resultado.size() + 1)));
        return resultado;
    }
}

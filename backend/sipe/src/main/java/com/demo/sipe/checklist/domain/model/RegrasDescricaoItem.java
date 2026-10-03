package com.demo.sipe.checklist.domain.model;

import com.demo.sipe.checklist.domain.exception.DescricaoItemInvalidaException;

/**
 * Validação da descrição de um item: obrigatória, sem espaços nas pontas e com tamanho máximo configurável.
 */
public final class RegrasDescricaoItem {

    private final int tamanhoMaximo;

    public RegrasDescricaoItem(int tamanhoMaximo) {
        this.tamanhoMaximo = tamanhoMaximo;
    }

    /** Devolve a descrição normalizada ou lança DescricaoItemInvalidaException. */
    public String validar(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new DescricaoItemInvalidaException("A descrição do item é obrigatória.");
        }
        String normalizada = descricao.trim();
        if (normalizada.length() > tamanhoMaximo) {
            throw new DescricaoItemInvalidaException(
                    "A descrição deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
        return normalizada;
    }
}

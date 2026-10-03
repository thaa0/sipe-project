package com.demo.sipe.compartilhado.domain.paginacao;

import java.util.List;
import java.util.function.Function;

/**
 * Uma página de resultados e o total de itens que atendem à consulta.
 */
public record Pagina<T>(List<T> itens, int numero, int tamanho, long total) {

    public Pagina {
        itens = List.copyOf(itens);
    }

    public int totalPaginas() {
        return (int) Math.max(1, (total + tamanho - 1) / tamanho);
    }

    public <R> Pagina<R> map(Function<T, R> conversor) {
        return new Pagina<>(itens.stream().map(conversor).toList(), numero, tamanho, total);
    }
}

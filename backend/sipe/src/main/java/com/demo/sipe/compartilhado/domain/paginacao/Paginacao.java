package com.demo.sipe.compartilhado.domain.paginacao;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

/**
 * Página pedida: número a partir de 1 e tamanho entre 1 e {@value #TAMANHO_MAXIMO}.
 */
public record Paginacao(int numero, int tamanho) {

    public static final int TAMANHO_PADRAO = 20;
    public static final int TAMANHO_MAXIMO = 100;

    public Paginacao {
        if (numero < 1) {
            throw invalida("page", "A página começa em 1.");
        }
        if (tamanho < 1 || tamanho > TAMANHO_MAXIMO) {
            throw invalida("size", "O tamanho da página deve ficar entre 1 e " + TAMANHO_MAXIMO + ".");
        }
    }

    public int deslocamento() {
        return (numero - 1) * tamanho;
    }

    private static RegraNegocioException invalida(String campo, String mensagem) {
        return new RegraNegocioException("PAGINACAO_INVALIDA", mensagem, List.of(new DetalheErro(campo, mensagem)));
    }
}

package com.demo.sipe.compartilhado.erro;

/**
 * Detalhe de um erro, normalmente associado a um campo da requisição.
 */
public record DetalheErro(String campo, String mensagem) {
}

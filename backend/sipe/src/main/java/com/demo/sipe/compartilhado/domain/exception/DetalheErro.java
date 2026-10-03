package com.demo.sipe.compartilhado.domain.exception;

/**
 * Detalhe de um erro, normalmente associado a um campo.
 */
public record DetalheErro(String campo, String mensagem) {
}

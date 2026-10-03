package com.demo.sipe.compartilhado.domain.exception;

/**
 * Detalhe de um erro, normalmente associado a um campo. Em arquivos (ex.: planilha), também indica a linha.
 */
public record DetalheErro(String campo, String mensagem, Integer linha) {

    public DetalheErro(String campo, String mensagem) {
        this(campo, mensagem, null);
    }

    public DetalheErro naLinha(int numero) {
        return new DetalheErro(campo, mensagem, numero);
    }
}

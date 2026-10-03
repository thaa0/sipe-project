package com.demo.sipe.compartilhado.domain.exception;

import java.util.List;

/**
 * Base das exceções de domínio e de aplicação. Não conhece HTTP: cada adaptador de entrada traduz o tipo
 * da exceção para o seu protocolo.
 */
public abstract class DominioException extends RuntimeException {

    private final String codigo;
    private final List<DetalheErro> detalhes;

    protected DominioException(String codigo, String mensagem, List<DetalheErro> detalhes) {
        super(mensagem);
        this.codigo = codigo;
        this.detalhes = List.copyOf(detalhes);
    }

    public String getCodigo() {
        return codigo;
    }

    public List<DetalheErro> getDetalhes() {
        return detalhes;
    }
}

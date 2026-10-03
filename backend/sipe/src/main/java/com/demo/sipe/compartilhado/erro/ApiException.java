package com.demo.sipe.compartilhado.erro;

import java.util.List;

import org.springframework.http.HttpStatus;

/**
 * Exceção base dos módulos. O manipulador global a converte no formato de erro padrão.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;
    private final List<DetalheErro> detalhes;

    public ApiException(HttpStatus status, String codigo, String mensagem) {
        this(status, codigo, mensagem, List.of());
    }

    public ApiException(HttpStatus status, String codigo, String mensagem, List<DetalheErro> detalhes) {
        super(mensagem);
        this.status = status;
        this.codigo = codigo;
        this.detalhes = List.copyOf(detalhes);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCodigo() {
        return codigo;
    }

    public List<DetalheErro> getDetalhes() {
        return detalhes;
    }
}

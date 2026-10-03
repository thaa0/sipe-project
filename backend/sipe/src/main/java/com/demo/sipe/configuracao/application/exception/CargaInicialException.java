package com.demo.sipe.configuracao.application.exception;

import java.util.List;

/**
 * Falha da carga inicial por valores ausentes ou inválidos. Interrompe a subida da API.
 */
public class CargaInicialException extends RuntimeException {

    private final List<String> problemas;

    public CargaInicialException(List<String> problemas) {
        super("Carga inicial não pôde ser executada: " + String.join("; ", problemas));
        this.problemas = List.copyOf(problemas);
    }

    public List<String> getProblemas() {
        return problemas;
    }
}

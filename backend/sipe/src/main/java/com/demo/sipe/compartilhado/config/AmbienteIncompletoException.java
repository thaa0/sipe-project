package com.demo.sipe.compartilhado.config;

import java.util.List;

/**
 * Variáveis de ambiente obrigatórias em produção que não foram definidas.
 */
public class AmbienteIncompletoException extends RuntimeException {

    private final List<String> ausentes;

    public AmbienteIncompletoException(List<String> ausentes) {
        super("Variáveis de ambiente obrigatórias ausentes: " + String.join(", ", ausentes));
        this.ausentes = List.copyOf(ausentes);
    }

    public List<String> getAusentes() {
        return ausentes;
    }
}

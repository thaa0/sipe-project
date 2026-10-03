package com.demo.sipe.usuarios;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Perfis independentes (sem herança). O código é o valor gravado no banco e exposto na API.
 */
public enum Perfil {

    ADMIN("admin"),
    GESTOR("gestor"),
    INSPETOR("inspetor");

    private final String codigo;

    Perfil(String codigo) {
        this.codigo = codigo;
    }

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    public static Perfil deCodigo(String codigo) {
        for (Perfil perfil : values()) {
            if (perfil.codigo.equals(codigo)) {
                return perfil;
            }
        }
        throw new IllegalArgumentException("Perfil desconhecido: " + codigo);
    }
}

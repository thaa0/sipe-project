package com.demo.sipe.compartilhado.domain.acesso;

/**
 * Perfis independentes (sem herança). O código é o valor usado na persistência e na API.
 */
public enum Perfil {

    ADMIN("admin"),
    GESTOR("gestor"),
    INSPETOR("inspetor");

    private final String codigo;

    Perfil(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    /**
     * Hierarquia de criação e gestão (Fonte §2): Admin gerencia Gestores e Gestor gerencia Inspetores.
     */
    public boolean gerencia(Perfil outro) {
        return (this == ADMIN && outro == GESTOR) || (this == GESTOR && outro == INSPETOR);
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

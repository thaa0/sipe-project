package com.demo.sipe.vencimentos.domain.model;

/**
 * O que vence num extintor (Fonte §3.1).
 */
public enum TipoVencimento {

    RECARGA("recarga", "Recarga"),
    TESTE_HIDROSTATICO("teste_hidrostatico", "Teste hidrostático"),
    INSPECAO("inspecao", "Inspeção");

    private final String codigo;
    private final String nome;

    TipoVencimento(String codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public static TipoVencimento deCodigo(String codigo) {
        for (TipoVencimento tipo : values()) {
            if (tipo.codigo.equals(codigo)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de vencimento: " + codigo);
    }
}

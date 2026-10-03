package com.demo.sipe.inspecoes.domain.model;

import java.util.Optional;

/**
 * Como o extintor foi identificado offline (Fonte §8): UUID lido no QR ou código digitado pelo Inspetor.
 */
public enum OrigemIdentificador {

    QR_ID("qr_id", "QR"),
    COD_MANUAL("cod_manual", "digitado");

    private final String codigo;
    private final String nome;

    OrigemIdentificador(String codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    public String getCodigo() {
        return codigo;
    }

    /** Para pessoas (e-mail): "QR" ou "digitado". */
    public String getNome() {
        return nome;
    }

    public static Optional<OrigemIdentificador> deCodigo(String codigo) {
        for (OrigemIdentificador origem : values()) {
            if (origem.codigo.equals(codigo)) {
                return Optional.of(origem);
            }
        }
        return Optional.empty();
    }
}

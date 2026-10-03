package com.demo.sipe.qretiquetas.domain.model;

import java.util.Objects;

/**
 * Etiqueta de um extintor: QR com o UUID (PNG) e o código do campus legível.
 */
public record Etiqueta(String codExtintor, byte[] qrPng) {

    public Etiqueta {
        Objects.requireNonNull(codExtintor);
        qrPng = qrPng.clone();
    }

    @Override
    public byte[] qrPng() {
        return qrPng.clone();
    }
}

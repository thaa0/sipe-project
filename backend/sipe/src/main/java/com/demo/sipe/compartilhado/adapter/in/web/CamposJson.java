package com.demo.sipe.compartilhado.adapter.in.web;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Function;

import tools.jackson.databind.JsonNode;

/**
 * Leitura de campos numéricos de um corpo JSON com erro de regra (422) indicando o campo, em vez do 400 genérico
 * que a desserialização direta daria para texto ou decimal.
 */
public final class CamposJson {

    private CamposJson() {
    }

    /**
     * Inteiro opcional: ausente → vazio; presente e inteiro → valor; qualquer outra coisa (texto, decimal, null)
     * → exceção criada a partir do nome do campo.
     */
    public static Optional<Integer> inteiroOpcional(JsonNode corpo, String campo,
            Function<String, ? extends RuntimeException> erro) {
        if (corpo == null || !corpo.isObject() || !corpo.has(campo)) {
            return Optional.empty();
        }
        JsonNode valor = corpo.get(campo);
        if (!valor.isIntegralNumber() || !valor.canConvertToInt()) {
            throw erro.apply(campo);
        }
        return Optional.of(valor.intValue());
    }

    /** Inteiro obrigatório: ausente também é erro. */
    public static int inteiroObrigatorio(JsonNode corpo, String campo,
            Function<String, ? extends RuntimeException> erro) {
        return inteiroOpcional(corpo, campo, erro).orElseThrow(() -> erro.apply(campo));
    }

    /** Número (inteiro ou decimal) obrigatório; texto, null ou ausente → exceção do campo. */
    public static BigDecimal decimalObrigatorio(JsonNode corpo, String campo,
            Function<String, ? extends RuntimeException> erro) {
        if (corpo == null || !corpo.isObject() || !corpo.has(campo) || !corpo.get(campo).isNumber()) {
            throw erro.apply(campo);
        }
        return corpo.get(campo).decimalValue();
    }
}

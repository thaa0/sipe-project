package com.demo.sipe.compartilhado.adapter.in.web;

import java.util.List;
import java.util.function.Function;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Lê a parte JSON ({@code dados}) de um envio multipart com foto. Aceita qualquer Content-Type de parte; JSON
 * malformado vira erro de regra (422) indicando o campo {@code dados}, no lugar do 400 genérico.
 */
public final class ParteJson {

    private ParteJson() {
    }

    public static <T> T ler(JsonMapper jsonMapper, String conteudo, Class<T> tipo,
            Function<List<DetalheErro>, ? extends RuntimeException> erro) {
        try {
            T valor = jsonMapper.readValue(conteudo, tipo);
            if (valor != null) {
                return valor;
            }
        } catch (JacksonException e) {
            // segue para o erro abaixo
        }
        throw erro.apply(List.of(new DetalheErro("dados", "Os dados enviados não estão em JSON válido.")));
    }
}

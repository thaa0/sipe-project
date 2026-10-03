package com.demo.sipe.compartilhado.erro;

import java.util.List;

/**
 * Formato padrão de erro da API: {@code { "codigo", "mensagem", "detalhes" }}.
 */
public record ErroResposta(String codigo, String mensagem, List<DetalheErro> detalhes) {

    public ErroResposta {
        detalhes = detalhes == null ? List.of() : List.copyOf(detalhes);
    }

    public static ErroResposta de(String codigo, String mensagem) {
        return new ErroResposta(codigo, mensagem, List.of());
    }
}

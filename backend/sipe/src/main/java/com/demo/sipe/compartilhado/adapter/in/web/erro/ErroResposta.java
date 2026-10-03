package com.demo.sipe.compartilhado.adapter.in.web.erro;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.DominioException;

/**
 * Formato padrão de erro da API: {@code { "codigo", "mensagem", "detalhes" }}.
 */
public record ErroResposta(String codigo, String mensagem, List<Detalhe> detalhes) {

    public record Detalhe(String campo, String mensagem) {

        static Detalhe de(DetalheErro detalhe) {
            return new Detalhe(detalhe.campo(), detalhe.mensagem());
        }
    }

    public ErroResposta {
        detalhes = detalhes == null ? List.of() : List.copyOf(detalhes);
    }

    public static ErroResposta de(String codigo, String mensagem) {
        return new ErroResposta(codigo, mensagem, List.of());
    }

    public static ErroResposta de(DominioException excecao) {
        return new ErroResposta(excecao.getCodigo(), excecao.getMessage(),
                excecao.getDetalhes().stream().map(Detalhe::de).toList());
    }
}

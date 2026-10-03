package com.demo.sipe.compartilhado.adapter.in.web.erro;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.DominioException;

/**
 * Formato padrão de erro da API: {@code { "codigo", "mensagem", "detalhes" }}.
 */
public record ErroResposta(String codigo, String mensagem, List<Detalhe> detalhes) {

    /**
     * Em erros de arquivo, {@code linha} e {@code coluna} (= campo) indicam a posição; nos demais, são omitidos.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Detalhe(String campo, String mensagem, Integer linha, String coluna) {

        public Detalhe(String campo, String mensagem) {
            this(campo, mensagem, null, null);
        }

        static Detalhe de(DetalheErro detalhe) {
            return new Detalhe(detalhe.campo(), detalhe.mensagem(), detalhe.linha(),
                    detalhe.linha() == null ? null : detalhe.campo());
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

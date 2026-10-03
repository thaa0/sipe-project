package com.demo.sipe.extintores.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

/**
 * Planilha rejeitada por inteiro: nenhum extintor é gravado. Os detalhes trazem linha, coluna e mensagem.
 */
public class LoteInvalidoException extends RegraNegocioException {

    public LoteInvalidoException(List<DetalheErro> detalhes) {
        super("LOTE_INVALIDO", "A planilha tem erros e nada foi importado. Corrija e envie de novo.", detalhes);
    }
}

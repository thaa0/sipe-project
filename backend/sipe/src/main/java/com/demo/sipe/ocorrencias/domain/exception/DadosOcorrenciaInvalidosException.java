package com.demo.sipe.ocorrencias.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class DadosOcorrenciaInvalidosException extends RegraNegocioException {

    public DadosOcorrenciaInvalidosException(List<DetalheErro> detalhes) {
        super("DADOS_INVALIDOS", "Há campos inválidos na ocorrência.", detalhes);
    }
}

package com.demo.sipe.extintores.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class DadosExtintorInvalidosException extends RegraNegocioException {

    public DadosExtintorInvalidosException(List<DetalheErro> detalhes) {
        super("DADOS_INVALIDOS", "Há campos inválidos no cadastro do extintor.", detalhes);
    }
}

package com.demo.sipe.extintores.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class FiltroInvalidoException extends RegraNegocioException {

    public FiltroInvalidoException(String campo, String mensagem) {
        super("FILTRO_INVALIDO", mensagem, List.of(new DetalheErro(campo, mensagem)));
    }
}

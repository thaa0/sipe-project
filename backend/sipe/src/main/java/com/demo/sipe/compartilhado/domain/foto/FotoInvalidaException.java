package com.demo.sipe.compartilhado.domain.foto;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class FotoInvalidaException extends RegraNegocioException {

    public FotoInvalidaException(String mensagem) {
        super("FOTO_INVALIDA", mensagem, List.of(new DetalheErro("foto", mensagem)));
    }
}

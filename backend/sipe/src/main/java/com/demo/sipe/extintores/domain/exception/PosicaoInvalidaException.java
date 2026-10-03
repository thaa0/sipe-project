package com.demo.sipe.extintores.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class PosicaoInvalidaException extends RegraNegocioException {

    public PosicaoInvalidaException(List<DetalheErro> detalhes) {
        super("POSICAO_INVALIDA", "A posição deve ter x e y entre 0 e 1 (relativos à imagem da planta).", detalhes);
    }

    public static PosicaoInvalidaException doCampo(String campo) {
        return new PosicaoInvalidaException(List.of(new DetalheErro(campo, "Informe um número entre 0 e 1.")));
    }
}

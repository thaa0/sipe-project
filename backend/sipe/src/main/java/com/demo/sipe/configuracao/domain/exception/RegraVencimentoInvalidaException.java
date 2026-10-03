package com.demo.sipe.configuracao.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class RegraVencimentoInvalidaException extends RegraNegocioException {

    public RegraVencimentoInvalidaException(List<DetalheErro> detalhes) {
        super("REGRA_INVALIDA", "Os prazos devem ser números inteiros de pelo menos 1 mês.", detalhes);
    }

    public static RegraVencimentoInvalidaException doCampo(String campo) {
        return new RegraVencimentoInvalidaException(
                List.of(new DetalheErro(campo, "Informe um número inteiro de meses (mínimo 1).")));
    }
}

package com.demo.sipe.inspecoes.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class DadosInspecaoInvalidosException extends RegraNegocioException {

    public DadosInspecaoInvalidosException(List<DetalheErro> detalhes) {
        super("DADOS_INVALIDOS", "Há campos inválidos na inspeção.", detalhes);
    }
}

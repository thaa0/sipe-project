package com.demo.sipe.usuarios.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class DadosUsuarioInvalidosException extends RegraNegocioException {

    public DadosUsuarioInvalidosException(List<DetalheErro> detalhes) {
        super("DADOS_INVALIDOS", "Há campos inválidos no cadastro do usuário.", detalhes);
    }
}

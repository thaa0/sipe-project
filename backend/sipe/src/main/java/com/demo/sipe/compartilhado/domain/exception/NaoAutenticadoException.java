package com.demo.sipe.compartilhado.domain.exception;

import java.util.List;

/**
 * Identidade do usuário ausente ou não comprovada (credenciais ou token inválidos).
 */
public class NaoAutenticadoException extends DominioException {

    public NaoAutenticadoException(String codigo, String mensagem) {
        super(codigo, mensagem, List.of());
    }
}

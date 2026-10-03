package com.demo.sipe.autenticacao.application.port.in;

import com.demo.sipe.autenticacao.domain.model.Sessao;

public interface AutenticarUseCase {

    /**
     * @throws com.demo.sipe.autenticacao.domain.exception.CredenciaisInvalidasException se e-mail, senha ou
     *         situação do usuário não permitirem o login
     */
    Sessao autenticar(String email, String senha);
}

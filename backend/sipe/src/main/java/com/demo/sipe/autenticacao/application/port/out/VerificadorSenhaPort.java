package com.demo.sipe.autenticacao.application.port.out;

public interface VerificadorSenhaPort {

    /**
     * Confere a senha com o hash. Com hash nulo (usuário inexistente) devolve false gastando o mesmo tempo,
     * para o tempo de resposta não revelar se o e-mail está cadastrado.
     */
    boolean confere(String senha, String senhaHash);
}

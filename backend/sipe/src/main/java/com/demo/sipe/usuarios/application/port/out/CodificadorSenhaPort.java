package com.demo.sipe.usuarios.application.port.out;

/**
 * Gera o hash de uma senha (a senha em texto puro nunca é persistida).
 */
public interface CodificadorSenhaPort {

    String codificar(String senha);
}

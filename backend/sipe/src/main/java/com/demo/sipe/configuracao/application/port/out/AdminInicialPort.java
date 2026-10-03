package com.demo.sipe.configuracao.application.port.out;

/**
 * O que a carga inicial precisa do módulo de usuários.
 */
public interface AdminInicialPort {

    boolean existeAdmin();

    void criarAdmin(DadosAdminInicial dados);
}

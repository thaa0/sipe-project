package com.demo.sipe.configuracao.application.port.in;

/**
 * Cria o primeiro Admin e a configuração da instância, se ainda não existirem (idempotente).
 */
public interface ExecutarCargaInicialUseCase {

    void executar();
}

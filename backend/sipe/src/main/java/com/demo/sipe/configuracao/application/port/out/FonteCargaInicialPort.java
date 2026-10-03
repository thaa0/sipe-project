package com.demo.sipe.configuracao.application.port.out;

/**
 * Fornece os valores da carga inicial (no deploy, vêm de variáveis de ambiente).
 * Lança {@link com.demo.sipe.configuracao.application.exception.CargaInicialException} listando todos os valores
 * ausentes ou inválidos entre os pedidos.
 */
public interface FonteCargaInicialPort {

    ValoresCargaInicial ler(boolean precisaAdmin, boolean precisaConfiguracao);

    record ValoresCargaInicial(DadosAdminInicial admin, DadosConfiguracaoInicial configuracao) {
    }
}

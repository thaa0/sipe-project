package com.demo.sipe.vencimentos.application.port.out;

/**
 * Antecedência do alerta em dias, única para todos os alertas (SIPE-09).
 */
public interface AntecedenciaAlertaPort {

    int dias();
}

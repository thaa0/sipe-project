package com.demo.sipe.extintores.application.port.out;

import com.demo.sipe.extintores.domain.model.ParametrosVencimento;

/**
 * Regras vigentes da instância (prazos por tipo e intervalo de inspeção).
 */
public interface ParametrosVencimentoPort {

    ParametrosVencimento vigentes();
}

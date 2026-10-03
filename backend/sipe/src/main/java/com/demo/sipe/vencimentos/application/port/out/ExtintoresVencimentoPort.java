package com.demo.sipe.vencimentos.application.port.out;

import java.util.List;

import com.demo.sipe.vencimentos.domain.model.ExtintorMonitorado;

/**
 * O que a rotina precisa do módulo extintores.
 */
public interface ExtintoresVencimentoPort {

    /** @return quantos mudaram de situação */
    int recalcularSituacoes();

    List<ExtintorMonitorado> ativos();
}

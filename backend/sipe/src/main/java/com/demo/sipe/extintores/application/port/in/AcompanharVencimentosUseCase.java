package com.demo.sipe.extintores.application.port.in;

import java.util.List;

/**
 * O que a rotina diária de vencimentos (SIPE-28) precisa dos extintores.
 */
public interface AcompanharVencimentosUseCase {

    /**
     * Atualiza a situação de todos os ativos pela data de hoje (vencido ↔ em dia; "pendente de recarga" fica).
     *
     * @return quantos extintores mudaram de situação
     */
    int recalcularSituacoes();

    /** Extintores ativos com os vencimentos calculados pelas regras vigentes, em ordem de código. */
    List<ExtintorDetalhado> ativosComVencimentos();
}

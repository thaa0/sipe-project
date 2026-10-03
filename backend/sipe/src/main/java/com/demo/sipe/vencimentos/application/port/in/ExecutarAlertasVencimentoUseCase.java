package com.demo.sipe.vencimentos.application.port.in;

/**
 * Rotina diária (SIPE-28): atualiza a situação dos extintores e envia aos Gestores um único e-mail com o que está
 * a vencer e o que venceu. Os alertas só são registrados depois do envio, então uma falha é repetida no dia seguinte.
 */
public interface ExecutarAlertasVencimentoUseCase {

    record Resultado(int situacoesAtualizadas, int aVencer, int vencidos, boolean emailEnviado) {
    }

    Resultado executar();
}

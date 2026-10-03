package com.demo.sipe.configuracao.adapter.in.inicializacao;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

import com.demo.sipe.configuracao.application.exception.CargaInicialException;

/**
 * Mostra no relatório de falha de inicialização quais variáveis da carga inicial faltam ou estão inválidas.
 */
public class CargaInicialFailureAnalyzer extends AbstractFailureAnalyzer<CargaInicialException> {

    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, CargaInicialException cause) {
        String descricao = "A carga inicial da instância (primeiro Admin e configuração) não pôde ser executada:\n  - "
                + String.join("\n  - ", cause.getProblemas());
        String acao = "Defina as variáveis de ambiente SIPE_ADMIN_NOME, SIPE_ADMIN_EMAIL, SIPE_ADMIN_SENHA, "
                + "SIPE_FREQUENCIA_INSPECAO_DIAS e SIPE_DIAS_ANTECEDENCIA_ALERTA e inicie a API novamente.";
        return new FailureAnalysis(descricao, acao, cause);
    }
}

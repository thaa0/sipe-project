package com.demo.sipe.extintores.application.port.out;

import java.util.List;

/**
 * Lê o arquivo da planilha. Linhas totalmente vazias são ignoradas, mas a numeração segue a do arquivo
 * (cabeçalho = linha 1).
 */
public interface LeitorPlanilhaPort {

    Planilha ler(byte[] arquivo);

    record Planilha(List<String> cabecalho, List<Linha> linhas) {
    }

    record Linha(int numero, List<String> valores) {
    }

    /** O arquivo não pôde ser lido (ex.: não está em UTF-8). */
    class ArquivoIlegivelException extends RuntimeException {

        public ArquivoIlegivelException(String mensagem) {
            super(mensagem);
        }
    }
}

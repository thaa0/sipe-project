package com.demo.sipe.extintores.application.port.in;

public interface ImportarExtintoresUseCase {

    /**
     * Importa a planilha inteira ou nada.
     *
     * @return quantidade de extintores criados
     * @throws com.demo.sipe.extintores.domain.exception.LoteInvalidoException com todos os erros (linha e coluna)
     */
    int importar(byte[] arquivo);

    /** Conteúdo do modelo da planilha: só o cabeçalho padrão. */
    String modelo();
}

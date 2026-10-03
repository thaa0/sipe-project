package com.demo.sipe.configuracao.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RecursoNaoEncontradoException;

public class PlantaBaixaNaoEncontradaException extends RecursoNaoEncontradoException {

    public PlantaBaixaNaoEncontradaException() {
        super("PLANTA_NAO_ENCONTRADA", "A planta baixa ainda não foi enviada.");
    }
}

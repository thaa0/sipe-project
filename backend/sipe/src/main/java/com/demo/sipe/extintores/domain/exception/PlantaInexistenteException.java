package com.demo.sipe.extintores.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class PlantaInexistenteException extends RegraNegocioException {

    public PlantaInexistenteException() {
        super("PLANTA_INEXISTENTE", "Não há planta baixa enviada. Peça ao Administrador para enviar a planta.");
    }
}

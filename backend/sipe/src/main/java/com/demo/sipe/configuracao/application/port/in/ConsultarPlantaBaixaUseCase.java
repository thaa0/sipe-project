package com.demo.sipe.configuracao.application.port.in;

import java.util.Optional;

import com.demo.sipe.configuracao.domain.model.PlantaBaixa;

public interface ConsultarPlantaBaixaUseCase {

    Optional<PlantaBaixa> consultar();

    /** Sem carregar a imagem. */
    boolean existe();
}

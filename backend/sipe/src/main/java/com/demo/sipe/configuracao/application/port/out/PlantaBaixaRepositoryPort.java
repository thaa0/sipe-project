package com.demo.sipe.configuracao.application.port.out;

import java.util.Optional;

import com.demo.sipe.configuracao.domain.model.PlantaBaixa;

public interface PlantaBaixaRepositoryPort {

    Optional<PlantaBaixa> buscar();

    boolean existe();

    PlantaBaixa salvar(PlantaBaixa planta);
}

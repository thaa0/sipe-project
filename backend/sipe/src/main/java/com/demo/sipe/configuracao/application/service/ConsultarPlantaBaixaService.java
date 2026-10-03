package com.demo.sipe.configuracao.application.service;

import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.configuracao.application.port.in.ConsultarPlantaBaixaUseCase;
import com.demo.sipe.configuracao.application.port.out.PlantaBaixaRepositoryPort;
import com.demo.sipe.configuracao.domain.model.PlantaBaixa;

public class ConsultarPlantaBaixaService implements ConsultarPlantaBaixaUseCase {

    private final PlantaBaixaRepositoryPort plantas;

    public ConsultarPlantaBaixaService(PlantaBaixaRepositoryPort plantas) {
        this.plantas = plantas;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlantaBaixa> consultar() {
        return plantas.buscar();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe() {
        return plantas.existe();
    }
}

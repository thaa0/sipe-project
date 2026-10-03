package com.demo.sipe.extintores.adapter.out.configuracao;

import org.springframework.stereotype.Component;

import com.demo.sipe.configuracao.application.port.in.ConsultarPlantaBaixaUseCase;
import com.demo.sipe.extintores.application.port.out.PlantaBaixaPort;

@Component
class PlantaBaixaAdapter implements PlantaBaixaPort {

    private final ConsultarPlantaBaixaUseCase consultarPlanta;

    PlantaBaixaAdapter(ConsultarPlantaBaixaUseCase consultarPlanta) {
        this.consultarPlanta = consultarPlanta;
    }

    @Override
    public boolean existe() {
        return consultarPlanta.existe();
    }
}

package com.demo.sipe.configuracao.adapter.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.demo.sipe.configuracao.application.port.out.PlantaBaixaRepositoryPort;
import com.demo.sipe.configuracao.domain.model.PlantaBaixa;

@Component
class PlantaBaixaPersistenceAdapter implements PlantaBaixaRepositoryPort {

    private final PlantaBaixaJpaRepository jpaRepository;

    PlantaBaixaPersistenceAdapter(PlantaBaixaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<PlantaBaixa> buscar() {
        return jpaRepository.findById(PlantaBaixaJpaEntity.ID_UNICO).map(PlantaBaixaJpaEntity::paraDominio);
    }

    @Override
    public boolean existe() {
        return jpaRepository.existsById(PlantaBaixaJpaEntity.ID_UNICO);
    }

    @Override
    public PlantaBaixa salvar(PlantaBaixa planta) {
        return jpaRepository.save(PlantaBaixaJpaEntity.de(planta)).paraDominio();
    }
}

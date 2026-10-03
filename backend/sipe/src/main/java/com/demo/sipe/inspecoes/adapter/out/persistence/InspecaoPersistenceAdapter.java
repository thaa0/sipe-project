package com.demo.sipe.inspecoes.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.demo.sipe.inspecoes.application.port.out.InspecaoRepositoryPort;
import com.demo.sipe.inspecoes.domain.model.Inspecao;

@Component
class InspecaoPersistenceAdapter implements InspecaoRepositoryPort {

    private final InspecaoJpaRepository jpaRepository;

    InspecaoPersistenceAdapter(InspecaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void salvar(Inspecao inspecao) {
        jpaRepository.saveAndFlush(InspecaoJpaEntity.de(inspecao));
    }
}

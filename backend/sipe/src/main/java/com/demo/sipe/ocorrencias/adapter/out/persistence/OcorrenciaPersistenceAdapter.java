package com.demo.sipe.ocorrencias.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.demo.sipe.ocorrencias.application.port.out.OcorrenciaRepositoryPort;
import com.demo.sipe.ocorrencias.domain.model.Ocorrencia;

@Component
class OcorrenciaPersistenceAdapter implements OcorrenciaRepositoryPort {

    private final OcorrenciaJpaRepository jpaRepository;

    OcorrenciaPersistenceAdapter(OcorrenciaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void salvar(Ocorrencia ocorrencia) {
        jpaRepository.saveAndFlush(OcorrenciaJpaEntity.de(ocorrencia));
    }
}

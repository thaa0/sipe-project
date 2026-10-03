package com.demo.sipe.vencimentos.adapter.out.persistence;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.vencimentos.application.port.out.AlertaVencimentoRepositoryPort;
import com.demo.sipe.vencimentos.domain.model.ChaveAlerta;

@Component
class AlertaVencimentoPersistenceAdapter implements AlertaVencimentoRepositoryPort {

    private final AlertaVencimentoJpaRepository jpaRepository;

    AlertaVencimentoPersistenceAdapter(AlertaVencimentoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Set<ChaveAlerta> chavesRegistradas() {
        return jpaRepository.findAll().stream().map(AlertaVencimentoJpaEntity::chave).collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public void registrar(Collection<ChaveAlerta> alertas, OffsetDateTime enviadoEm) {
        jpaRepository.saveAll(alertas.stream().map(chave -> AlertaVencimentoJpaEntity.de(chave, enviadoEm)).toList());
    }
}

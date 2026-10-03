package com.demo.sipe.extintores.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.domain.exception.CodExtintorDuplicadoException;
import com.demo.sipe.extintores.domain.model.Extintor;

@Component
class ExtintorPersistenceAdapter implements ExtintorRepositoryPort {

    private static final String RESTRICAO_COD_UNICO = "uq_extintor_cod";

    private final ExtintorJpaRepository jpaRepository;

    ExtintorPersistenceAdapter(ExtintorJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public boolean existePorCodigo(String codExtintor) {
        return jpaRepository.existsByCodExtintor(codExtintor);
    }

    @Override
    public Optional<Extintor> buscarPorId(UUID idExtintor) {
        return jpaRepository.findById(idExtintor).map(ExtintorJpaEntity::paraDominio);
    }

    @Override
    public Extintor salvar(Extintor extintor) {
        try {
            return jpaRepository.saveAndFlush(ExtintorJpaEntity.de(extintor)).paraDominio();
        } catch (DataIntegrityViolationException e) {
            // Corrida entre a verificação prévia e a gravação: a restrição única do banco é a garantia final.
            if (e.getMostSpecificCause().getMessage().contains(RESTRICAO_COD_UNICO)) {
                throw new CodExtintorDuplicadoException();
            }
            throw e;
        }
    }
}

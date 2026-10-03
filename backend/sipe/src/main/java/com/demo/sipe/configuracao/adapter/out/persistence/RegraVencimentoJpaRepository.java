package com.demo.sipe.configuracao.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

interface RegraVencimentoJpaRepository extends JpaRepository<RegraVencimentoJpaEntity, UUID> {

    Optional<RegraVencimentoJpaEntity> findByTipoAgente(TipoAgente tipoAgente);
}

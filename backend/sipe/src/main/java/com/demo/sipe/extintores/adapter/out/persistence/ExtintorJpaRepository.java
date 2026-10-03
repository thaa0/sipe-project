package com.demo.sipe.extintores.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

interface ExtintorJpaRepository extends JpaRepository<ExtintorJpaEntity, UUID>,
        JpaSpecificationExecutor<ExtintorJpaEntity> {

    boolean existsByCodExtintor(String codExtintor);

    Optional<ExtintorJpaEntity> findByCodExtintor(String codExtintor);

    List<ExtintorJpaEntity> findByAtivoTrueAndPosicaoXNotNullAndPosicaoYNotNullOrderByCodExtintor();

    List<ExtintorJpaEntity> findByAtivoTrueOrderByCodExtintor();

    boolean existsByCodExtintorAndIdNot(String codExtintor, UUID id);

    @Query("select e.codExtintor from ExtintorJpaEntity e where e.codExtintor in :codigos")
    List<String> codigosExistentes(Collection<String> codigos);
}

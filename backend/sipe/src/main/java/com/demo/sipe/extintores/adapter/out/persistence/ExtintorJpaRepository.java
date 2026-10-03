package com.demo.sipe.extintores.adapter.out.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface ExtintorJpaRepository extends JpaRepository<ExtintorJpaEntity, UUID> {

    boolean existsByCodExtintor(String codExtintor);
}

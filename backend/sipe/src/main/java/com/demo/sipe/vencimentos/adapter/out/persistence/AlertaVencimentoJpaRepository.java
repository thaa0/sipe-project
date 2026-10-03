package com.demo.sipe.vencimentos.adapter.out.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface AlertaVencimentoJpaRepository extends JpaRepository<AlertaVencimentoJpaEntity, UUID> {
}

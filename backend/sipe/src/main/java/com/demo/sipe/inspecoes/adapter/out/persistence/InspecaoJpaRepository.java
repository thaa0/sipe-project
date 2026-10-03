package com.demo.sipe.inspecoes.adapter.out.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface InspecaoJpaRepository extends JpaRepository<InspecaoJpaEntity, UUID> {
}

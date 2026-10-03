package com.demo.sipe.checklist.adapter.out.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ItemChecklistJpaRepository extends JpaRepository<ItemChecklistJpaEntity, UUID> {

    List<ItemChecklistJpaEntity> findAllByOrderByOrdemAsc();

    List<ItemChecklistJpaEntity> findByAtivoTrueOrderByOrdemAsc();

    @Query("select coalesce(max(i.ordem), 0) from ItemChecklistJpaEntity i")
    int maiorOrdem();
}

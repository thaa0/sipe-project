package com.demo.sipe.inspecoes.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface InspecaoJpaRepository extends JpaRepository<InspecaoJpaEntity, UUID> {

    @Query(value = """
            select new com.demo.sipe.inspecoes.adapter.out.persistence.LinhaResumoInspecao(
                i.id, i.dataInspecao, i.inspetorId, i.statusGeral)
            from InspecaoJpaEntity i where i.extintorId = :idExtintor
            order by i.dataInspecao desc, i.criadoEm desc
            """, countQuery = "select count(i) from InspecaoJpaEntity i where i.extintorId = :idExtintor")
    Page<LinhaResumoInspecao> resumosDoExtintor(UUID idExtintor, Pageable pagina);

    @Query("select i.fotoAnexo from InspecaoJpaEntity i where i.id = :idInspecao and i.fotoAnexo is not null")
    Optional<byte[]> fotoDe(UUID idInspecao);
}

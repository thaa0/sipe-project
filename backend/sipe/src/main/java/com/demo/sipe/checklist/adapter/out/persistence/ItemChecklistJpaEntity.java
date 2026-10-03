package com.demo.sipe.checklist.adapter.out.persistence;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.demo.sipe.checklist.domain.model.ItemChecklist;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "item_checklist")
class ItemChecklistJpaEntity {

    @Id
    @Column(name = "id_item_checklist")
    private UUID id;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private int ordem;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    protected ItemChecklistJpaEntity() {
    }

    static ItemChecklistJpaEntity de(ItemChecklist item) {
        ItemChecklistJpaEntity entidade = new ItemChecklistJpaEntity();
        entidade.id = item.getId();
        entidade.descricao = item.getDescricao();
        entidade.ordem = item.getOrdem();
        entidade.ativo = item.isAtivo();
        entidade.criadoEm = item.getCriadoEm();
        return entidade;
    }

    ItemChecklist paraDominio() {
        return ItemChecklist.reconstituir(id, descricao, ordem, ativo, criadoEm);
    }
}

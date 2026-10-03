package com.demo.sipe.inspecoes.adapter.out.persistence;

import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.ItemInspecionado;
import com.demo.sipe.inspecoes.domain.model.StatusItem;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inspecao_item")
class InspecaoItemJpaEntity {

    @Id
    @Column(name = "id_inspecao_item")
    private UUID id;

    @Column(name = "item_checklist_id", nullable = false, updatable = false)
    private UUID itemChecklistId;

    @Column(name = "descricao_item", nullable = false, updatable = false)
    private String descricaoItem;

    @Column(nullable = false, updatable = false)
    private String status;

    @Column(updatable = false)
    private String observacao;

    protected InspecaoItemJpaEntity() {
    }

    static InspecaoItemJpaEntity de(ItemInspecionado item) {
        InspecaoItemJpaEntity entidade = new InspecaoItemJpaEntity();
        entidade.id = item.idInspecaoItem();
        entidade.itemChecklistId = item.idItemChecklist();
        entidade.descricaoItem = item.descricaoItem();
        entidade.status = item.status().getCodigo();
        entidade.observacao = item.observacao();
        return entidade;
    }

    ItemInspecionado paraDominio() {
        return new ItemInspecionado(id, itemChecklistId, descricaoItem,
                StatusItem.deCodigo(status).orElseThrow(() -> new IllegalStateException("Status: " + status)),
                observacao);
    }
}

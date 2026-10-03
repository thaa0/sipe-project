package com.demo.sipe.checklist.domain.model;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Item do checklist de inspeção, igual para todos os tipos de extintor. Nunca é apagado: só desativado.
 * A inspeção guarda o texto da época, então editar a descrição não altera inspeções registradas.
 */
public final class ItemChecklist {

    private final UUID id;
    private final String descricao;
    private final int ordem;
    private final boolean ativo;
    private final OffsetDateTime criadoEm;

    private ItemChecklist(UUID id, String descricao, int ordem, boolean ativo, OffsetDateTime criadoEm) {
        this.id = Objects.requireNonNull(id);
        this.descricao = Objects.requireNonNull(descricao);
        this.ordem = ordem;
        this.ativo = ativo;
        this.criadoEm = Objects.requireNonNull(criadoEm);
    }

    /** Novo item, ativo, na posição informada (normalmente a última). */
    public static ItemChecklist novo(String descricaoValidada, int ordem, OffsetDateTime agora) {
        return new ItemChecklist(UUID.randomUUID(), descricaoValidada, ordem, true, agora);
    }

    public static ItemChecklist reconstituir(UUID id, String descricao, int ordem, boolean ativo,
            OffsetDateTime criadoEm) {
        return new ItemChecklist(id, descricao, ordem, ativo, criadoEm);
    }

    public ItemChecklist comDescricao(String descricaoValidada) {
        return new ItemChecklist(id, descricaoValidada, ordem, ativo, criadoEm);
    }

    public ItemChecklist naOrdem(int novaOrdem) {
        return new ItemChecklist(id, descricao, novaOrdem, ativo, criadoEm);
    }

    public ItemChecklist comSituacao(boolean novoAtivo) {
        return new ItemChecklist(id, descricao, ordem, novoAtivo, criadoEm);
    }

    public UUID getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getOrdem() {
        return ordem;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}

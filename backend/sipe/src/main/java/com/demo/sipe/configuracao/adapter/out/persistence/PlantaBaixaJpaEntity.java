package com.demo.sipe.configuracao.adapter.out.persistence;

import java.time.OffsetDateTime;

import com.demo.sipe.configuracao.domain.model.PlantaBaixa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Linha única da tabela planta_baixa (id sempre 1); a imagem fica em bytea (Fonte §7.1).
 */
@Entity
@Table(name = "planta_baixa")
class PlantaBaixaJpaEntity {

    static final short ID_UNICO = 1;

    @Id
    @Column(name = "id_planta")
    private Short id;

    @Column(nullable = false)
    private byte[] imagem;

    @Column(name = "tipo_mime", nullable = false)
    private String tipoMime;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected PlantaBaixaJpaEntity() {
    }

    static PlantaBaixaJpaEntity de(PlantaBaixa planta) {
        PlantaBaixaJpaEntity entidade = new PlantaBaixaJpaEntity();
        entidade.id = ID_UNICO;
        entidade.imagem = planta.getImagem();
        entidade.tipoMime = planta.getTipoMime();
        entidade.atualizadoEm = planta.getAtualizadoEm();
        return entidade;
    }

    PlantaBaixa paraDominio() {
        return PlantaBaixa.reconstituir(imagem, tipoMime, atualizadoEm);
    }
}

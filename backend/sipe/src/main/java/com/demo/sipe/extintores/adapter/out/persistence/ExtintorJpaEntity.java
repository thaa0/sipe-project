package com.demo.sipe.extintores.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.demo.sipe.configuracao.domain.model.TipoAgente;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.extintores.domain.model.SituacaoExtintor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tipo e situação ficam como texto (códigos), convertidos aqui, sem depender de conversores de outros módulos.
 */
@Entity
@Table(name = "extintor")
class ExtintorJpaEntity {

    @Id
    @Column(name = "id_extintor")
    private UUID id;

    @Column(name = "cod_extintor", nullable = false, unique = true)
    private String codExtintor;

    @Column(name = "tipo_agente", nullable = false)
    private String tipoAgente;

    @Column(nullable = false)
    private String capacidade;

    @Column(name = "data_fabricacao", nullable = false)
    private LocalDate dataFabricacao;

    @Column(name = "data_ultima_recarga")
    private LocalDate dataUltimaRecarga;

    @Column(name = "data_ultimo_teste_hidrostatico")
    private LocalDate dataUltimoTesteHidrostatico;

    @Column(name = "data_ultima_inspecao", nullable = false)
    private LocalDate dataUltimaInspecao;

    @Column(nullable = false)
    private String localizacao;

    @Column(name = "posicao_x")
    private BigDecimal posicaoX;

    @Column(name = "posicao_y")
    private BigDecimal posicaoY;

    @Column(nullable = false)
    private String situacao;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    protected ExtintorJpaEntity() {
    }

    static ExtintorJpaEntity de(Extintor e) {
        ExtintorJpaEntity entidade = new ExtintorJpaEntity();
        entidade.id = e.getId();
        entidade.codExtintor = e.getCodExtintor();
        entidade.tipoAgente = e.getTipoAgente().getCodigo();
        entidade.capacidade = e.getCapacidade();
        entidade.dataFabricacao = e.getDataFabricacao();
        entidade.dataUltimaRecarga = e.getDataUltimaRecarga();
        entidade.dataUltimoTesteHidrostatico = e.getDataUltimoTesteHidrostatico();
        entidade.dataUltimaInspecao = e.getDataUltimaInspecao();
        entidade.localizacao = e.getLocalizacao();
        entidade.posicaoX = e.getPosicaoX();
        entidade.posicaoY = e.getPosicaoY();
        entidade.situacao = e.getSituacao().getCodigo();
        entidade.ativo = e.isAtivo();
        entidade.criadoEm = e.getCriadoEm();
        return entidade;
    }

    Extintor paraDominio() {
        return Extintor.reconstituir(id, codExtintor,
                TipoAgente.deCodigo(tipoAgente).orElseThrow(() -> new IllegalStateException("Tipo: " + tipoAgente)),
                capacidade, dataFabricacao, dataUltimaRecarga, dataUltimoTesteHidrostatico, dataUltimaInspecao,
                localizacao, posicaoX, posicaoY,
                SituacaoExtintor.deCodigo(situacao).orElseThrow(() -> new IllegalStateException("Situação: " + situacao)),
                ativo, criadoEm);
    }
}

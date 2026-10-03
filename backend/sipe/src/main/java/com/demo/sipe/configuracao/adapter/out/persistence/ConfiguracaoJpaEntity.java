package com.demo.sipe.configuracao.adapter.out.persistence;

import java.time.OffsetDateTime;

import com.demo.sipe.configuracao.domain.model.Configuracao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Linha única da tabela configuracao (id sempre 1, garantido por CHECK no banco).
 */
@Entity
@Table(name = "configuracao")
class ConfiguracaoJpaEntity {

    static final short ID_UNICO = 1;

    @Id
    @Column(name = "id_config")
    private Short id;

    @Column(name = "frequencia_inspecao_dias", nullable = false)
    private int frequenciaInspecaoDias;

    @Column(name = "dias_antecedencia_alerta", nullable = false)
    private int diasAntecedenciaAlerta;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected ConfiguracaoJpaEntity() {
    }

    static ConfiguracaoJpaEntity de(Configuracao configuracao) {
        ConfiguracaoJpaEntity entidade = new ConfiguracaoJpaEntity();
        entidade.id = ID_UNICO;
        entidade.frequenciaInspecaoDias = configuracao.getFrequenciaInspecaoDias();
        entidade.diasAntecedenciaAlerta = configuracao.getDiasAntecedenciaAlerta();
        entidade.atualizadoEm = configuracao.getAtualizadoEm();
        return entidade;
    }

    Configuracao paraDominio() {
        return Configuracao.reconstituir(frequenciaInspecaoDias, diasAntecedenciaAlerta, atualizadoEm);
    }
}

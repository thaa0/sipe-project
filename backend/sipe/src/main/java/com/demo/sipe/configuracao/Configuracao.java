package com.demo.sipe.configuracao;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Configuração única da instância do campus (id sempre 1).
 */
@Entity
@Table(name = "configuracao")
public class Configuracao {

    public static final short ID_UNICO = 1;

    @Id
    @Column(name = "id_config")
    private Short id;

    @Column(name = "frequencia_inspecao_dias", nullable = false)
    private int frequenciaInspecaoDias;

    @Column(name = "dias_antecedencia_alerta", nullable = false)
    private int diasAntecedenciaAlerta;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected Configuracao() {
    }

    public Configuracao(int frequenciaInspecaoDias, int diasAntecedenciaAlerta) {
        this.id = ID_UNICO;
        this.frequenciaInspecaoDias = frequenciaInspecaoDias;
        this.diasAntecedenciaAlerta = diasAntecedenciaAlerta;
        this.atualizadoEm = OffsetDateTime.now();
    }

    public void alterarFrequenciaInspecao(int frequenciaInspecaoDias) {
        this.frequenciaInspecaoDias = frequenciaInspecaoDias;
        this.atualizadoEm = OffsetDateTime.now();
    }

    public Short getId() {
        return id;
    }

    public int getFrequenciaInspecaoDias() {
        return frequenciaInspecaoDias;
    }

    public int getDiasAntecedenciaAlerta() {
        return diasAntecedenciaAlerta;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}

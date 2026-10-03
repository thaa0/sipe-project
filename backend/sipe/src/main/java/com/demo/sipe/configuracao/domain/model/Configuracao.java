package com.demo.sipe.configuracao.domain.model;

import java.time.OffsetDateTime;
import java.util.Objects;

import com.demo.sipe.configuracao.domain.exception.ConfiguracaoInvalidaException;

/**
 * Configuração única da instância do campus.
 */
public final class Configuracao {

    public static final int FREQUENCIA_MINIMA_DIAS = 1;
    public static final int ANTECEDENCIA_MINIMA_DIAS = 0;

    private int frequenciaInspecaoDias;
    private final int diasAntecedenciaAlerta;
    private OffsetDateTime atualizadoEm;

    private Configuracao(int frequenciaInspecaoDias, int diasAntecedenciaAlerta, OffsetDateTime atualizadoEm) {
        this.frequenciaInspecaoDias = frequenciaInspecaoDias;
        this.diasAntecedenciaAlerta = diasAntecedenciaAlerta;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm);
    }

    public static Configuracao inicial(Integer frequenciaInspecaoDias, Integer diasAntecedenciaAlerta,
            OffsetDateTime agora) {
        return new Configuracao(validarFrequencia(frequenciaInspecaoDias), validarAntecedencia(diasAntecedenciaAlerta),
                agora);
    }

    public static Configuracao reconstituir(int frequenciaInspecaoDias, int diasAntecedenciaAlerta,
            OffsetDateTime atualizadoEm) {
        return new Configuracao(frequenciaInspecaoDias, diasAntecedenciaAlerta, atualizadoEm);
    }

    public void alterarFrequenciaInspecao(Integer frequenciaInspecaoDias, OffsetDateTime agora) {
        this.frequenciaInspecaoDias = validarFrequencia(frequenciaInspecaoDias);
        this.atualizadoEm = agora;
    }

    private static int validarFrequencia(Integer dias) {
        if (dias == null || dias < FREQUENCIA_MINIMA_DIAS) {
            throw new ConfiguracaoInvalidaException("frequencia_inspecao_dias",
                    "O intervalo de inspeção deve ser um número inteiro maior ou igual a 1.");
        }
        return dias;
    }

    private static int validarAntecedencia(Integer dias) {
        if (dias == null || dias < ANTECEDENCIA_MINIMA_DIAS) {
            throw new ConfiguracaoInvalidaException("dias_antecedencia_alerta",
                    "A antecedência do alerta deve ser um número inteiro maior ou igual a 0.");
        }
        return dias;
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

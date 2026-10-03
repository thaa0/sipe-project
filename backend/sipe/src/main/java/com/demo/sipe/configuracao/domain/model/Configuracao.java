package com.demo.sipe.configuracao.domain.model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.configuracao.domain.exception.ConfiguracaoInvalidaException;

/**
 * Configuração única da instância do campus: intervalo de inspeção e antecedência única dos alertas (dias).
 */
public final class Configuracao {

    public static final int FREQUENCIA_MINIMA_DIAS = 1;
    public static final int ANTECEDENCIA_MINIMA_DIAS = 1;

    private static final String CAMPO_FREQUENCIA = "frequencia_inspecao_dias";
    private static final String CAMPO_ANTECEDENCIA = "dias_antecedencia_alerta";
    private static final String MENSAGEM_FREQUENCIA =
            "O intervalo de inspeção deve ser um número inteiro maior ou igual a 1.";
    private static final String MENSAGEM_ANTECEDENCIA =
            "A antecedência do alerta deve ser um número inteiro maior ou igual a 1.";

    private int frequenciaInspecaoDias;
    private int diasAntecedenciaAlerta;
    private OffsetDateTime atualizadoEm;

    private Configuracao(int frequenciaInspecaoDias, int diasAntecedenciaAlerta, OffsetDateTime atualizadoEm) {
        this.frequenciaInspecaoDias = frequenciaInspecaoDias;
        this.diasAntecedenciaAlerta = diasAntecedenciaAlerta;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm);
    }

    public static Configuracao inicial(Integer frequenciaInspecaoDias, Integer diasAntecedenciaAlerta,
            OffsetDateTime agora) {
        validar(frequenciaInspecaoDias, true, diasAntecedenciaAlerta, true);
        return new Configuracao(frequenciaInspecaoDias, diasAntecedenciaAlerta, agora);
    }

    public static Configuracao reconstituir(int frequenciaInspecaoDias, int diasAntecedenciaAlerta,
            OffsetDateTime atualizadoEm) {
        return new Configuracao(frequenciaInspecaoDias, diasAntecedenciaAlerta, atualizadoEm);
    }

    /**
     * Altera só os valores informados (null mantém o atual). Ao menos um deve ser informado; se algum for
     * inválido, nada muda.
     */
    public void alterar(Integer frequenciaInspecaoDias, Integer diasAntecedenciaAlerta, OffsetDateTime agora) {
        if (frequenciaInspecaoDias == null && diasAntecedenciaAlerta == null) {
            throw new ConfiguracaoInvalidaException("Informe o intervalo de inspeção e/ou a antecedência do alerta.",
                    List.of(new DetalheErro(CAMPO_FREQUENCIA, MENSAGEM_FREQUENCIA),
                            new DetalheErro(CAMPO_ANTECEDENCIA, MENSAGEM_ANTECEDENCIA)));
        }
        validar(frequenciaInspecaoDias, false, diasAntecedenciaAlerta, false);
        if (frequenciaInspecaoDias != null) {
            this.frequenciaInspecaoDias = frequenciaInspecaoDias;
        }
        if (diasAntecedenciaAlerta != null) {
            this.diasAntecedenciaAlerta = diasAntecedenciaAlerta;
        }
        this.atualizadoEm = agora;
    }

    private static void validar(Integer frequencia, boolean frequenciaObrigatoria, Integer antecedencia,
            boolean antecedenciaObrigatoria) {
        List<DetalheErro> problemas = new ArrayList<>();
        if (invalido(frequencia, frequenciaObrigatoria, FREQUENCIA_MINIMA_DIAS)) {
            problemas.add(new DetalheErro(CAMPO_FREQUENCIA, MENSAGEM_FREQUENCIA));
        }
        if (invalido(antecedencia, antecedenciaObrigatoria, ANTECEDENCIA_MINIMA_DIAS)) {
            problemas.add(new DetalheErro(CAMPO_ANTECEDENCIA, MENSAGEM_ANTECEDENCIA));
        }
        if (!problemas.isEmpty()) {
            throw new ConfiguracaoInvalidaException(problemas.get(0).mensagem(), problemas);
        }
    }

    private static boolean invalido(Integer valor, boolean obrigatorio, int minimo) {
        return valor == null ? obrigatorio : valor < minimo;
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

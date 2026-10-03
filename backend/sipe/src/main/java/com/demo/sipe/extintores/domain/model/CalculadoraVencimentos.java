package com.demo.sipe.extintores.domain.model;

import java.time.LocalDate;

/**
 * Cálculo de vencimentos (Fonte §3.1). Puro: sem acesso a banco, relógio ou configuração.
 * <ul>
 * <li>recarga = (última recarga, ou fabricação) + prazo de recarga do tipo;</li>
 * <li>teste hidrostático = (último teste, ou fabricação) + prazo de teste do tipo;</li>
 * <li>inspeção = última inspeção + intervalo de inspeção da instância (dias).</li>
 * </ul>
 */
public final class CalculadoraVencimentos {

    private CalculadoraVencimentos() {
    }

    public static Vencimentos calcular(ReferenciasVencimento referencias, ParametrosVencimento parametros) {
        ParametrosVencimento.Prazos prazos = parametros.prazosDe(referencias.tipoAgente());
        LocalDate baseRecarga = primeiraNaoNula(referencias.dataUltimaRecarga(), referencias.dataFabricacao());
        LocalDate baseTeste = primeiraNaoNula(referencias.dataUltimoTesteHidrostatico(), referencias.dataFabricacao());
        return new Vencimentos(
                baseRecarga.plusMonths(prazos.recargaMeses()),
                baseTeste.plusMonths(prazos.testeHidrostaticoMeses()),
                referencias.dataUltimaInspecao().plusDays(parametros.frequenciaInspecaoDias()));
    }

    private static LocalDate primeiraNaoNula(LocalDate data, LocalDate alternativa) {
        return data != null ? data : alternativa;
    }
}

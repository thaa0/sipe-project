package com.demo.sipe.extintores.domain.model;

/**
 * Campos de um extintor como chegaram (formulário ou planilha), ainda como texto.
 */
public record DadosBrutosExtintor(String codExtintor, String tipoAgente, String capacidade, String dataFabricacao,
        String dataUltimaRecarga, String dataUltimoTesteHidrostatico, String dataUltimaInspecao, String localizacao) {
}

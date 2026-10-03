package com.demo.sipe.extintores.adapter.in.web;

import com.demo.sipe.extintores.domain.model.DadosBrutosExtintor;

/**
 * Campos como texto: a validação de formato e de obrigatoriedade é do domínio, que devolve 422 por campo.
 */
/** Usado no cadastro (POST) e na edição (PUT). */
record DadosExtintorRequisicao(String codExtintor, String tipoAgente, String capacidade, String dataFabricacao,
        String dataUltimaRecarga, String dataUltimoTesteHidrostatico, String dataUltimaInspecao, String localizacao) {

    DadosBrutosExtintor paraDados() {
        return new DadosBrutosExtintor(codExtintor, tipoAgente, capacidade, dataFabricacao, dataUltimaRecarga,
                dataUltimoTesteHidrostatico, dataUltimaInspecao, localizacao);
    }
}

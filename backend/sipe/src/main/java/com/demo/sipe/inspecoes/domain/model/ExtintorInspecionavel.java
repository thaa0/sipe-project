package com.demo.sipe.inspecoes.domain.model;

import java.util.UUID;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

/**
 * O que o formulário de inspeção mostra do extintor. Só extintores ativos são inspecionáveis.
 */
public record ExtintorInspecionavel(UUID idExtintor, String codExtintor, TipoAgente tipoAgente, String capacidade,
        String localizacao, boolean posicionado) {
}
